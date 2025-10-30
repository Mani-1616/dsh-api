package com.dsh.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CreateOrganisationRequest {
    
    @NotBlank(message = "Organisation name is required")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Organisation name can only contain letters, numbers, hyphens, and underscores")
    private String name;
    
    @NotBlank(message = "Display name is required")
    private String displayName;
    
    @JsonProperty("isTrialOrg")
    private boolean isTrialOrg = false;
    
    // Default constructor
    public CreateOrganisationRequest() {}
    
    // Constructor with all fields
    public CreateOrganisationRequest(String name, String displayName, boolean isTrialOrg) {
        this.name = name;
        this.displayName = displayName;
        this.isTrialOrg = isTrialOrg;
    }
    
    // Getters and Setters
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
}
