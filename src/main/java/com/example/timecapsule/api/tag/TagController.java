package com.example.timecapsule.api.tag;

import com.example.timecapsule.api.tag.dto.CreateTagRequest;
import com.example.timecapsule.api.tag.dto.UpdateTagRequest;
import com.example.timecapsule.service.TagService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService service;

    public TagController(TagService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateTagRequest req) {
        return ResponseEntity.ok(service.create(req.getUserId(), req.getName()));
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam UUID userId) {
        return ResponseEntity.ok(service.list(userId));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @Valid @RequestBody UpdateTagRequest req) {
        service.update(id, req.getUserId(), req.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id, @RequestParam UUID userId) {
        service.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}