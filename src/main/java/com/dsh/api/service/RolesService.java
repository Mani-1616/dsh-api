package com.dsh.api.service;

import com.dsh.api.dto.CreateRoleRequest;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.RoleResponse;
import com.dsh.api.dto.UpdateRoleRequest;
import com.dsh.api.entity.PermissionsEntity;
import com.dsh.api.entity.RolesEntity;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.PermissionEntityRepository;
import com.dsh.api.repository.RolesEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RolesService {

    @Autowired
    private RolesEntityRepository rolesRepository;

    @Autowired
    private PermissionEntityRepository permissionRepository;

    /**
     * Get all roles in an organisation with pagination
     */
    public PageResponse<RoleResponse> getAllRolesInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        Page<RolesEntity> rolePage = rolesRepository.findByOrgId(orgId, pageable);
        return convertToPageResponse(rolePage, page);
    }

    /**
     * Get all default roles in an organisation with pagination
     */
    public PageResponse<RoleResponse> getDefaultRolesInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        Page<RolesEntity> rolePage = rolesRepository.findByOrgIdAndIsCustomRole(orgId, false, pageable);
        return convertToPageResponse(rolePage, page);
    }

    /**
     * Get all custom roles in an organisation with pagination
     */
    public PageResponse<RoleResponse> getCustomRolesInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        Page<RolesEntity> rolePage = rolesRepository.findByOrgIdAndIsCustomRole(orgId, true, pageable);
        return convertToPageResponse(rolePage, page);
    }

    /**
     * Get a specific role by ID
     */
    public Optional<RoleResponse> getRoleById(String orgId, String roleId) {
        Optional<RolesEntity> role = rolesRepository.findById(roleId);
        if (role.isPresent() && role.get().getOrgId().equals(orgId)) {
            return Optional.of(convertToResponse(role.get()));
        }
        return Optional.empty();
    }

    /**
     * Create a custom role
     */
    public RoleResponse createCustomRole(String orgId, CreateRoleRequest request, String createdBy) {
        // Validate that role name is unique within the organisation
        if (rolesRepository.existsByOrgIdAndName(orgId, request.getName())) {
            throw new BadRequestException("Role with name '" + request.getName() + "' already exists in this organisation");
        }

        // Validate permissions exist
        validatePermissions(request.getPermissions());

        LocalDateTime now = LocalDateTime.now();
        RolesEntity role = RolesEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isCustomRole(true)
                .orgId(orgId)
                .permissions(request.getPermissions())
                .createdAt(now)
                .updatedAt(now)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();

        RolesEntity savedRole = rolesRepository.save(role);
        return convertToResponse(savedRole);
    }

    /**
     * Update a custom role
     */
    public Optional<RoleResponse> updateCustomRole(String orgId, String roleId, UpdateRoleRequest request, String updatedBy) {
        Optional<RolesEntity> existingRole = rolesRepository.findById(roleId);
        
        if (existingRole.isEmpty() || !existingRole.get().getOrgId().equals(orgId)) {
            return Optional.empty();
        }

        RolesEntity role = existingRole.get();
        
        // Only custom roles can be updated
        if (!role.isCustomRole()) {
            throw new BadRequestException("Default roles cannot be updated");
        }

        // Validate permissions exist
        validatePermissions(request.getPermissions());

        // Update fields if provided
        if (request.getName() != null) {
            // Check if new name conflicts with existing roles in the same organisation (excluding current role)
            Optional<RolesEntity> conflictingRole = rolesRepository.findByOrgIdAndName(orgId, request.getName());
            if (conflictingRole.isPresent() && !conflictingRole.get().getId().equals(roleId)) {
                throw new BadRequestException("Role with name '" + request.getName() + "' already exists in this organisation");
            }
            role.setName(request.getName());
        }

        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }

        if (request.getPermissions() != null) {
            role.setPermissions(request.getPermissions());
        }

        // Update audit fields
        role.setUpdatedAt(LocalDateTime.now());
        role.setUpdatedBy(updatedBy);

        RolesEntity updatedRole = rolesRepository.save(role);
        return Optional.of(convertToResponse(updatedRole));
    }

    /**
     * Delete a custom role
     */
    public boolean deleteCustomRole(String orgId, String roleId) {
        Optional<RolesEntity> role = rolesRepository.findById(roleId);
        
        if (role.isEmpty() || !role.get().getOrgId().equals(orgId)) {
            return false;
        }

        // Only custom roles can be deleted
        if (!role.get().isCustomRole()) {
            throw new BadRequestException("Default roles cannot be deleted");
        }

        rolesRepository.deleteById(roleId);
        return true;
    }

    /**
     * Delete all roles for an organisation
     */
    public boolean deleteAllRolesForOrganisation(String orgId) {
        List<RolesEntity> roles = rolesRepository.findByOrgId(orgId);
        if (roles.isEmpty()) {
            return false;
        }

        // Delete all roles for the organisation
        rolesRepository.deleteAll(roles);
        return true;
    }

    /**
     * Validate that all permission names exist in the permissions collection
     */
    private void validatePermissions(Set<String> permissionNames) {
        for (String permissionName : permissionNames) {
            Optional<PermissionsEntity> permission = permissionRepository.findByName(permissionName);
            if (permission.isEmpty()) {
                throw new BadRequestException("Permission '" + permissionName + "' does not exist");
            }
        }
    }

    /**
     * Convert RolesEntity to RoleResponse
     */
    private RoleResponse convertToResponse(RolesEntity role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .isCustomRole(role.isCustomRole())
                .orgId(role.getOrgId())
                .permissions(role.getPermissions())
                .build();
    }

    private PageResponse<RoleResponse> convertToPageResponse(Page<RolesEntity> page, int pageNumber) {
        return PageResponse.<RoleResponse>builder()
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
     * Get roles by IDs (for internal use)
     */
    public List<RolesEntity> getRolesByIds(Set<String> roleIds) {
        return rolesRepository.findAllById(roleIds);
    }
}
