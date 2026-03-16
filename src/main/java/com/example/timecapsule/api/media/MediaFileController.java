package com.example.timecapsule.api.media;

import com.example.timecapsule.api.media.dto.CreateMediaFileRequest;
import com.example.timecapsule.service.MediaFileService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/memories/{memoryId}/media")
public class MediaFileController {

    private final MediaFileService service;

    public MediaFileController(MediaFileService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> create(@PathVariable UUID memoryId, @Valid @RequestBody CreateMediaFileRequest req) {
        return ResponseEntity.ok(service.create(memoryId, req));
    }

    @GetMapping
    public ResponseEntity<?> list(@PathVariable UUID memoryId, @RequestParam UUID userId) {
        return ResponseEntity.ok(service.list(memoryId, userId));
    }
}