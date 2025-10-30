package com.dsh.api.entity;

public enum VisibilityType {
    INTERNAL,
    EXTERNAL,
    PUBLIC;
    
    /**
     * Default visibility type
     */
    public static VisibilityType getDefault() {
        return INTERNAL;
    }
}
