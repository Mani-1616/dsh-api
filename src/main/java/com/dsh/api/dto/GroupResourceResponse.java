package com.dsh.api.dto;

import com.dsh.api.entity.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupResourceResponse {
    private String id;
    private String name;
    private String description;
    private String orgId;
    private ResourceType resourceType;
    private String resourceSelectionType;
    private Set<String> resourceIds;
    private boolean hasAccessToAll; // true if resourceSelectionType is "ALL"
}
