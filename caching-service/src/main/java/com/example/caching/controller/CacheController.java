package com.example.caching.controller;

import com.example.caching.dto.EntityDto;
import com.example.caching.entity.CachedEntity;
import com.example.caching.service.CacheService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Cache controller endpoints
 */
@RestController
@RequestMapping("/api/v1/cache")
public class CacheController {

    private static final Logger log = LoggerFactory.getLogger(CacheController.class);
    private final CacheService service;

    public CacheController(CacheService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CachedEntity> add(@Valid @RequestBody EntityDto dto) {
        CachedEntity saved = service.add(new CachedEntity(dto.getId(), dto.getPayload()));
        log.info("POST /api/v1/cache - added id={}", saved.getId());
        return ResponseEntity.created(URI.create("/api/v1/cache/" + saved.getId())).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CachedEntity> get(@PathVariable Long id) {
        return service.get(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.remove(id);
        log.info("DELETE /api/v1/cache/{} invoked", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAll() {
        service.removeAll();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/clear")
    public ResponseEntity<Void> clearCache() {
        service.clear();
        return ResponseEntity.noContent().build();
    }
}
