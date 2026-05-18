package com.example.covoiturage.Dto;

// src/main/java/com/example/covoiturage/DTO/ActiveRideResponse.java

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ActiveRideResponse {
    private Long rideId;
    private String otherUsername;
    private String otherUserImage;
}