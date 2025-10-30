package com.dsh.api.entity;

public enum PermissionLevel {
    NONE,
    READ,
    WRITE,
    DELETE,
    ADMIN;

    public static PermissionLevel fromString(String value) {
        for (PermissionLevel level : PermissionLevel.values()) {
            if (level.name().equalsIgnoreCase(value)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown PermissionLevel: " + value);
    }
}
