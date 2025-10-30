package com.dsh.api.entity;

public enum ResourceSelectionType {

    ALL,
    SELECTED;

    public static ResourceSelectionType fromString(String value) {
        for (ResourceSelectionType type : ResourceSelectionType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ResourceSelectionType: " + value);
    }

}
