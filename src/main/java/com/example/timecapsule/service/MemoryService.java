package com.example.timecapsule.service;

import com.example.timecapsule.api.memory.dto.*;
import com.example.timecapsule.persistence.timecapsule.public_.media_file.MediaFileManager;
import com.example.timecapsule.persistence.timecapsule.public_.memory.Memory;
import com.example.timecapsule.persistence.timecapsule.public_.memory.MemoryImpl;
import com.example.timecapsule.persistence.timecapsule.public_.memory.MemoryManager;

import com.example.timecapsule.persistence.timecapsule.public_.location.Location;
import com.example.timecapsule.persistence.timecapsule.public_.location.LocationManager;

import com.example.timecapsule.persistence.timecapsule.public_.memory_tag.MemoryTagManager;
import com.example.timecapsule.persistence.timecapsule.public_.tag.TagManager;

import com.example.timecapsule.persistence.timecapsule.public_.tag.Tag;
import com.example.timecapsule.persistence.timecapsule.public_.memory_tag.MemoryTag;
import com.example.timecapsule.persistence.timecapsule.public_.media_file.MediaFile;

import com.example.timecapsule.api.common.PagedResponse;

import com.speedment.runtime.core.component.transaction.TransactionHandler;

import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemoryService {

    private final MemoryManager memoryManager;
    private final LocationManager locationManager;
    private final TagManager tagManager;
    private final MemoryTagManager memoryTagManager;
    private final MediaFileManager mediaFileManager;
    private final TransactionHandler tx;

    public enum SortBy { HAPPENED_AT, CREATED_AT, UPDATED_AT }
    public enum SortDir { ASC, DESC }

    public MemoryService(MemoryManager memoryManager,
                         LocationManager locationManager,
                         TagManager tagManager,
                         MemoryTagManager memoryTagManager,
                         MediaFileManager mediaFileManager,
                         TransactionHandler tx) {
        this.memoryManager = memoryManager;
        this.locationManager = locationManager;
        this.tagManager = tagManager;
        this.memoryTagManager = memoryTagManager;
        this.mediaFileManager = mediaFileManager;
        this.tx = tx;
    }

    public UUID create(CreateMemoryRequest req) {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        Memory entity = new MemoryImpl()
                .setId(id)
                .setUserId(req.getUserId())
                .setTitle(req.getTitle())
                .setDescription(req.getDescription())
                .setHappenedAt(Timestamp.from(req.getHappenedAt()))
                .setMood(req.getMood().name())
                .setCreatedAt(Timestamp.from(now))
                .setUpdatedAt(Timestamp.from(now))
                .setLocationId(req.getLocationId());

        tx.createAndAccept(tr -> {
            memoryManager.persist(entity);
            tr.commit();
        });

        return id;
    }

    public List<Memory> listByUser(
            UUID userId,
            Instant from,
            Instant to,
            CreateMemoryRequest.Mood mood,
            UUID tagId,
            String tagName,
            Boolean hasMedia
    ) {
        // 1) tag szűrő -> memoryId halmaz
        Set<UUID> memoryIdsByTag = null;
        if (tagId != null || (tagName != null && !tagName.isBlank())) {
            UUID resolvedTagId = tagId;

            if (resolvedTagId == null) {
                // user alatti tag név alapján
                String wanted = tagName.trim().toLowerCase();
                resolvedTagId = tagManager.stream()
                        .filter(Tag.USER_ID.equal(userId))
                        .filter(t -> t.getName() != null && t.getName().trim().toLowerCase().equals(wanted))
                        .map(Tag::getId)
                        .findFirst()
                        .orElse(null);

                if (resolvedTagId == null) {
                    return List.of(); // nincs ilyen tag -> üres lista
                }
            }

            UUID finalTagId = resolvedTagId;
            memoryIdsByTag = memoryTagManager.stream()
                    .filter(MemoryTag.TAG_ID.equal(finalTagId))
                    .map(MemoryTag::getMemoryId)
                    .collect(java.util.stream.Collectors.toSet());

            if (memoryIdsByTag.isEmpty()) {
                return List.of();
            }
        }

        // 2) hasMedia szűrő -> memoryId halmaz
        Set<UUID> memoryIdsWithMedia = null;
        if (Boolean.TRUE.equals(hasMedia)) {
            memoryIdsWithMedia = mediaFileManager.stream()
                    .map(MediaFile::getMemoryId)
                    .collect(java.util.stream.Collectors.toSet());

            if (memoryIdsWithMedia.isEmpty()) {
                return List.of();
            }
        }

        // 3) alap stream: user, rendezés
        java.util.stream.Stream<Memory> s = memoryManager.stream()
                .filter(Memory.USER_ID.equal(userId));

        // 4) időintervallum
        if (from != null) {
            Timestamp fromTs = Timestamp.from(from);
            s = s.filter(m -> !m.getHappenedAt().before(fromTs));
        }
        if (to != null) {
            Timestamp toTs = Timestamp.from(to);
            s = s.filter(m -> !m.getHappenedAt().after(toTs));
        }

        // 5) mood
        if (mood != null) {
            String moodStr = mood.name();
            s = s.filter(Memory.MOOD.equal(moodStr));
        }

        // 6) tag -> memory id-k
        if (memoryIdsByTag != null) {
            Set<UUID> allowed = memoryIdsByTag;
            s = s.filter(m -> allowed.contains(m.getId()));
        }

        // 7) hasMedia -> memory id-k
        if (memoryIdsWithMedia != null) {
            Set<UUID> allowed = memoryIdsWithMedia;
            s = s.filter(m -> allowed.contains(m.getId()));
        }

        return s.sorted(Memory.HAPPENED_AT.comparator().reversed())
                .toList();
    }

    public List<MemoryRichResponse> listRichByUserPaged(
            UUID userId,
            Instant from,
            Instant to,
            CreateMemoryRequest.Mood mood,
            UUID tagId,
            String tagName,
            Boolean hasMedia,
            String sortByRaw,
            String sortDirRaw,
            int limitRaw,
            int offsetRaw
    ) {
        SortBy sortBy = parseSortBy(sortByRaw);
        SortDir sortDir = parseSortDir(sortDirRaw);
        int limit = clampLimit(limitRaw);
        int offset = clampOffset(offsetRaw);

        // 1) szűrés
        List<Memory> filtered = listByUser(userId, from, to, mood, tagId, tagName, hasMedia);
        if (filtered.isEmpty()) return List.of();

        // 2) rendezés, lapozás
        Comparator<Memory> cmp = comparatorFor(sortBy);
        if (sortDir == SortDir.DESC) cmp = cmp.reversed();

        List<Memory> page = filtered.stream()
                .sorted(cmp)
                .skip(offset)
                .limit(limit)
                .toList();

        if (page.isEmpty()) return List.of();

        // 3) rich aggregáció, csak memories helyett page alapján
        return buildRichResponses(userId, page);
    }
    private List<MemoryRichResponse> buildRichResponses(UUID userId, List<Memory> memories) {
        if (memories.isEmpty()) return List.of();

        // 2) memoryId-k
        Set<UUID> memoryIds = memories.stream().map(Memory::getId).collect(Collectors.toSet());

        // 3) memory_tag -> memoryId -> tagId lista
        Map<UUID, List<UUID>> tagIdsByMemoryId = memoryTagManager.stream()
                .filter(mt -> memoryIds.contains(mt.getMemoryId()))
                .collect(Collectors.groupingBy(
                        MemoryTag::getMemoryId,
                        Collectors.mapping(MemoryTag::getTagId, Collectors.toList())
                ));

        // 4) tagId-k egy halmazba gyűjtése
        Set<UUID> tagIds = tagIdsByMemoryId.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toSet());

        // 5) tagId -> TagDto map (user-hez tartozó tagokból)
        Map<UUID, TagDto> tagDtoById = tagIds.isEmpty()
                ? Map.of()
                : tagManager.stream()
                .filter(t -> t.getUserId().equals(userId))
                .filter(t -> tagIds.contains(t.getId()))
                .collect(Collectors.toMap(
                        Tag::getId,
                        t -> new TagDto(t.getId(), t.getName())
                ));

        // 6) media_count: memoryId -> count
        Map<UUID, Integer> mediaCountByMemoryId = mediaFileManager.stream()
                .filter(mf -> memoryIds.contains(mf.getMemoryId()))
                .collect(Collectors.groupingBy(
                        MediaFile::getMemoryId,
                        Collectors.summingInt(x -> 1)
                ));

        // 7) locationId-k
        Set<UUID> locationIds = memories.stream()
                .map(Memory::getLocationId)
                .flatMap(Optional::stream)
                .collect(Collectors.toSet());

        // 8) locationId -> LocationDto map
        Map<UUID, LocationDto> locationDtoById = locationIds.isEmpty()
                ? Map.of()
                : locationManager.stream()
                .filter(l -> locationIds.contains(l.getId()))
                .collect(Collectors.toMap(
                        Location::getId,
                        l -> new LocationDto(
                                l.getId(),
                                l.getName(),
                                l.getAddress().orElse(null),
                                l.getCity().orElse(null),
                                l.getCountry().orElse(null),
                                l.getLatitude().orElse(null),
                                l.getLongitude().orElse(null)
                        )
                ));

        // 9) összeállítás
        return memories.stream()
                .map(m -> {
                    List<TagDto> tags = tagIdsByMemoryId.getOrDefault(m.getId(), List.of()).stream()
                            .map(tagDtoById::get)
                            .filter(Objects::nonNull) // ha időközben törlődik a tag, nem bukik el
                            .toList();

                    int mediaCount = mediaCountByMemoryId.getOrDefault(m.getId(), 0);
                    boolean hasM = mediaCount > 0;

                    UUID locationId = m.getLocationId().orElse(null);
                    LocationDto loc = (locationId == null) ? null : locationDtoById.get(locationId);

                    return new MemoryRichResponse(
                            m.getId(),
                            m.getUserId(),
                            m.getTitle(),
                            m.getDescription().orElse(null),
                            m.getHappenedAt(),
                            m.getMood(),
                            locationId,
                            hasM,
                            mediaCount,
                            tags,
                            loc
                    );
                })
                .toList();
    }

    public PagedResponse<MemoryRichResponse> listRichByUserPagedResponse(
            UUID userId,
            Instant from,
            Instant to,
            CreateMemoryRequest.Mood mood,
            UUID tagId,
            String tagName,
            Boolean hasMedia,
            String sortByRaw,
            String sortDirRaw,
            int limitRaw,
            int offsetRaw
    ) {
        SortBy sortBy = parseSortBy(sortByRaw);
        SortDir sortDir = parseSortDir(sortDirRaw);
        int limit = clampLimit(limitRaw);
        int offset = clampOffset(offsetRaw);

        // 1) szűrés (lapozás előtt)
        List<Memory> filtered = listByUser(userId, from, to, mood, tagId, tagName, hasMedia);
        long total = filtered.size();
        if (total == 0) {
            return new PagedResponse<>(List.of(), limit, offset, 0);
        }

        // 2) rendezés, lapozás
        Comparator<Memory> cmp = comparatorFor(sortBy);
        if (sortDir == SortDir.DESC) cmp = cmp.reversed();

        List<Memory> page = filtered.stream()
                .sorted(cmp)
                .skip(offset)
                .limit(limit)
                .toList();

        List<MemoryRichResponse> items = page.isEmpty()
                ? List.of()
                : buildRichResponses(userId, page);

        return new PagedResponse<>(items, limit, offset, total);
    }

    public PagedResponse<MemoryRichResponse> listRichByUserPagedResponseDb(
            UUID userId,
            Instant from,
            Instant to,
            CreateMemoryRequest.Mood mood,
            UUID tagId,
            String tagName,
            Boolean hasMedia,
            String sortByRaw,
            String sortDirRaw,
            int limitRaw,
            int offsetRaw
    ) {
        SortBy sortBy = parseSortBy(sortByRaw);
        SortDir sortDir = parseSortDir(sortDirRaw);
        int limit = clampLimit(limitRaw);
        int offset = clampOffset(offsetRaw);

        // 1) opcionális ID-szűrő előállítása (tag, media alapján)
        Set<UUID> filteredMemoryIds = resolveMemoryIdFilter(userId, tagId, tagName, hasMedia);

        // 2) kétszer fel tudjuk építeni ugyanazt a stream pipeline-t (count + page)
        java.util.function.Supplier<java.util.stream.Stream<Memory>> baseSupplier =
                () -> buildBaseMemoryStream(userId, from, to, mood, filteredMemoryIds);

        long total = baseSupplier.get().count();
        if (total == 0) {
            return new PagedResponse<>(List.of(), limit, offset, 0);
        }

        Comparator<Memory> cmp = comparatorFor(sortBy);
        if (sortDir == SortDir.DESC) cmp = cmp.reversed();

        List<Memory> page = baseSupplier.get()
                .sorted(cmp)
                .skip(offset)
                .limit(limit)
                .toList();

        List<MemoryRichResponse> items = page.isEmpty()
                ? List.of()
                : buildRichResponses(userId, page);

        return new PagedResponse<>(items, limit, offset, total);
    }

    public MemoryRichResponse getRichById(UUID memoryId, UUID userId, boolean includeMedia) {
        Memory m = memoryManager.stream()
                .filter(x -> x.getId().equals(memoryId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Memory not found"));

        if (!m.getUserId().equals(userId)) {
            throw new NoSuchElementException("Memory not found for user");
        }

        // tag dto-k
        List<UUID> tagIds = memoryTagManager.stream()
                .filter(mt -> mt.getMemoryId().equals(memoryId))
                .map(MemoryTag::getTagId)
                .toList();

        Map<UUID, TagDto> tagDtoById = tagIds.isEmpty()
                ? Map.of()
                : tagManager.stream()
                .filter(t -> t.getUserId().equals(userId))
                .filter(t -> tagIds.contains(t.getId()))
                .collect(Collectors.toMap(Tag::getId, t -> new TagDto(t.getId(), t.getName())));

        List<TagDto> tags = tagIds.stream().map(tagDtoById::get).filter(Objects::nonNull).toList();

        int mediaCount = (int) mediaFileManager.stream()
                .filter(mf -> mf.getMemoryId().equals(memoryId))
                .count();

        boolean hasMedia = mediaCount > 0;

        UUID locationId = m.getLocationId().orElse(null);
        LocationDto location = null;
        if (locationId != null) {
            location = locationManager.stream()
                    .filter(l -> l.getId().equals(locationId))
                    .findFirst()
                    .map(l -> new LocationDto(
                            l.getId(),
                            l.getName(),
                            l.getAddress().orElse(null),
                            l.getCity().orElse(null),
                            l.getCountry().orElse(null),
                            l.getLatitude().orElse(null),
                            l.getLongitude().orElse(null)
                    ))
                    .orElse(null);
        }

        List<MediaFileDto> media = null;
        if (includeMedia) {
            media = mediaFileManager.stream()
                    .filter(mf -> mf.getMemoryId().equals(memoryId))
                    .map(mf -> new MediaFileDto(
                            mf.getId(),
                            mf.getMemoryId(),
                            mf.getType(),
                            mf.getStorageKey(),
                            mf.getMimeType(),
                            mf.getByteSize(),
                            mf.getCreatedAt()
                    ))
                    .toList();
        }

        return new MemoryRichResponse(
                m.getId(),
                m.getUserId(),
                m.getTitle(),
                m.getDescription().orElse(null),
                m.getHappenedAt(),
                m.getMood(),
                locationId,
                hasMedia,
                mediaCount,
                tags,
                location,
                media
        );
    }

    private java.util.stream.Stream<Memory> buildBaseMemoryStream(
            UUID userId,
            Instant from,
            Instant to,
            CreateMemoryRequest.Mood mood,
            Set<UUID> memoryIdsFilter
    ) {
        java.util.stream.Stream<Memory> s = memoryManager.stream()
                .filter(Memory.USER_ID.equal(userId));

        if (from != null) {
            Timestamp fromTs = Timestamp.from(from);
            // ha van: Memory.HAPPENED_AT.greaterOrEqual(fromTs)
            s = s.filter(m -> !m.getHappenedAt().before(fromTs));
        }
        if (to != null) {
            Timestamp toTs = Timestamp.from(to);
            s = s.filter(m -> !m.getHappenedAt().after(toTs));
        }
        if (mood != null) {
            s = s.filter(Memory.MOOD.equal(mood.name()));
        }

        if (memoryIdsFilter != null) {
            if (memoryIdsFilter.isEmpty()) {
                return java.util.stream.Stream.empty();
            }
            // van field API: Memory.ID.in(memoryIdsFilter) – ez a DB közeli megoldás
            s = s.filter(Memory.ID.in(memoryIdsFilter));

            // Ha nem lenne, akkor maradna a contains() (ami memóriát használ)
            // s = s.filter(m -> memoryIdsFilter.contains(m.getId()));

        }

        return s;
    }

    private Set<UUID> resolveMemoryIdFilter(
            UUID userId,
            UUID tagId,
            String tagName,
            Boolean hasMedia
    ) {
        Set<UUID> byTag = null;
        if (tagId != null || (tagName != null && !tagName.isBlank())) {
            UUID resolvedTagId = tagId;

            if (resolvedTagId == null) {
                String wanted = tagName.trim().toLowerCase();

                resolvedTagId = tagManager.stream()
                        .filter(t -> t.getUserId().equals(userId))
                        .filter(t -> t.getName() != null && t.getName().trim().toLowerCase().equals(wanted))
                        .map(Tag::getId)
                        .findFirst()
                        .orElse(null);

                if (resolvedTagId == null) {
                    return Set.of(); // nincs ilyen tag -> nincs találat
                }
            }

            UUID finalTagId = resolvedTagId;
            byTag = memoryTagManager.stream()
                    .filter(mt -> mt.getTagId().equals(finalTagId))
                    .map(MemoryTag::getMemoryId)
                    .collect(java.util.stream.Collectors.toSet());

            if (byTag.isEmpty()) return Set.of();
        }

        Set<UUID> byMedia = null;
        if (Boolean.TRUE.equals(hasMedia)) {
            byMedia = mediaFileManager.stream()
                    .map(MediaFile::getMemoryId)
                    .collect(java.util.stream.Collectors.toSet());

            if (byMedia.isEmpty()) return Set.of();
        }

        if (byTag == null && byMedia == null) return null;

        if (byTag == null) return byMedia;
        if (byMedia == null) return byTag;

        // metszet
        byTag.retainAll(byMedia);
        return byTag;
    }

    public void updateMemory(UUID memoryId, UpdateMemoryRequest req) {
        Memory m = findOwnedMemory(memoryId, req.getUserId());

        Instant now = Instant.now();

        if (req.getTitle() != null) {
            m.setTitle(req.getTitle());
        }
        if (req.getDescription() != null) {
            m.setDescription(req.getDescription());
        }
        if (req.getHappenedAt() != null) {
            m.setHappenedAt(Timestamp.from(req.getHappenedAt()));
        }
        if (req.getMood() != null) {
            m.setMood(req.getMood().name());
        }

        m.setUpdatedAt(Timestamp.from(now));

        tx.createAndAccept(tr -> {
            memoryManager.update(m);
            tr.commit();
        });
    }

    public void assignLocation(UUID memoryId, UUID userId, UUID locationId) {
        Memory m = findOwnedMemory(memoryId, userId);

        boolean exists = locationManager.stream().anyMatch(l -> l.getId().equals(locationId));
        if (!exists) {
            throw new NoSuchElementException("Location not found");
        }

        m.setLocationId(locationId);
        m.setUpdatedAt(Timestamp.from(Instant.now()));

        tx.createAndAccept(tr -> {
            memoryManager.update(m);
            tr.commit();
        });
    }

    public void clearLocation(UUID memoryId, UUID userId) {
        Memory m = findOwnedMemory(memoryId, userId);

        m.setLocationId(null);
        m.setUpdatedAt(Timestamp.from(Instant.now()));

        tx.createAndAccept(tr -> {
            memoryManager.update(m);
            tr.commit();
        });
    }

    private Memory findOwnedMemory(UUID memoryId, UUID userId) {
        Memory m = memoryManager.stream()
                .filter(x -> x.getId().equals(memoryId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Memory not found"));

        if (!m.getUserId().equals(userId)) {
            throw new NoSuchElementException("Memory not found for user");
        }

        return m;
    }

    private SortBy parseSortBy(String s) {
        try { return SortBy.valueOf(s == null ? "HAPPENED_AT" : s.trim().toUpperCase()); }
        catch (Exception e) { throw new IllegalArgumentException("Invalid sortBy"); }
    }

    private SortDir parseSortDir(String s) {
        try { return SortDir.valueOf(s == null ? "DESC" : s.trim().toUpperCase()); }
        catch (Exception e) { throw new IllegalArgumentException("Invalid sortDir"); }
    }

    private int clampLimit(int limit) {
        if (limit <= 0) return 50;
        return Math.min(limit, 200);
    }

    private int clampOffset(int offset) {
        return Math.max(offset, 0);
    }

    private Comparator<Memory> comparatorFor(SortBy sortBy) {
        return switch (sortBy) {
            case HAPPENED_AT -> Comparator.comparing(Memory::getHappenedAt);
            case CREATED_AT -> Comparator.comparing(Memory::getCreatedAt);
            case UPDATED_AT -> Comparator.comparing(Memory::getUpdatedAt);
        };
    }
}