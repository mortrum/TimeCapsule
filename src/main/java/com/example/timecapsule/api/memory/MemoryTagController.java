package com.example.timecapsule.api.memory;

import com.example.timecapsule.service.MemoryTagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/memories")
public class MemoryTagController {

    private final MemoryTagService service;

    public MemoryTagController(MemoryTagService service) {
        this.service = service;
    }

    @PostMapping("/{memoryId}/tags/{tagId}")
    public ResponseEntity<?> add(@PathVariable UUID memoryId, @PathVariable UUID tagId, @RequestParam UUID userId) {
        service.add(memoryId, tagId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{memoryId}/tags/{tagId}")
    public ResponseEntity<?> remove(@PathVariable UUID memoryId, @PathVariable UUID tagId, @RequestParam UUID userId) {
        service.remove(memoryId, tagId, userId);
        return ResponseEntity.noContent().build();
    }
}