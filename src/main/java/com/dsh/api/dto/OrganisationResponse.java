package com.dsh.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class OrganisationResponse {
    
    private String id;
    
    private String name;
    
    private String displayName;
    
    @JsonProperty("isTrialOrg")
    private boolean isTrialOrg;
    
    private LocalDateTime validTill;
    
    @JsonProperty("isActive")
    private boolean isActive;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private String createdBy;
    
    private String updatedBy;
    
    // Default constructor
    public OrganisationResponse() {}
    
    // Constructor with all fields
    public OrganisationResponse(String id, String name, String displayName, boolean isTrialOrg, LocalDateTime validTill, boolean isActive,
                              LocalDateTime createdAt, LocalDateTime updatedAt, String createdBy, String updatedBy) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.isTrialOrg = isTrialOrg;
        this.validTill = validTill;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public boolean isTrialOrg() {
        return isTrialOrg;
    }
    
    public void setTrialOrg(boolean trialOrg) {
        isTrialOrg = trialOrg;
    }
    
    public LocalDateTime getValidTill() {
        return validTill;
    }
    
    public void setValidTill(LocalDateTime validTill) {
        this.validTill = validTill;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}
