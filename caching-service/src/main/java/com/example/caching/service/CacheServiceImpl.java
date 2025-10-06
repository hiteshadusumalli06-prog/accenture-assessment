package com.example.caching.service;

import com.example.caching.entity.CachedEntity;
import com.example.caching.repository.CachedEntityRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Cache Service implementation:
 * - Uses LinkedHashMap access-order to implement LRU.
 * - When size exceeds max, evicts eldest and persists it to DB.
 * - Persists only on eviction (per requirement).
 */
@Service
public class CacheServiceImpl implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheServiceImpl.class);

    private final CachedEntityRepository repo;

    // LRU cache using LinkedHashMap with accessOrder=true
    private Map<Long, CachedEntity> cache;

    // max entries in cache before eviction
    private final int maxSize;

    public CacheServiceImpl(CachedEntityRepository repo,
                            @Value("${cache.max-size:100}") int maxSize) {
        this.repo = repo;
        this.maxSize = Math.max(1, maxSize); // defensive
        initCache();
    }

    @PostConstruct
    private void initCache() {
        // initial capacity slightly above max size; load factor default
        this.cache = new LinkedHashMap<>(maxSize + 1, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, CachedEntity> eldest) {
                boolean shouldEvict = size() > CacheServiceImpl.this.maxSize;
                if (shouldEvict) {
                    // Evict and persist - keep it simple and synchronous.
                    CachedEntity toPersist = eldest.getValue();
                    try {
                        log.info("Evicting id={} from in-memory cache; persisting to DB", eldest.getKey());
                        repo.save(toPersist);
                    } catch (DataAccessException ex) {
                        // log and swallow - evicted item is lost from cache; in prod we'd retry or move to a DLQ
                        log.error("Failed to persist evicted entity id={}, reason={}", eldest.getKey(), ex.getMessage());
                    }
                }
                return shouldEvict;
            }
        };
        log.info("LRU cache initialized with maxSize={}", this.maxSize);
    }

    @Override
    public CachedEntity add(CachedEntity entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("Entity and entity.id must not be null");
        }
        cache.put(entity.getId(), entity);
        log.debug("Added/updated entity in cache: id={}", entity.getId());
        return entity;
    }

    @Override
    public void remove(Long id) {
        if (id == null) return;
        cache.remove(id);
        try {
            if (repo.existsById(id)) {
                repo.deleteById(id);
                log.info("Deleted entity id={} from DB", id);
            } else {
                log.debug("Entity id={} not present in DB while trying to delete", id);
            }
        } catch (DataAccessException ex) {
            log.error("Error deleting entity id={} from DB: {}", id, ex.getMessage());
        }
    }

    @Override
    public void removeAll() {
        cache.clear();
        try {
            repo.deleteAll();
            log.info("Cleared both in-memory cache and DB");
        } catch (DataAccessException ex) {
            log.error("Failed to clear DB: {}", ex.getMessage());
        }
    }

    @Override
    public Optional<CachedEntity> get(Long id) {
        if (id == null) return Optional.empty();
        // quick path - memory
        if (cache.containsKey(id)) {
            log.debug("Cache hit for id={}", id);
            return Optional.ofNullable(cache.get(id));
        }

        // fallback to DB
        try {
            Optional<CachedEntity> fromDb = repo.findById(id);
            fromDb.ifPresent(entity -> {
                // bring back into cache for faster subsequent reads
                cache.put(entity.getId(), entity);
                log.debug("Loaded id={} from DB into cache", entity.getId());
            });
            if (fromDb.isEmpty()) {
                log.debug("Cache miss & DB miss for id={}", id);
            }
            return fromDb;
        } catch (DataAccessException ex) {
            log.error("DB access error while loading id={}: {}", id, ex.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void clear() {
        cache.clear();
        log.info("In-memory cache cleared; DB untouched as requested");
    }

    // For tests and debugging, allow exposing cache size (unsafe for prod env, just added for testing)
    public int currentCacheSize() {
        return cache.size();
    }
}
