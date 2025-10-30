package com.dsh.api.dto;

import com.dsh.api.entity.PermissionLevel;
import com.dsh.api.entity.ResourceType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkUnassignResourcesRequest {
    
    @NotNull(message = "Resource type is required")
    private ResourceType resourceType;
    
    @NotEmpty(message = "At least one resource ID is required")
    @Size(max = 100, message = "Cannot unassign more than 100 resources at once")
    private Set<String> resourceIds;
    
    @NotNull(message = "Permission level is required")
    private PermissionLevel permissionLevel;
}
