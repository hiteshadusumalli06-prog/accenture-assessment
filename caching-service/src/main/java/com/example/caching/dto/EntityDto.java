package com.example.caching.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO used by controller. Keeps Entity model separated
 * from transport in case we later evolve fields.
 */
public class EntityDto {

    @NotNull
    private Long id;
    private String payload;

    public EntityDto() {}

    public EntityDto(Long id, String payload) {
        this.id = id;
        this.payload = payload;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
}
