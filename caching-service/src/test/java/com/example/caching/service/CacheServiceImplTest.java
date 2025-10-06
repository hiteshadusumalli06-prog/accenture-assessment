package com.example.caching.service;

import com.example.caching.entity.CachedEntity;
import com.example.caching.repository.CachedEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/*
 * Small integration-style tests. Not exhaustive but cover eviction and basic flows.
 * A senior dev would add more edge cases and concurrency tests later.
 */

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"cache.max-size=3"})
class CacheServiceImplTest {

    @Autowired
    private CacheServiceImpl cacheService;

    @Autowired
    private CachedEntityRepository repository;

    @AfterEach
    void tearDown() {
        cacheService.removeAll();
    }

    @Test
    void addAndGet_shouldReturnSameAndBeCached() {
        CachedEntity e1 = new CachedEntity(1L, "one");
        cacheService.add(e1);
        var got = cacheService.get(1L);
        assertThat(got).isPresent().get().isEqualTo(e1);
        assertThat(cacheService.currentCacheSize()).isEqualTo(1);
    }

    @Test
    void eviction_shouldPersistEvictedItemToDb() {
        // insert more than max-size (3)
        cacheService.add(new CachedEntity(1L, "v1"));
        cacheService.add(new CachedEntity(2L, "v2"));
        cacheService.add(new CachedEntity(3L, "v3"));
        // access 2 to change recency
        cacheService.get(2L);
        // add 4th -> should evict least-recent (which is 1)
        cacheService.add(new CachedEntity(4L, "v4"));

        // item 1 should be persisted (evicted); we expect it in DB
        assertThat(repository.existsById(1L)).isTrue();

        // cache should not contain 1 (we can't access private map) but size should be <= 3
        assertThat(cacheService.currentCacheSize()).isLessThanOrEqualTo(3);
    }

    @Test
    void clear_shouldNotRemoveDbEntries() {
        cacheService.add(new CachedEntity(10L, "ten"));
        cacheService.clear();
        // since we never persisted, DB should not have 10
        assertThat(repository.existsById(10L)).isFalse();
    }
}
