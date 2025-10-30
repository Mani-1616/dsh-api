package com.dsh.api.service;

import com.dsh.api.dto.UserCompactResponse;
import com.dsh.api.dto.GatewayResponse;
import com.dsh.api.dto.ContentResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.entity.UserEntity;
import com.dsh.api.entity.UserGroupEntity;
import com.dsh.api.entity.GroupsEntity;
import com.dsh.api.entity.RolesEntity;
import com.dsh.api.entity.ResourceAccess;
import com.dsh.api.entity.ResourceType;
import com.dsh.api.entity.ResourceSelectionType;
import com.dsh.api.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserCompactService {
    
    private final UserService userService;
    private final GroupMembersService groupMembersService;
    private final GroupsService groupsService;
    private final RolesService rolesService;
    private final OrganisationService organisationService;
    private final PermissionService permissionService;
    private final UserPermissionService userPermissionService;
    private final GatewayService gatewayService;
    private final ContentService contentService;
    
    @Autowired
    public UserCompactService(UserService userService,
                             GroupMembersService groupMembersService,
                             GroupsService groupsService,
                             RolesService rolesService,
                             OrganisationService organisationService,
                             PermissionService permissionService,
                             UserPermissionService userPermissionService,
                             GatewayService gatewayService,
                             ContentService contentService) {
        this.userService = userService;
        this.groupMembersService = groupMembersService;
        this.groupsService = groupsService;
        this.rolesService = rolesService;
        this.organisationService = organisationService;
        this.permissionService = permissionService;
        this.userPermissionService = userPermissionService;
        this.gatewayService = gatewayService;
        this.contentService = contentService;
    }
    
    /**
     * Get user compact information including permissions and resource access
     */
    public UserCompactResponse getUserCompact(String orgId, String userId) {
        // Check if user exists
        Optional<UserEntity> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) {
            throw new BadRequestException("User with ID '" + userId + "' not found");
        }
        
        UserEntity user = userOpt.get();

        // Check if organization is active (for trial orgs, check validity)
        if (!organisationService.isTrialOrgActive(orgId)) {
            throw new BadRequestException("Organization '" + orgId + "' is not active or has expired");
        }

        // Get organization name from OrganisationService
        String orgName = getOrganizationName(orgId);

        // Determine user type and build response
        if (user.isSuperAdmin()) {
            return buildUserCompactResponse(userId, orgId, orgName, true, true);
        }

        // Check if user is member of the organization
        if (!userService.isUserMemberOfOrganization(orgId, userId)) {
            throw new BadRequestException("User '" + userId + "' is not a member of organization '" + orgId + "'");
        }

        // Get user's groups in this organization
        List<UserGroupEntity> userGroups = groupMembersService.getUserGroupsByUserIdAndOrgId(userId, orgId);
        
        // Get all groups and their roles using GroupsService
        List<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toList());
        
        List<GroupsEntity> groups = groupsService.getGroupsByIds(groupIds);
        
        // Check if user is org admin (has ORG_ADMIN_GROUP)
        boolean isOrgAdmin = groups.stream()
                .anyMatch(group -> "ORG_ADMIN_GROUP".equals(group.getName()));
        
        if (isOrgAdmin) {
            return buildUserCompactResponse(userId, orgId, orgName, false, true);
        }
        
        // Build regular user response
        return buildRegularUserResponse(userId, orgId, orgName, groups);
    }
    
    /**
     * Get organization name from OrganisationService
     */
    private String getOrganizationName(String orgId) {
        try {
            return organisationService.getOrganisationById(orgId)
                    .map(org -> org.getDisplayName() != null ? org.getDisplayName() : org.getName())
                    .orElse(orgId);
        } catch (Exception e) {
            // Fallback to orgId if service call fails
            return orgId;
        }
    }
    
    /**
     * Build unified user compact response for portal super admin and org admin
     */
    private UserCompactResponse buildUserCompactResponse(String userId, String orgId, String orgName, 
                                                        boolean portalSuperAdmin, boolean orgAdmin) {
        // Create resource access for all resource types with admin access
        List<UserCompactResponse.ResourceAccessInfo> resourceAccess = List.of(
                UserCompactResponse.ResourceAccessInfo.builder()
                        .resourceType("GATEWAY")
                        .resourceSelectionType("ALL")
                        .permissionLevel("ADMIN")
                        .resourceIds(null) // null for ALL type
                        .build(),
                UserCompactResponse.ResourceAccessInfo.builder()
                        .resourceType("DIGITAL_CONTENT")
                        .resourceSelectionType("ALL")
                        .permissionLevel("ADMIN")
                        .resourceIds(null) // null for ALL type
                        .build()
        );
        
        // All permissions for portal super admin and org admin
        List<String> permissions = permissionService.getAllPermissionNames();
        
        return UserCompactResponse.builder()
                .userId(userId)
                .portalSuperAdmin(portalSuperAdmin)
                .orgId(orgId)
                .orgName(orgName)
                .orgAdmin(orgAdmin)
                .permissions(permissions)
                .resourceAccess(resourceAccess)
                .build();
    }
    
    /**
     * Build response for regular user
     */
    private UserCompactResponse buildRegularUserResponse(String userId, String orgId, String orgName, List<GroupsEntity> groups) {
        Set<String> allPermissions = new HashSet<>();
        List<UserCompactResponse.ResourceAccessInfo> allResourceAccess = new ArrayList<>();
        
        // Get all role IDs from user's groups
        Set<String> allRoleIds = groups.stream()
                .flatMap(group -> group.getRoleIds().stream())
                .collect(Collectors.toSet());
        
        // Get all roles using RolesService
        List<RolesEntity> roles = rolesService.getRolesByIds(allRoleIds);
        
        // Collect all permissions with hierarchy
        for (RolesEntity role : roles) {
            for (String permission : role.getPermissions()) {
                allPermissions.addAll(userPermissionService.expandPermissionHierarchy(permission));
            }
        }
        
        // Collect all resource access from groups
        for (GroupsEntity group : groups) {
            if (group.getResourceAccesses() != null) {
                for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                    allResourceAccess.add(UserCompactResponse.ResourceAccessInfo.builder()
                            .resourceType(resourceAccess.getResourceType() != null ? resourceAccess.getResourceType().name() : null)
                            .resourceSelectionType(resourceAccess.getResourceSelectionType() != null ? resourceAccess.getResourceSelectionType().name() : null)
                            .permissionLevel(resourceAccess.getPermissionLevel() != null ? resourceAccess.getPermissionLevel().name() : null)
                            .resourceIds(resourceAccess.getResourceIds())
                            .build());
                }
            }
        }
        
        return UserCompactResponse.builder()
                .userId(userId)
                .portalSuperAdmin(false)
                .orgId(orgId)
                .orgName(orgName)
                .orgAdmin(false)
                .permissions(new ArrayList<>(allPermissions))
                .resourceAccess(allResourceAccess)
                .build();
    }
    
    
    /**
     * Get user groups in a specific organization
     */
    public List<Object> getUserGroups(String orgId, String userId) {
        // Check if user exists
        Optional<UserEntity> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) {
            throw new BadRequestException("User with ID '" + userId + "' not found");
        }
        
        // Check if user is member of the organization
        if (!userService.isUserMemberOfOrganization(orgId, userId)) {
            throw new BadRequestException("User '" + userId + "' is not a member of organization '" + orgId + "'");
        }
        
        // Get user's groups in this organization
        List<UserGroupEntity> userGroups = groupMembersService.getUserGroupsByUserIdAndOrgId(userId, orgId);
        
        if (userGroups.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Get all groups and return them as a list of objects
        List<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toList());
        
        List<GroupsEntity> groups = groupsService.getGroupsByIds(groupIds);
        
        // Convert to list of objects for JSON serialization
        return groups.stream()
                .map(group -> {
                    Map<String, Object> groupMap = new HashMap<>();
                    groupMap.put("id", group.getId());
                    groupMap.put("name", group.getName());
                    groupMap.put("description", group.getDescription());
                    groupMap.put("defaultGroup", group.isDefaultGroup());
                    return groupMap;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get user accessible gateways based on their group memberships and permissions
     */
    public PageResponse<GatewayResponse> getUserAccessibleGateways(String orgId, String userId, int page, int size) {
        // Check if user exists
        Optional<UserEntity> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) {
            throw new BadRequestException("User with ID '" + userId + "' not found");
        }
        
        UserEntity user = userOpt.get();
        
        // Check if organization is active (for trial orgs, check validity)
        if (!organisationService.isTrialOrgActive(orgId)) {
            throw new BadRequestException("Organization '" + orgId + "' is not active or has expired");
        }
        
        // For super admin, return all gateways in any organization with pagination
        if (user.isSuperAdmin()) {
            return gatewayService.getAllGateways(orgId, page, size);
        }
        
        // Check if user is member of the organization
        if (!userService.isUserMemberOfOrganization(orgId, userId)) {
            throw new BadRequestException("User '" + userId + "' is not a member of organization '" + orgId + "'");
        }
        
        // Get user's groups in this organization
        List<UserGroupEntity> userGroups = groupMembersService.getUserGroupsByUserIdAndOrgId(userId, orgId);
        
        if (userGroups.isEmpty()) {
            return createEmptyGatewayPageResponse(page, size);
        }
        
        // Get all groups and their resource access
        List<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toList());
        
        List<GroupsEntity> groups = groupsService.getGroupsByIds(groupIds);
        
        // Check if user has access to all gateways (ORG_ADMIN_GROUP or ALL access)
        boolean hasAllAccess = groups.stream()
                .anyMatch(group -> "ORG_ADMIN_GROUP".equals(group.getName()));
        
        if (!hasAllAccess) {
            // Check for ALL access in resource access
            for (GroupsEntity group : groups) {
                if (group.getResourceAccesses() != null) {
                    for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                        if (resourceAccess.getResourceType() == ResourceType.GATEWAY &&
                            resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL) {
                            hasAllAccess = true;
                            break;
                        }
                    }
                }
                if (hasAllAccess) {
                    break;
                }
            }
        }
        
        if (hasAllAccess) {
            // User has access to all gateways - use existing pagination
            return gatewayService.getAllGateways(orgId, page, size);
        }
        
        // Merge resource access from all groups for specific gateway IDs
        Set<String> accessibleGatewayIds = new HashSet<>();
        
        for (GroupsEntity group : groups) {
            if (group.getResourceAccesses() != null) {
                for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                    if (resourceAccess.getResourceType() == ResourceType.GATEWAY &&
                        resourceAccess.getResourceSelectionType() == ResourceSelectionType.SELECTED &&
                        resourceAccess.getResourceIds() != null) {
                        accessibleGatewayIds.addAll(resourceAccess.getResourceIds());
                    }
                }
            }
        }
        
        if (accessibleGatewayIds.isEmpty()) {
            return createEmptyGatewayPageResponse(page, size);
        }
        
        // Get all gateways and filter by accessible IDs, then apply pagination
        List<GatewayResponse> allGateways = gatewayService.getAllGateways(orgId, 1, Integer.MAX_VALUE).getContent();
        List<GatewayResponse> accessibleGateways = allGateways.stream()
                .filter(gateway -> accessibleGatewayIds.contains(gateway.getId()))
                .collect(Collectors.toList());
        
        // Apply pagination manually
        return createPaginatedGatewayResponse(accessibleGateways, page, size);
    }
    
    /**
     * Get user accessible contents based on their group memberships and permissions
     */
    public PageResponse<ContentResponse> getUserAccessibleContents(String orgId, String userId, int page, int size) {
        // Check if user exists
        Optional<UserEntity> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) {
            throw new BadRequestException("User with ID '" + userId + "' not found");
        }
        
        UserEntity user = userOpt.get();
        
        // Check if organization is active (for trial orgs, check validity)
        if (!organisationService.isTrialOrgActive(orgId)) {
            throw new BadRequestException("Organization '" + orgId + "' is not active or has expired");
        }
        
        // For super admin, return all contents in any organization with pagination
        if (user.isSuperAdmin()) {
            return contentService.getAllContents(orgId, page, size);
        }
        
        // Check if user is member of the organization
        if (!userService.isUserMemberOfOrganization(orgId, userId)) {
            throw new BadRequestException("User '" + userId + "' is not a member of organization '" + orgId + "'");
        }
        
        // Get user's groups in this organization
        List<UserGroupEntity> userGroups = groupMembersService.getUserGroupsByUserIdAndOrgId(userId, orgId);
        
        if (userGroups.isEmpty()) {
            return createEmptyContentPageResponse(page, size);
        }
        
        // Get all groups and their resource access
        List<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toList());
        
        List<GroupsEntity> groups = groupsService.getGroupsByIds(groupIds);
        
        // Check if user has access to all contents (ORG_ADMIN_GROUP or ALL access)
        boolean hasAllAccess = groups.stream()
                .anyMatch(group -> "ORG_ADMIN_GROUP".equals(group.getName()));
        
        if (!hasAllAccess) {
            // Check for ALL access in resource access
            for (GroupsEntity group : groups) {
                if (group.getResourceAccesses() != null) {
                    for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                        if (resourceAccess.getResourceType() == ResourceType.DIGITAL_CONTENT &&
                            resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL) {
                            hasAllAccess = true;
                            break;
                        }
                    }
                }
                if (hasAllAccess) {
                    break;
                }
            }
        }
        
        if (hasAllAccess) {
            // User has access to all contents - use existing pagination
            return contentService.getAllContents(orgId, page, size);
        }
        
        // Merge resource access from all groups for specific content IDs
        Set<String> accessibleContentIds = new HashSet<>();
        
        for (GroupsEntity group : groups) {
            if (group.getResourceAccesses() != null) {
                for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                    if (resourceAccess.getResourceType() == ResourceType.DIGITAL_CONTENT &&
                        resourceAccess.getResourceSelectionType() == ResourceSelectionType.SELECTED &&
                        resourceAccess.getResourceIds() != null) {
                        accessibleContentIds.addAll(resourceAccess.getResourceIds());
                    }
                }
            }
        }
        
        if (accessibleContentIds.isEmpty()) {
            return createEmptyContentPageResponse(page, size);
        }
        
        // Get all contents and filter by accessible IDs, then apply pagination
        List<ContentResponse> allContents = contentService.getAllContents(orgId, 1, Integer.MAX_VALUE).getContent();
        List<ContentResponse> accessibleContents = allContents.stream()
                .filter(content -> accessibleContentIds.contains(content.getId()))
                .collect(Collectors.toList());
        
        // Apply pagination manually
        return createPaginatedContentResponse(accessibleContents, page, size);
    }
    
    /**
     * Create empty page response for gateways
     */
    private PageResponse<GatewayResponse> createEmptyGatewayPageResponse(int page, int size) {
        return PageResponse.<GatewayResponse>builder()
                .content(new ArrayList<>())
                .totalPages(0)
                .totalElements(0L)
                .pageNumber(page)
                .pageSize(size)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
    
    /**
     * Create empty page response for contents
     */
    private PageResponse<ContentResponse> createEmptyContentPageResponse(int page, int size) {
        return PageResponse.<ContentResponse>builder()
                .content(new ArrayList<>())
                .totalPages(0)
                .totalElements(0L)
                .pageNumber(page)
                .pageSize(size)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
    
    /**
     * Create paginated response for gateways
     */
    private PageResponse<GatewayResponse> createPaginatedGatewayResponse(List<GatewayResponse> allGateways, int page, int size) {
        int totalElements = allGateways.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, totalElements);
        
        List<GatewayResponse> paginatedGateways = allGateways.subList(startIndex, endIndex);
        
        return PageResponse.<GatewayResponse>builder()
                .content(paginatedGateways)
                .totalPages(totalPages)
                .totalElements((long) totalElements)
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .build();
    }
    
    /**
     * Create paginated response for contents
     */
    private PageResponse<ContentResponse> createPaginatedContentResponse(List<ContentResponse> allContents, int page, int size) {
        int totalElements = allContents.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, totalElements);
        
        List<ContentResponse> paginatedContents = allContents.subList(startIndex, endIndex);
        
        return PageResponse.<ContentResponse>builder()
                .content(paginatedContents)
                .totalPages(totalPages)
                .totalElements((long) totalElements)
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .build();
    }
}
