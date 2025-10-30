package com.dsh.api.dto;

import jakarta.validation.constraints.Pattern;

public class UpdateOrganisationRequest {
    
    private String name;
    
    private String displayName;
    
    private boolean isTrialOrg;
    
    // Default constructor
    public UpdateOrganisationRequest() {}
    
    // Constructor with all fields
    public UpdateOrganisationRequest(String name, String displayName, boolean isTrialOrg) {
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
