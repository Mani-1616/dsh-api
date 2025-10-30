package com.dsh.api.service;

import com.dsh.api.dto.PageResponse;
import com.dsh.api.entity.PermissionsEntity;
import com.dsh.api.repository.PermissionEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    @Autowired
    private PermissionEntityRepository permissionRepository;

    /**
     * Create a new permission
     */
    public PermissionsEntity createPermission(PermissionsEntity permission) {
        return permissionRepository.save(permission);
    }

    /**
     * Get all permissions
     */
    public List<PermissionsEntity> getAllPermissions() {
        return permissionRepository.findAll();
    }

    /**
     * Get all permissions with pagination
     */
    public PageResponse<PermissionsEntity> getAllPermissions(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        Page<PermissionsEntity> permissionPage = permissionRepository.findAll(pageable);
        return convertToPageResponse(permissionPage, page);
    }


    /**
     * Create permission if it doesn't exist
     */
    public PermissionsEntity createPermissionIfNotExists(String name, String description) {
        Optional<PermissionsEntity> existingPermission = permissionRepository.findByName(name);
        if (existingPermission.isPresent()) {
            return existingPermission.get();
        }

        PermissionsEntity newPermission = PermissionsEntity.builder()
                .name(name)
                .description(description)
                .build();

        return createPermission(newPermission);
    }

    /**
     * Get all permission names as a list of strings
     */
    public List<String> getAllPermissionNames() {
        return getAllPermissions().stream()
                .map(PermissionsEntity::getName)
                .collect(Collectors.toList());
    }

    private PageResponse<PermissionsEntity> convertToPageResponse(Page<PermissionsEntity> page, int pageNumber) {
        return PageResponse.<PermissionsEntity>builder()
                .content(page.getContent())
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
}
