package com.example.pharmacyservice.service;

import com.example.pharmacyservice.config.RedisPubSubConfig;
import com.example.pharmacyservice.model.dto.AlertRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PharmacyAlertPublisher {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public PharmacyAlertPublisher(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    public String publishAlert(AlertRequest request) {
        String channel = request.getTopicListen();
        if (channel == null || channel.isBlank()) {
            channel = RedisPubSubConfig.DEFAULT_CHANNEL;
        }

        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("type", request.getType());
        payload.put("message", request.getMessage());

        try {
            String json = objectMapper.writeValueAsString(payload);
            stringRedisTemplate.convertAndSend(channel, json);
            return "Đã gửi thông báo đến kênh : " + channel;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Lỗi serialize JSON cho Redis Pub/Sub", e);
        }
    }
}
