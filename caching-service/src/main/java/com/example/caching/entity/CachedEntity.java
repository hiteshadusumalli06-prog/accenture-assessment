package com.example.caching.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Simple persistent entity
 * Note: id is unique id referenced in requirements (getId()).
 */
@Entity
@Table(name = "cached_entity")
public class CachedEntity {

    @Id
    private Long id;
    private String payload;

    public CachedEntity() {}

    public CachedEntity(Long id, String payload) {
        this.id = id;
        this.payload = payload;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CachedEntity)) return false;
        CachedEntity that = (CachedEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "CachedEntity{id=" + id + ", payload='" + payload + "'}";
    }
}
