package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.model.dto.AlertRequest;
import com.example.pharmacyservice.service.PharmacyAlertPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {

    private final PharmacyAlertPublisher publisher;

    public AlertController(PharmacyAlertPublisher publisher) {
        this.publisher = publisher;
    }

    @PostMapping
    public ResponseEntity<String> sendAlert(@RequestBody AlertRequest request) {
        String result = publisher.publishAlert(request);
        return ResponseEntity.ok(result);
    }
}
