package com.example.timecapsule.api.memory.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class AssignLocationRequest {

    @NotNull
    private UUID userId;

    @NotNull
    private UUID locationId;

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
}