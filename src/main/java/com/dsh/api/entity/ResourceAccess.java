package com.dsh.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceAccess {
    private PermissionLevel permissionLevel;
    private ResourceType resourceType;
    private ResourceSelectionType resourceSelectionType; // ALL or SELECTED
    private Set<String> resourceIds; // Empty for ALL, populated for SELECTED
}
