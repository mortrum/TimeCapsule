package com.example.timecapsule.api.location;

import com.example.timecapsule.api.location.dto.CreateLocationRequest;
import com.example.timecapsule.api.location.dto.UpdateLocationRequest;
import com.example.timecapsule.service.LocationService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService service;

    public LocationController(LocationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateLocationRequest req) {
        UUID id = UUID.randomUUID();
        var entity = service.buildEntity(
                id,
                req.getName(),
                req.getAddress(),
                req.getCity(),
                req.getCountry(),
                req.getLatitude(),
                req.getLongitude()
        );
        return ResponseEntity.ok(service.create(entity));
    }

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(service.list());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @Valid @RequestBody UpdateLocationRequest req) {
        service.update(id, l -> {
            if (req.getName() != null) l.setName(req.getName());
            if (req.getAddress() != null) l.setAddress(req.getAddress());
            if (req.getCity() != null) l.setCity(req.getCity());
            if (req.getCountry() != null) l.setCountry(req.getCountry());
            if (req.getLatitude() != null) l.setLatitude(req.getLatitude());
            if (req.getLongitude() != null) l.setLongitude(req.getLongitude());
        });
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}