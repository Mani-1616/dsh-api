package com.dsh.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleResponse {
    
    private String id;
    private String name;
    private String description;
    @JsonProperty("isCustomRole")
    private boolean isCustomRole;
    private String orgId;
    private Set<String> permissions;
}
