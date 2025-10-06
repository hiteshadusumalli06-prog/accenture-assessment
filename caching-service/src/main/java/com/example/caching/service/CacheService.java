package com.example.caching.service;

import com.example.caching.entity.CachedEntity;

import java.util.Optional;

/**
 * Cache contract requested by user. Methods use ids (single source of truth)
 * and CachedEntity objects for full objects.
 */
public interface CacheService {

    /**
     * Adds entity to the in-memory cache (and does not immediately persist).
     * If addition causes eviction, the least-used entry will be persisted.
     */
    CachedEntity add(CachedEntity entity);

    /**
     * Remove entity both from in-memory cache and DB (if present).
     */
    void remove(Long id);

    /**
     * Remove all entities from memory and DB.
     */
    void removeAll();

    /**
     * Get entity: prefer in-memory cache; fallback to DB and bring into cache.
     */
    Optional<CachedEntity> get(Long id);

    /**
     * Clear only the in-memory cache; DB remains untouched.
     */
    void clear();
}
