package com.example.pharmacyservice.model.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class AlertRequest {
    private String topicListen;
    private String type;
    private String message;
}
