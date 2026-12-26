package com.example.pharmacyservice.service;

import com.example.pharmacyservice.model.dto.AlertRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PharmacyAlertSubscriber {

    private static final Logger log = LoggerFactory.getLogger(PharmacyAlertSubscriber.class);

    private final ObjectMapper objectMapper;

    public PharmacyAlertSubscriber(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void onMessage(String message) {
        try {
            AlertRequest alert = objectMapper.readValue(message, AlertRequest.class);
            log.info("\n=== THÔNG BÁO DASHBOARD QUẢN LÝ ===\nType : {}\nNội dung: {}\n====================================",
                    alert.getType(),
                    alert.getMessage());
        } catch (Exception e) {
            log.warn("Nhận message thô từ Redis Pub/Sub: {}", message);
        }
    }
}
