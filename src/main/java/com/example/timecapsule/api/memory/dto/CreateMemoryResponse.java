package com.example.timecapsule.api.memory.dto;

import java.util.UUID;

public class CreateMemoryResponse {
    private UUID id;

    public CreateMemoryResponse(UUID id) { this.id = id; }
    public UUID getId() { return id; }
}