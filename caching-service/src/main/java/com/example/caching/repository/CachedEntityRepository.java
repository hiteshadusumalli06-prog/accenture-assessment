package com.example.caching.repository;

import com.example.caching.entity.CachedEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CachedEntityRepository extends JpaRepository<CachedEntity, Long> {
    // Basic CRUD is sufficient for now.
}
