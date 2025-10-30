package com.dsh.api.entity;



public enum OrganisationStatus {
    ACTIVE("active"),
    
    INACTIVE("inactive");
    
    private final String value;
    
    OrganisationStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static OrganisationStatus fromString(String text) {
        for (OrganisationStatus status : OrganisationStatus.values()) {
            if (status.value.equalsIgnoreCase(text)) {
                return status;
            }
        }
        throw new IllegalArgumentException("No constant with text " + text + " found");
    }
}
