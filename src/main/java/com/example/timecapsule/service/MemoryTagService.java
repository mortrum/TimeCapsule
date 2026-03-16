package com.example.timecapsule.service;

import com.speedment.runtime.core.component.transaction.TransactionHandler;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

import com.example.timecapsule.persistence.timecapsule.public_.memory.Memory;
import com.example.timecapsule.persistence.timecapsule.public_.memory.MemoryManager;

import com.example.timecapsule.persistence.timecapsule.public_.tag.Tag;
import com.example.timecapsule.persistence.timecapsule.public_.tag.TagManager;

import com.example.timecapsule.persistence.timecapsule.public_.memory_tag.MemoryTag;
import com.example.timecapsule.persistence.timecapsule.public_.memory_tag.MemoryTagImpl;
import com.example.timecapsule.persistence.timecapsule.public_.memory_tag.MemoryTagManager;

@Service
public class MemoryTagService {

    private final MemoryManager memoryManager;
    private final TagManager tagManager;
    private final MemoryTagManager memoryTagManager;
    private final TransactionHandler tx;

    public MemoryTagService(MemoryManager memoryManager, TagManager tagManager, MemoryTagManager memoryTagManager, TransactionHandler tx) {
        this.memoryManager = memoryManager;
        this.tagManager = tagManager;
        this.memoryTagManager = memoryTagManager;
        this.tx = tx;
    }

    public void add(UUID memoryId, UUID tagId, UUID userId) {
        Memory m = findOwnedMemory(memoryId, userId);
        Tag t = findOwnedTag(tagId, userId);

        boolean exists = memoryTagManager.stream()
                .anyMatch(mt -> mt.getMemoryId().equals(m.getId()) && mt.getTagId().equals(t.getId()));

        if (exists) return;

        MemoryTag mt = new MemoryTagImpl()
                .setMemoryId(memoryId)
                .setTagId(tagId);

        tx.createAndAccept(tr -> {
            memoryTagManager.persist(mt);
            tr.commit();
        });
    }

    public void remove(UUID memoryId, UUID tagId, UUID userId) {
        findOwnedMemory(memoryId, userId);
        findOwnedTag(tagId, userId);

        MemoryTag mt = memoryTagManager.stream()
                .filter(x -> x.getMemoryId().equals(memoryId) && x.getTagId().equals(tagId))
                .findFirst()
                .orElse(null);

        if (mt == null) return;

        tx.createAndAccept(tr -> {
            memoryTagManager.remove(mt);
            tr.commit();
        });
    }

    private Memory findOwnedMemory(UUID memoryId, UUID userId) {
        Memory m = memoryManager.stream()
                .filter(x -> x.getId().equals(memoryId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Memory not found"));
        if (!m.getUserId().equals(userId)) throw new NoSuchElementException("Memory not found for user");
        return m;
    }

    private Tag findOwnedTag(UUID tagId, UUID userId) {
        Tag t = tagManager.stream()
                .filter(x -> x.getId().equals(tagId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Tag not found"));
        if (!t.getUserId().equals(userId)) throw new NoSuchElementException("Tag not found for user");
        return t;
    }
}