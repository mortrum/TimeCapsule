package com.example.timecapsule.api.memory;

import com.example.timecapsule.api.memory.dto.AssignLocationRequest;
import com.example.timecapsule.api.memory.dto.CreateMemoryRequest;
import com.example.timecapsule.api.memory.dto.CreateMemoryResponse;
import com.example.timecapsule.api.memory.dto.UpdateMemoryRequest;
import com.example.timecapsule.service.MemoryService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService service;

    public MemoryController(MemoryService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CreateMemoryResponse> create(@Valid @RequestBody CreateMemoryRequest req) {
        UUID id = service.create(req);
        return ResponseEntity.ok(new CreateMemoryResponse(id));
    }

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam UUID userId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) CreateMemoryRequest.Mood mood,
            @RequestParam(required = false) UUID tagId,
            @RequestParam(required = false) String tagName,
            @RequestParam(required = false) Boolean hasMedia
    ) {
        return ResponseEntity.ok(service.listByUser(userId, from, to, mood, tagId, tagName, hasMedia));
    }

    @GetMapping("/rich")
    public ResponseEntity<?> listRich(
            @RequestParam UUID userId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) CreateMemoryRequest.Mood mood,
            @RequestParam(required = false) UUID tagId,
            @RequestParam(required = false) String tagName,
            @RequestParam(required = false) Boolean hasMedia,
            @RequestParam(defaultValue = "HAPPENED_AT") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        // Régi, memóriát használó metódus
        // return ResponseEntity.ok(service.listRichByUserPagedResponse(
        //        userId, from, to, mood, tagId, tagName, hasMedia,
        //        sortBy, sortDir, limit, offset
        // ));
        return ResponseEntity.ok(service.listRichByUserPagedResponseDb(
                userId, from, to, mood, tagId, tagName, hasMedia,
                sortBy, sortDir, limit, offset
        ));
    }

    @GetMapping("/{id}/rich")
    public ResponseEntity<?> getRich(
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @RequestParam(defaultValue = "false") boolean includeMedia
    ) {
        return ResponseEntity.ok(service.getRichById(id, userId, includeMedia));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMemoryRequest req
    ) {
        service.updateMemory(id, req);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/location")
    public ResponseEntity<?> assignLocation(
            @PathVariable UUID id,
            @Valid @RequestBody AssignLocationRequest req
    ) {
        service.assignLocation(id, req.getUserId(), req.getLocationId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/location")
    public ResponseEntity<?> clearLocation(
            @PathVariable UUID id,
            @RequestParam UUID userId
    ) {
        service.clearLocation(id, userId);
        return ResponseEntity.noContent().build();
    }
}