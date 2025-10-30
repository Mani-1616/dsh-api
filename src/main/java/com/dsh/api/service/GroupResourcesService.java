package com.dsh.api.service;

import com.dsh.api.dto.BulkAssignResourcesRequest;
import com.dsh.api.dto.BulkUnassignResourcesRequest;
import com.dsh.api.dto.ContentResponse;
import com.dsh.api.dto.GatewayResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateResourcePermissionRequest;
import com.dsh.api.entity.*;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.GroupsEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GroupResourcesService {

    private final GroupsEntityRepository groupsRepository;
    private final GatewayService gatewayService;
    private final ContentService contentService;

    @Autowired
    public GroupResourcesService(GroupsEntityRepository groupsRepository,
                                GatewayService gatewayService,
                                ContentService contentService) {
        this.groupsRepository = groupsRepository;
        this.gatewayService = gatewayService;
        this.contentService = contentService;
    }

    /**
     * Bulk assign resources to a custom group
     */
    public void bulkAssignResources(String orgId, String groupId, BulkAssignResourcesRequest request, String assignedBy) {
        // Validate group exists, belongs to organisation, and is custom
        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        if (groupOpt.isEmpty() || !groupOpt.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        GroupsEntity group = groupOpt.get();
        if (group.isDefaultGroup()) {
            throw new BadRequestException("Resource management is only supported for custom groups");
        }

        // Validate all resources exist and belong to the organisation
        validateResourcesInOrganisation(orgId, request.getResourceType(), request.getResourceIds());

        // Get or create resource access for this resource type
        ResourceAccess resourceAccess = getOrCreateResourceAccess(group, request.getResourceType());
        
        // Add new resource IDs to the existing set
        if (resourceAccess.getResourceIds() == null) {
            resourceAccess.setResourceIds(new HashSet<>());
        }
        resourceAccess.getResourceIds().addAll(request.getResourceIds());
        resourceAccess.setResourceSelectionType(ResourceSelectionType.SELECTED);
        
        // Set the permission level for this resource access
        resourceAccess.setPermissionLevel(request.getPermissionLevel());

        // Save the updated group
        groupsRepository.save(group);
    }

    /**
     * Bulk unassign resources from a custom group
     */
    public void bulkUnassignResources(String orgId, String groupId, BulkUnassignResourcesRequest request) {
        // Validate group exists, belongs to organisation, and is custom
        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        if (groupOpt.isEmpty() || !groupOpt.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        GroupsEntity group = groupOpt.get();
        if (group.isDefaultGroup()) {
            throw new BadRequestException("Resource management is only supported for custom groups");
        }

        // Find resource access for this resource type and permission level
        Optional<ResourceAccess> resourceAccessOpt = findResourceAccess(group, request.getResourceType(), request.getPermissionLevel());
        if (resourceAccessOpt.isEmpty()) {
            return; // No resource access exists for this type and permission level, nothing to unassign
        }

        ResourceAccess resourceAccess = resourceAccessOpt.get();
        if (resourceAccess.getResourceIds() != null) {
            resourceAccess.getResourceIds().removeAll(request.getResourceIds());
            
            // If no resources left, remove the resource access
            if (resourceAccess.getResourceIds().isEmpty()) {
                group.getResourceAccesses().remove(resourceAccess);
            }
        }

        // Save the updated group
        groupsRepository.save(group);
    }

    /**
     * Update permission level for existing resource access
     */
    public void updateResourcePermission(String orgId, String groupId, UpdateResourcePermissionRequest request) {
        // Validate group exists, belongs to organisation, and is custom
        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        if (groupOpt.isEmpty() || !groupOpt.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        GroupsEntity group = groupOpt.get();
        if (group.isDefaultGroup()) {
            throw new BadRequestException("Resource management is only supported for custom groups");
        }

        // Find existing resource access for this resource type
        Optional<ResourceAccess> resourceAccessOpt = findResourceAccess(group, request.getResourceType());
        if (resourceAccessOpt.isEmpty()) {
            throw new BadRequestException("No resource access found for resource type: " + request.getResourceType());
        }

        ResourceAccess resourceAccess = resourceAccessOpt.get();
        
        // Update the permission level
        resourceAccess.setPermissionLevel(request.getNewPermissionLevel());

        // Save the updated group
        groupsRepository.save(group);
    }

    /**
     * Get selected gateways for a group with pagination
     */
    public PageResponse<GatewayResponse> getSelectedGateways(String orgId, String groupId, int page, int size) {
        // Validate group exists and belongs to organisation
        validateGroupExists(orgId, groupId);

        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        GroupsEntity group = groupOpt.get();

        // Find resource access for gateway type
        Optional<ResourceAccess> resourceAccessOpt = findResourceAccess(group, ResourceType.GATEWAY);
        if (resourceAccessOpt.isEmpty()) {
            // No resource access exists, return empty page
            return createEmptyPageResponse(page, size);
        }

        ResourceAccess resourceAccess = resourceAccessOpt.get();

        // Check if resource access type is "ALL"
        if (resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL) {
            // Group has access to all gateways in the organisation
            return gatewayService.getAllGateways(orgId, page, size);
        }

        // Get selected gateways from resource IDs
        final Set<String> selectedGatewayIds = resourceAccess.getResourceIds();
        if (selectedGatewayIds == null || selectedGatewayIds.isEmpty()) {
            return createEmptyPageResponse(page, size);
        }

        // Get gateways with pagination
        List<GatewayResponse> allGateways = gatewayService.getAllGateways(orgId, 1, Integer.MAX_VALUE).getContent();
        List<GatewayResponse> selectedGateways = allGateways.stream()
                .filter(gateway -> selectedGatewayIds.contains(gateway.getId()))
                .collect(Collectors.toList());

        // Apply pagination manually
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, selectedGateways.size());
        List<GatewayResponse> paginatedGateways = selectedGateways.subList(startIndex, endIndex);

        int totalPages = (int) Math.ceil((double) selectedGateways.size() / size);

        return PageResponse.<GatewayResponse>builder()
                .content(paginatedGateways)
                .totalPages(totalPages)
                .totalElements((long) selectedGateways.size())
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .build();
    }

    /**
     * Get non-selected gateways for a group with pagination
     */
    public PageResponse<GatewayResponse> getNonSelectedGateways(String orgId, String groupId, int page, int size) {
        // Validate group exists and belongs to organisation
        validateGroupExists(orgId, groupId);

        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        GroupsEntity group = groupOpt.get();

        // Find resource access for gateway type
        Optional<ResourceAccess> resourceAccessOpt = findResourceAccess(group, ResourceType.GATEWAY);
        if (resourceAccessOpt.isEmpty()) {
            // No resource access exists, return all gateways in the organisation
            return gatewayService.getAllGateways(orgId, page, size);
        }

        ResourceAccess resourceAccess = resourceAccessOpt.get();

        // Check if resource access type is "ALL"
        if (resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL) {
            // Group has access to all gateways, so no non-selected gateways
            return createEmptyPageResponse(page, size);
        }

        // Get all gateways in the organisation
        PageResponse<GatewayResponse> allGatewaysPage = gatewayService.getAllGateways(orgId, page, size);

        // Get selected gateway IDs
        final Set<String> selectedGatewayIds = resourceAccess.getResourceIds() != null ? 
                resourceAccess.getResourceIds() : new HashSet<>();

        // Filter out selected gateways
        List<GatewayResponse> nonSelectedGateways = allGatewaysPage.getContent().stream()
                .filter(gateway -> !selectedGatewayIds.contains(gateway.getId()))
                .collect(Collectors.toList());

        return PageResponse.<GatewayResponse>builder()
                .content(nonSelectedGateways)
                .totalPages(allGatewaysPage.getTotalPages())
                .totalElements(allGatewaysPage.getTotalElements() - selectedGatewayIds.size())
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= allGatewaysPage.getTotalPages())
                .hasNext(page < allGatewaysPage.getTotalPages())
                .hasPrevious(page > 1)
                .build();
    }

    /**
     * Get selected contents for a group with pagination
     */
    public PageResponse<ContentResponse> getSelectedContents(String orgId, String groupId, int page, int size) {
        // Validate group exists and belongs to organisation
        validateGroupExists(orgId, groupId);

        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        GroupsEntity group = groupOpt.get();

        // Find resource access for content type
        Optional<ResourceAccess> resourceAccessOpt = findResourceAccess(group, ResourceType.DIGITAL_CONTENT);
        if (resourceAccessOpt.isEmpty()) {
            // No resource access exists, return empty page
            return createEmptyContentPageResponse(page, size);
        }

        ResourceAccess resourceAccess = resourceAccessOpt.get();

        // Check if resource access type is "ALL"
        if (resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL) {
            // Group has access to all contents in the organisation
            return contentService.getAllContents(orgId, page, size);
        }

        // Get selected contents from resource IDs
        final Set<String> selectedContentIds = resourceAccess.getResourceIds();
        if (selectedContentIds == null || selectedContentIds.isEmpty()) {
            return createEmptyContentPageResponse(page, size);
        }

        // Get contents with pagination
        List<ContentResponse> allContents = contentService.getAllContents(orgId, 1, Integer.MAX_VALUE).getContent();
        List<ContentResponse> selectedContents = allContents.stream()
                .filter(content -> selectedContentIds.contains(content.getId()))
                .collect(Collectors.toList());

        // Apply pagination manually
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, selectedContents.size());
        List<ContentResponse> paginatedContents = selectedContents.subList(startIndex, endIndex);

        int totalPages = (int) Math.ceil((double) selectedContents.size() / size);

        return PageResponse.<ContentResponse>builder()
                .content(paginatedContents)
                .totalPages(totalPages)
                .totalElements((long) selectedContents.size())
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .build();
    }

    /**
     * Get non-selected contents for a group with pagination
     */
    public PageResponse<ContentResponse> getNonSelectedContents(String orgId, String groupId, int page, int size) {
        // Validate group exists and belongs to organisation
        validateGroupExists(orgId, groupId);

        Optional<GroupsEntity> groupOpt = groupsRepository.findById(groupId);
        GroupsEntity group = groupOpt.get();

        // Find resource access for content type
        Optional<ResourceAccess> resourceAccessOpt = findResourceAccess(group, ResourceType.DIGITAL_CONTENT);
        if (resourceAccessOpt.isEmpty()) {
            // No resource access exists, return all contents in the organisation
            return contentService.getAllContents(orgId, page, size);
        }

        ResourceAccess resourceAccess = resourceAccessOpt.get();

        // Check if resource access type is "ALL"
        if (resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL) {
            // Group has access to all contents, so no non-selected contents
            return createEmptyContentPageResponse(page, size);
        }

        // Get all contents in the organisation
        PageResponse<ContentResponse> allContentsPage = contentService.getAllContents(orgId, page, size);

        // Get selected content IDs
        final Set<String> selectedContentIds = resourceAccess.getResourceIds() != null ? 
                resourceAccess.getResourceIds() : new HashSet<>();

        // Filter out selected contents
        List<ContentResponse> nonSelectedContents = allContentsPage.getContent().stream()
                .filter(content -> !selectedContentIds.contains(content.getId()))
                .collect(Collectors.toList());

        return PageResponse.<ContentResponse>builder()
                .content(nonSelectedContents)
                .totalPages(allContentsPage.getTotalPages())
                .totalElements(allContentsPage.getTotalElements() - selectedContentIds.size())
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= allContentsPage.getTotalPages())
                .hasNext(page < allContentsPage.getTotalPages())
                .hasPrevious(page > 1)
                .build();
    }

    /**
     * Get or create resource access for a specific resource type
     */
    private ResourceAccess getOrCreateResourceAccess(GroupsEntity group, ResourceType resourceType) {
        if (group.getResourceAccesses() == null) {
            group.setResourceAccesses(new ArrayList<>());
        }

        // Look for existing resource access
        Optional<ResourceAccess> existingAccess = group.getResourceAccesses().stream()
                .filter(ra -> ra.getResourceType() == resourceType)
                .findFirst();

        if (existingAccess.isPresent()) {
            return existingAccess.get();
        }

        // Create new resource access
        ResourceAccess newAccess = ResourceAccess.builder()
                .resourceType(resourceType)
                .permissionLevel(PermissionLevel.NONE) // Default permission level
                .resourceSelectionType(ResourceSelectionType.SELECTED)
                .resourceIds(new HashSet<>())
                .build();

        group.getResourceAccesses().add(newAccess);
        return newAccess;
    }

    /**
     * Find resource access for a specific resource type
     */
    private Optional<ResourceAccess> findResourceAccess(GroupsEntity group, ResourceType resourceType) {
        if (group.getResourceAccesses() == null) {
            return Optional.empty();
        }

        return group.getResourceAccesses().stream()
                .filter(ra -> ra.getResourceType() == resourceType)
                .findFirst();
    }

    /**
     * Find resource access for a specific resource type and permission level
     */
    private Optional<ResourceAccess> findResourceAccess(GroupsEntity group, ResourceType resourceType, PermissionLevel permissionLevel) {
        if (group.getResourceAccesses() == null) {
            return Optional.empty();
        }

        return group.getResourceAccesses().stream()
                .filter(ra -> ra.getResourceType() == resourceType && ra.getPermissionLevel() == permissionLevel)
                .findFirst();
    }

    /**
     * Validate that all resources exist and belong to the organisation
     */
    private void validateResourcesInOrganisation(String orgId, ResourceType resourceType, Set<String> resourceIds) {
        for (String resourceId : resourceIds) {
            boolean exists = false;
            if (resourceType == ResourceType.GATEWAY) {
                exists = gatewayService.validateGatewayInOrganisation(orgId, resourceId);
            } else if (resourceType == ResourceType.DIGITAL_CONTENT) {
                exists = contentService.validateContentInOrganisation(orgId, resourceId);
            }

            if (!exists) {
                throw new BadRequestException("Resource with ID '" + resourceId + "' does not exist or does not belong to this organisation");
            }
        }
    }

    /**
     * Validate group exists and belongs to organisation
     */
    private void validateGroupExists(String orgId, String groupId) {
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        if (group.isEmpty() || !group.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }
    }

    /**
     * Create empty page response for gateways
     */
    private PageResponse<GatewayResponse> createEmptyPageResponse(int page, int size) {
        return PageResponse.<GatewayResponse>builder()
                .content(new ArrayList<>())
                .totalPages(0)
                .totalElements(0)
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
                .totalElements(0)
                .pageNumber(page)
                .pageSize(size)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
}