package com.example.timecapsule.service;

import com.speedment.runtime.core.component.transaction.TransactionHandler;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.example.timecapsule.persistence.timecapsule.public_.tag.Tag;
import com.example.timecapsule.persistence.timecapsule.public_.tag.TagImpl;
import com.example.timecapsule.persistence.timecapsule.public_.tag.TagManager;

@Service
public class TagService {

    private final TagManager tagManager;
    private final TransactionHandler tx;

    public TagService(TagManager tagManager, TransactionHandler tx) {
        this.tagManager = tagManager;
        this.tx = tx;
    }

    public UUID create(UUID userId, String name) {
        String n = normalize(name);

        boolean exists = tagManager.stream()
                .anyMatch(t -> t.getUserId().equals(userId) && normalize(t.getName()).equals(n));

        if (exists) {
            throw new IllegalStateException("Tag name already exists");
        }

        UUID id = UUID.randomUUID();
        Tag t = new TagImpl()
                .setId(id)
                .setUserId(userId)
                .setName(name.trim());

        tx.createAndAccept(tr -> {
            tagManager.persist(t);
            tr.commit();
        });

        return id;
    }

    public List<Tag> list(UUID userId) {
        return tagManager.stream()
                .filter(t -> t.getUserId().equals(userId))
                .toList();
    }

    public void update(UUID tagId, UUID userId, String name) {
        Tag t = findOwned(tagId, userId);

        if (name != null) {
            String n = normalize(name);
            boolean exists = tagManager.stream()
                    .anyMatch(x -> x.getUserId().equals(userId)
                            && !x.getId().equals(tagId)
                            && normalize(x.getName()).equals(n));
            if (exists) {
                throw new IllegalStateException("Tag name already exists");
            }
            t.setName(name.trim());
        }

        tx.createAndAccept(tr -> {
            tagManager.update(t);
            tr.commit();
        });
    }

    public void delete(UUID tagId, UUID userId) {
        Tag t = findOwned(tagId, userId);

        tx.createAndAccept(tr -> {
            tagManager.remove(t);
            tr.commit();
        });
    }

    private Tag findOwned(UUID id, UUID userId) {
        Tag t = tagManager.stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Tag not found"));
        if (!t.getUserId().equals(userId)) {
            throw new NoSuchElementException("Tag not found for user");
        }
        return t;
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}