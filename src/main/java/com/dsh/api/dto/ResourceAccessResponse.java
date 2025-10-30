package com.dsh.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceAccessResponse {
    
    private String resourceType;
    private String resourceSelectionType;
    private String permissionLevel;
    private Set<String> resourceIds;
}
