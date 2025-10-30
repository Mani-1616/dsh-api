package com.dsh.api.service;

import com.dsh.api.dto.CreateGroupRequest;
import com.dsh.api.dto.GroupResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.ResourceAccessResponse;
import com.dsh.api.dto.UpdateGroupRequest;
import com.dsh.api.entity.*;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.GroupsEntityRepository;
import com.dsh.api.repository.RolesEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GroupsService {

    @Autowired
    private GroupsEntityRepository groupsRepository;

    @Autowired
    private RolesEntityRepository rolesRepository;

    @Autowired
    private GroupMembersService groupMembersService;


    /**
     * Get all groups in an organisation with pagination
     */
    public PageResponse<GroupResponse> getAllGroupsInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); 
        Page<GroupsEntity> groupPage = groupsRepository.findByOrgId(orgId, pageable);
        return convertToPageResponse(groupPage, page);
    }

    /**
     * Get all default groups in an organisation with pagination
     */
    public PageResponse<GroupResponse> getDefaultGroupsInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); 
        Page<GroupsEntity> groupPage = groupsRepository.findByOrgIdAndDefaultGroup(orgId, true, pageable);
        return convertToPageResponse(groupPage, page);
    }

    /**
     * Get all custom groups in an organisation with pagination
     */
    public PageResponse<GroupResponse> getCustomGroupsInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); 
        Page<GroupsEntity> groupPage = groupsRepository.findByOrgIdAndDefaultGroup(orgId, false, pageable);
        return convertToPageResponse(groupPage, page);
    }

    /**
     * Get a specific group by ID
     */
    public Optional<GroupResponse> getGroupById(String orgId, String groupId) {
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        if (group.isPresent() && group.get().getOrgId().equals(orgId)) {
            return Optional.of(convertToResponse(group.get()));
        }
        return Optional.empty();
    }

    /**
     * Create a custom group
     */
    public GroupResponse createCustomGroup(String orgId, CreateGroupRequest request, String createdBy) {
        // Validate that group name is unique within the organisation
        if (groupsRepository.existsByOrgIdAndName(orgId, request.getName())) {
            throw new BadRequestException("Group with name '" + request.getName() + "' already exists in this organisation");
        }

        // Validate roles exist and belong to the organisation
        validateRoles(orgId, request.getRoleIds());

        LocalDateTime now = LocalDateTime.now();
        GroupsEntity group = GroupsEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .orgId(orgId)
                .defaultGroup(false)
                .roleIds(request.getRoleIds())
                .createdAt(now)
                .updatedAt(now)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();

        GroupsEntity savedGroup = groupsRepository.save(group);
        return convertToResponse(savedGroup);
    }

    /**
     * Update a custom group
     */
    public Optional<GroupResponse> updateCustomGroup(String orgId, String groupId, UpdateGroupRequest request, String updatedBy) {
        Optional<GroupsEntity> existingGroup = groupsRepository.findById(groupId);
        
        if (existingGroup.isEmpty() || !existingGroup.get().getOrgId().equals(orgId)) {
            return Optional.empty();
        }

        GroupsEntity group = existingGroup.get();
        
        // Only custom groups can be updated
        if (group.isDefaultGroup()) {
            throw new BadRequestException("Default groups cannot be updated");
        }

        // Validate roles exist and belong to the organisation
        validateRoles(orgId, request.getRoleIds());

        // Update fields if provided
        if (request.getName() != null) {
            // Check if new name conflicts with existing groups in the same organisation (excluding current group)
            Optional<GroupsEntity> conflictingGroup = groupsRepository.findByOrgIdAndName(orgId, request.getName());
            if (conflictingGroup.isPresent() && !conflictingGroup.get().getId().equals(groupId)) {
                throw new BadRequestException("Group with name '" + request.getName() + "' already exists in this organisation");
            }
            group.setName(request.getName());
        }

        if (request.getDescription() != null) {
            group.setDescription(request.getDescription());
        }

        if (request.getRoleIds() != null) {
            group.setRoleIds(request.getRoleIds());
        }

        // Update audit fields
        group.setUpdatedAt(LocalDateTime.now());
        group.setUpdatedBy(updatedBy);

        GroupsEntity updatedGroup = groupsRepository.save(group);
        return Optional.of(convertToResponse(updatedGroup));
    }

    /**
     * Delete a custom group
     */
    public boolean deleteCustomGroup(String orgId, String groupId) {
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        
        if (group.isEmpty() || !group.get().getOrgId().equals(orgId)) {
            return false;
        }

        // Only custom groups can be deleted
        if (group.get().isDefaultGroup()) {
            throw new BadRequestException("Default groups cannot be deleted");
        }

        // Delete all user-group entries for this group
        groupMembersService.deleteAllUserGroupEntriesForGroup(groupId);
        
        // Note: Resource sets are now stored directly in the group, so no separate cleanup needed

        // Finally, delete the group itself
        groupsRepository.deleteById(groupId);
        return true;
    }

    public boolean deleteAllGroupsForOrganisation(String orgId) {
        List<GroupsEntity> groups = groupsRepository.findByOrgId(orgId);
        if (groups.isEmpty()) {
            return false;
        }

        // Delete all user-group entries for the entire organisation first
        groupMembersService.deleteAllUserGroupEntriesForOrganisation(orgId);

        // Delete all groups for the organisation
        groupsRepository.deleteAll(groups);
        return true;
    }

    /**
     * Validate that all role IDs exist and belong to the organisation
     */
    private void validateRoles(String orgId, Set<String> roleIds) {
        for (String roleId : roleIds) {
            Optional<RolesEntity> role = rolesRepository.findById(roleId);
            if (role.isEmpty() || !role.get().getOrgId().equals(orgId)) {
                throw new BadRequestException("Role with ID '" + roleId + "' does not exist in this organisation");
            }
        }
    }

    /**
     * Convert GroupsEntity to GroupResponse
     */
    private GroupResponse convertToResponse(GroupsEntity group) {
        return GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .defaultGroup(group.isDefaultGroup())
                .orgId(group.getOrgId())
                .roleIds(group.getRoleIds())
                .resourceAccesses(convertResourceAccesses(group.getResourceAccesses()))
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .createdBy(group.getCreatedBy())
                .updatedBy(group.getUpdatedBy())
                .build();
    }

    /**
     * Convert ResourceAccess list to ResourceAccessResponse list
     */
    private List<ResourceAccessResponse> convertResourceAccesses(List<ResourceAccess> resourceAccesses) {
        if (resourceAccesses == null || resourceAccesses.isEmpty()) {
            return List.of();
        }
        return resourceAccesses.stream()
                .map(ra -> ResourceAccessResponse.builder()
                        .resourceType(ra.getResourceType() != null ? ra.getResourceType().name() : null)
                        .resourceSelectionType(ra.getResourceSelectionType() != null ? ra.getResourceSelectionType().name() : null)
                        .permissionLevel(ra.getPermissionLevel() != null ? ra.getPermissionLevel().name() : null)
                        .resourceIds(ra.getResourceIds())
                        .build())
                .collect(Collectors.toList());
    }

    private PageResponse<GroupResponse> convertToPageResponse(Page<GroupsEntity> page, int pageNumber) {
        return PageResponse.<GroupResponse>builder()
                .content(page.getContent().stream().map(this::convertToResponse).collect(Collectors.toList()))
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageNumber(pageNumber)
                .pageSize(page.getSize())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    /**
     * Create default groups for a new organization
     * This method creates the 6 required default groups when an organization is created
     */
    public void createDefaultGroupsForOrganization(String orgId, String createdBy) {
        // Create 6 default groups with their roles and resource access
        createOrgAdminGroup(orgId, createdBy);
        createGatewayManagerGroup(orgId, createdBy);
        createContentManagerGroup(orgId, createdBy);
        createInternalUserGroup(orgId, createdBy);
        createExternalUserGroup(orgId, createdBy);
        createPublicUserGroup(orgId, createdBy);
    }

    /**
     * Create Organization Admin Group
     */
    private void createOrgAdminGroup(String orgId, String createdBy) {
        String roleId = createDefaultRole(orgId, "ORG_ADMIN", "Organization Administrator with full access", 
                Set.of("org.admin", "gateways.admin", "contents.admin", "users.admin", "roles.admin"), createdBy);

        List<ResourceAccess> resourceAccesses = createResourceAccesses(orgId, 
                List.of(ResourceType.GATEWAY, ResourceType.DIGITAL_CONTENT),
                List.of(PermissionLevel.ADMIN, PermissionLevel.ADMIN));

        createDefaultGroup(orgId, "ORG_ADMIN_GROUP", "Organization Administrators with full access to all resources",
                Set.of(roleId), resourceAccesses, createdBy);
    }

    /**
     * Create Gateway Manager Group
     */
    private void createGatewayManagerGroup(String orgId, String createdBy) {
        String roleId = createDefaultRole(orgId, "GATEWAY_MANAGER", "Gateway Manager with full gateway access", 
                Set.of("gateways.admin", "contents.read", "users.read", "roles.read"), createdBy);

        List<ResourceAccess> resourceAccesses = createResourceAccesses(orgId, 
                List.of(ResourceType.GATEWAY, ResourceType.DIGITAL_CONTENT),
                List.of(PermissionLevel.ADMIN, PermissionLevel.ADMIN));

        createDefaultGroup(orgId, "GATEWAY_MANAGER_GROUP", "Gateway Managers with full access to gateways and contents",
                Set.of(roleId), resourceAccesses, createdBy);
    }

    /**
     * Create Content Manager Group
     */
    private void createContentManagerGroup(String orgId, String createdBy) {
        String roleId = createDefaultRole(orgId, "CONTENT_MANAGER", "Content Manager with full content access", 
                Set.of("contents.admin", "gateways.read", "users.read", "roles.read"), createdBy);

        List<ResourceAccess> resourceAccesses = createResourceAccesses(orgId, 
                List.of(ResourceType.GATEWAY, ResourceType.DIGITAL_CONTENT),
                List.of(PermissionLevel.READ, PermissionLevel.ADMIN));

        createDefaultGroup(orgId, "CONTENT_MANAGER_GROUP", "Content Managers with full access to content and read access to gateways",
                Set.of(roleId), resourceAccesses, createdBy);
    }

    /**
     * Create Internal User Group
     */
    private void createInternalUserGroup(String orgId, String createdBy) {
        String roleId = createDefaultRole(orgId, "INTERNAL_USER", "Internal User with basic access", 
                Set.of("gateways.read", "contents.read", "users.read", "roles.read"), createdBy);

        List<ResourceAccess> resourceAccesses = createResourceAccesses(orgId, 
                List.of(ResourceType.GATEWAY, ResourceType.DIGITAL_CONTENT),
                List.of(PermissionLevel.READ, PermissionLevel.READ));

        createDefaultGroup(orgId, "INTERNAL_USER_GROUP", "Internal Users with read access to all resources",
                Set.of(roleId), resourceAccesses, createdBy);
    }

    /**
     * Create External User Group
     */
    private void createExternalUserGroup(String orgId, String createdBy) {
        // Create External User role
        String externalUserRoleId = createDefaultRole(orgId, "EXTERNAL_USER", "External User with limited access", 
                Set.of("contents.read"), createdBy);

        // Create resource accesses for external users (SELECTED type with empty resource IDs initially)
        List<ResourceAccess> resourceAccesses = List.of(
                ResourceAccess.builder()
                        .resourceType(ResourceType.DIGITAL_CONTENT)
                        .resourceSelectionType(ResourceSelectionType.SELECTED)
                        .permissionLevel(PermissionLevel.READ)
                        .resourceIds(new HashSet<>()) // Empty initially, will be populated later
                        .build()
        );

        // Create the group
        createDefaultGroup(orgId, "EXTERNAL_USER_GROUP", "External Users with limited read access to selected content",
                Set.of(externalUserRoleId), resourceAccesses, createdBy);
    }

    /**
     * Create Public User Group
     */
    private void createPublicUserGroup(String orgId, String createdBy) {
        // Create Public User role
        String publicUserRoleId = createDefaultRole(orgId, "PUBLIC_USER", "Public User with limited access", 
                Set.of("contents.read"), createdBy);

        // Create resource accesses for public users (SELECTED type with empty resource IDs initially)
        List<ResourceAccess> resourceAccesses = List.of(
                ResourceAccess.builder()
                        .resourceType(ResourceType.DIGITAL_CONTENT)
                        .resourceSelectionType(ResourceSelectionType.SELECTED)
                        .permissionLevel(PermissionLevel.READ)
                        .resourceIds(new HashSet<>()) // Empty initially, will be populated later
                        .build()
        );

        // Create the group
        createDefaultGroup(orgId, "PUBLIC_USER_GROUP", "Public Users with limited read access to selected content",
                Set.of(publicUserRoleId), resourceAccesses, createdBy);
    }

    /**
     * Create a default role
     */
    private String createDefaultRole(String orgId, String roleName, String description, Set<String> permissions, String createdBy) {
        LocalDateTime now = LocalDateTime.now();
        RolesEntity role = RolesEntity.builder()
                .name(roleName)
                .description(description)
                .isCustomRole(false)
                .orgId(orgId)
                .permissions(permissions)
                .createdAt(now)
                .updatedAt(now)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();

        RolesEntity savedRole = rolesRepository.save(role);
        return savedRole.getId();
    }

    /**
     * Create a default group
     */
    private void createDefaultGroup(String orgId, String groupName, String description, Set<String> roleIds, 
                                   List<ResourceAccess> resourceAccesses, String createdBy) {
        LocalDateTime now = LocalDateTime.now();
        GroupsEntity group = GroupsEntity.builder()
                .name(groupName)
                .description(description)
                .orgId(orgId)
                .defaultGroup(true)
                .roleIds(roleIds)
                .resourceAccesses(resourceAccesses)
                .createdAt(now)
                .updatedAt(now)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();

        groupsRepository.save(group);
    }


    /**
     * Create resource accesses for given resource types and permission levels
     */
    private List<ResourceAccess> createResourceAccesses(String orgId, List<ResourceType> resourceTypes, List<PermissionLevel> permissionLevels) {
        if (resourceTypes.size() != permissionLevels.size()) {
            throw new IllegalArgumentException("Resource types and permission levels lists must have the same size");
        }

        List<ResourceAccess> resourceAccesses = new ArrayList<>();
        for (int i = 0; i < resourceTypes.size(); i++) {
            resourceAccesses.add(ResourceAccess.builder()
                    .resourceType(resourceTypes.get(i))
                    .resourceSelectionType(ResourceSelectionType.ALL)
                    .permissionLevel(permissionLevels.get(i))
                    .resourceIds(null) // Empty for ALL type
                    .build());
        }
        return resourceAccesses;
    }
    
    /**
     * Get groups by IDs (for internal use)
     */
    public List<GroupsEntity> getGroupsByIds(List<String> groupIds) {
        return groupsRepository.findAllById(groupIds);
    }

    /**
     * Add content to external user group
     */
    public void addContentToExternalUserGroup(String orgId, String contentId) {
        Optional<GroupsEntity> externalGroup = groupsRepository.findByOrgIdAndName(orgId, "EXTERNAL_USER_GROUP");
        if (externalGroup.isPresent()) {
            GroupsEntity group = externalGroup.get();
            // Find the DIGITAL_CONTENT resource access
            group.getResourceAccesses().stream()
                    .filter(ra -> ra.getResourceType() == ResourceType.DIGITAL_CONTENT)
                    .findFirst()
                    .ifPresent(ra -> {
                        if (ra.getResourceIds() == null) {
                            ra.setResourceIds(new HashSet<>());
                        }
                        ra.getResourceIds().add(contentId);
                    });
            groupsRepository.save(group);
        }
    }

    /**
     * Add content to public user group
     */
    public void addContentToPublicUserGroup(String orgId, String contentId) {
        Optional<GroupsEntity> publicGroup = groupsRepository.findByOrgIdAndName(orgId, "PUBLIC_USER_GROUP");
        if (publicGroup.isPresent()) {
            GroupsEntity group = publicGroup.get();
            // Find the DIGITAL_CONTENT resource access
            group.getResourceAccesses().stream()
                    .filter(ra -> ra.getResourceType() == ResourceType.DIGITAL_CONTENT)
                    .findFirst()
                    .ifPresent(ra -> {
                        if (ra.getResourceIds() == null) {
                            ra.setResourceIds(new HashSet<>());
                        }
                        ra.getResourceIds().add(contentId);
                    });
            groupsRepository.save(group);
        }
    }

    /**
     * Remove content from external user group
     */
    public void removeContentFromExternalUserGroup(String orgId, String contentId) {
        Optional<GroupsEntity> externalGroup = groupsRepository.findByOrgIdAndName(orgId, "EXTERNAL_USER_GROUP");
        if (externalGroup.isPresent()) {
            GroupsEntity group = externalGroup.get();
            // Find the DIGITAL_CONTENT resource access
            group.getResourceAccesses().stream()
                    .filter(ra -> ra.getResourceType() == ResourceType.DIGITAL_CONTENT)
                    .findFirst()
                    .ifPresent(ra -> {
                        if (ra.getResourceIds() != null) {
                            ra.getResourceIds().remove(contentId);
                        }
                    });
            groupsRepository.save(group);
        }
    }

    /**
     * Remove content from public user group
     */
    public void removeContentFromPublicUserGroup(String orgId, String contentId) {
        Optional<GroupsEntity> publicGroup = groupsRepository.findByOrgIdAndName(orgId, "PUBLIC_USER_GROUP");
        if (publicGroup.isPresent()) {
            GroupsEntity group = publicGroup.get();
            // Find the DIGITAL_CONTENT resource access
            group.getResourceAccesses().stream()
                    .filter(ra -> ra.getResourceType() == ResourceType.DIGITAL_CONTENT)
                    .findFirst()
                    .ifPresent(ra -> {
                        if (ra.getResourceIds() != null) {
                            ra.getResourceIds().remove(contentId);
                        }
                    });
            groupsRepository.save(group);
        }
    }
}
