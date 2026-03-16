package com.example.timecapsule.api.tag.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class UpdateTagRequest {
    @NotNull private UUID userId;
    private String name;

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}