package com.example.timecapsule.api.memory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class CreateMemoryRequest {

    @NotNull
    private UUID userId;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private Instant happenedAt;

    @NotNull
    private Mood mood;

    private UUID locationId;

    public enum Mood { POSITIVE, NEUTRAL, NEGATIVE }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getHappenedAt() { return happenedAt; }
    public void setHappenedAt(Instant happenedAt) { this.happenedAt = happenedAt; }

    public Mood getMood() { return mood; }
    public void setMood(Mood mood) { this.mood = mood; }

    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
}