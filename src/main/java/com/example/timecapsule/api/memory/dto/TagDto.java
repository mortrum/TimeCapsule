package com.example.timecapsule.api.memory.dto;

import java.util.UUID;

public class TagDto {
    private UUID id;
    private String name;

    public TagDto(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
}