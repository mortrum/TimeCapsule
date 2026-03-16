package com.example.timecapsule.service;

import com.example.timecapsule.api.media.dto.CreateMediaFileRequest;

import com.speedment.runtime.core.component.transaction.TransactionHandler;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.example.timecapsule.persistence.timecapsule.public_.memory.Memory;
import com.example.timecapsule.persistence.timecapsule.public_.memory.MemoryManager;

import com.example.timecapsule.persistence.timecapsule.public_.media_file.MediaFile;
import com.example.timecapsule.persistence.timecapsule.public_.media_file.MediaFileImpl;
import com.example.timecapsule.persistence.timecapsule.public_.media_file.MediaFileManager;

@Service
public class MediaFileService {

    private final MemoryManager memoryManager;
    private final MediaFileManager mediaFileManager;
    private final TransactionHandler tx;

    public MediaFileService(MemoryManager memoryManager, MediaFileManager mediaFileManager, TransactionHandler tx) {
        this.memoryManager = memoryManager;
        this.mediaFileManager = mediaFileManager;
        this.tx = tx;
    }

    public UUID create(UUID memoryId, CreateMediaFileRequest req) {
        Memory m = memoryManager.stream()
                .filter(x -> x.getId().equals(memoryId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Memory not found"));

        if (!m.getUserId().equals(req.getUserId())) {
            throw new NoSuchElementException("Memory not found for user");
        }

        UUID id = UUID.randomUUID();
        long size = req.getSizeBytes() == null ? 0L : req.getSizeBytes();

        MediaFile mf = new MediaFileImpl()
                .setId(id)
                .setMemoryId(memoryId)
                .setType(req.getType().name())
                .setStorageKey(req.getPath().trim())
                .setMimeType(req.getMimeType())
                .setByteSize(size)
                .setCreatedAt(Timestamp.from(Instant.now()));

        tx.createAndAccept(tr -> {
            mediaFileManager.persist(mf);
            tr.commit();
        });

        return id;
    }

    public List<MediaFile> list(UUID memoryId, UUID userId) {
        Memory m = memoryManager.stream()
                .filter(x -> x.getId().equals(memoryId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Memory not found"));

        if (!m.getUserId().equals(userId)) {
            throw new NoSuchElementException("Memory not found for user");
        }

        return mediaFileManager.stream()
                .filter(x -> x.getMemoryId().equals(memoryId))
                .toList();
    }
}