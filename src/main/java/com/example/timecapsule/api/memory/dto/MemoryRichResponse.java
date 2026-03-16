package com.example.timecapsule.api.memory.dto;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public class MemoryRichResponse {
    private UUID id;
    private UUID userId;
    private String title;
    private String description;
    private Timestamp happenedAt;
    private String mood;
    private UUID locationId;

    private boolean hasMedia;
    private int mediaCount;

    private List<TagDto> tags;
    private LocationDto location;

    private List<MediaFileDto> media;

    public MemoryRichResponse(
            UUID id,
            UUID userId,
            String title,
            String description,
            Timestamp happenedAt,
            String mood,
            UUID locationId,
            boolean hasMedia,
            int mediaCount,
            List<TagDto> tags,
            LocationDto location,
            List<MediaFileDto> media
    ) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.happenedAt = happenedAt;
        this.mood = mood;
        this.locationId = locationId;
        this.hasMedia = hasMedia;
        this.mediaCount = mediaCount;
        this.tags = tags;
        this.location = location;
        this.media = media;
    }

    // buildRichResponses-hez kell, media nélkül
    public MemoryRichResponse(
            UUID id, UUID userId, String title, String description, Timestamp happenedAt, String mood,
            UUID locationId, boolean hasMedia, int mediaCount, List<TagDto> tags, LocationDto location
    ) {
        this(id, userId, title, description, happenedAt, mood, locationId, hasMedia, mediaCount, tags, location, null);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Timestamp getHappenedAt() { return happenedAt; }
    public String getMood() { return mood; }
    public UUID getLocationId() { return locationId; }

    public boolean isHasMedia() { return hasMedia; }
    public int getMediaCount() { return mediaCount; }

    public List<TagDto> getTags() { return tags; }
    public LocationDto getLocation() { return location; }

    public List<MediaFileDto> getMedia() { return media; }
}