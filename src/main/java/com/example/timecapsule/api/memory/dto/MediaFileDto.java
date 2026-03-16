package com.example.timecapsule.api.memory.dto;

import java.sql.Timestamp;
import java.util.UUID;

public class MediaFileDto {
    private UUID id;
    private UUID memoryId;
    private String type;
    private String storageKey;
    private String mimeType;
    private long byteSize;
    private Timestamp createdAt;

    public MediaFileDto(UUID id, UUID memoryId, String type, String storageKey,
                        String mimeType, long byteSize, Timestamp createdAt) {
        this.id = id;
        this.memoryId = memoryId;
        this.type = type;
        this.storageKey = storageKey;
        this.mimeType = mimeType;
        this.byteSize = byteSize;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getMemoryId() { return memoryId; }
    public String getType() { return type; }
    public String getStorageKey() { return storageKey; }
    public String getMimeType() { return mimeType; }
    public long getByteSize() { return byteSize; }
    public Timestamp getCreatedAt() { return createdAt; }
}