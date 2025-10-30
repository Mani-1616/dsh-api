package com.dsh.api.dto;

import com.dsh.api.entity.PermissionLevel;
import com.dsh.api.entity.ResourceType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateResourcePermissionRequest {
    
    @NotNull(message = "Resource type is required")
    private ResourceType resourceType;
    
    @NotNull(message = "New permission level is required")
    private PermissionLevel newPermissionLevel;
}
