package com.dsh.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCompactResponse {
    private String userId;
    private boolean portalSuperAdmin;
    private String orgId;
    private String orgName;
    private boolean orgAdmin;
    private List<String> permissions;
    private List<ResourceAccessInfo> resourceAccess;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ResourceAccessInfo {
        private String resourceType;
        private String resourceSelectionType;
        private String permissionLevel;
        private Set<String> resourceIds;
    }
} 