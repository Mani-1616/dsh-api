package com.dsh.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupResponse {
    
    private String id;
    private String name;
    private String description;
    @JsonProperty("defaultGroup")
    private boolean defaultGroup;
    private String orgId;
    private Set<String> roleIds;
    private List<ResourceAccessResponse> resourceAccesses;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
