package com.example.pharmacyservice.service;

import com.example.pharmacyservice.model.entity.Medicine;
import com.example.pharmacyservice.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

    private final MedicineRepository medicineRepository;
    private final RedissonClient redissonClient;
    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        log.info("Cache MISS -> Truy van PostgreSQL cho medicine id={}", id);
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Khong tim thay thuoc id=" + id));
    }

    public Medicine createMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    public Medicine updateMedicine(Medicine medicine) {
        Medicine existing = medicineRepository.findById(medicine.getId())
                .orElseThrow(() -> new RuntimeException("Khong tim thay thuoc id=" + medicine.getId()));

        existing.setName(medicine.getName());
        existing.setManufacturer(medicine.getManufacturer());
        existing.setPrice(medicine.getPrice());
        existing.setStockQuantity(medicine.getStockQuantity());

        Medicine saved = medicineRepository.save(existing);
        log.info("Da cap nhat va xoa cache medicines::{}", saved.getId());
        return saved;
    }

    @CacheEvict(value = "medicines", key = "#id")
    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public String sellMedicine(Long id) {
        String lockKey = "lock:medicine:" + id;
        RLock lock = redissonClient.getLock(lockKey);

        boolean isLocked = false;
        try {
            isLocked = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!isLocked) {
                return "Hệ thống đang bận, vui lòng thử lại!";
            }

            Medicine medicine = medicineRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc id=" + id));

            if (medicine.getStockQuantity() == null || medicine.getStockQuantity() <= 0) {
                return "Sản phẩm đã hết hàng!";
            }

            medicine.setStockQuantity(medicine.getStockQuantity() - 1);
            medicineRepository.save(medicine);

            return "Thanh toán thành công thuốc: " + medicine.getName();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Lỗi gián đoạn khi xử lý giao dịch!";
        } finally {
            if (isLocked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
