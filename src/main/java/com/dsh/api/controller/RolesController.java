package com.dsh.api.controller;

import com.dsh.api.dto.CreateRoleRequest;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.RoleResponse;
import com.dsh.api.dto.UpdateRoleRequest;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.RolesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/roles")
@CrossOrigin(origins = "*")
@Tag(name = "Roles Management", description = "APIs for managing roles within organisations")
public class RolesController {

    private final RolesService rolesService;

    @Autowired
    public RolesController(RolesService rolesService) {
        this.rolesService = rolesService;
    }

    @Operation(
        summary = "Get All Roles in Organisation",
        description = "Retrieves all roles (both default and custom) within the specified organisation with pagination."
    )
    @GetMapping
    @RequirePermission("roles.read")
    public ResponseEntity<PageResponse<RoleResponse>> getAllRolesInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<RoleResponse> roles = rolesService.getAllRolesInOrganisation(orgId, page, size);
        return ResponseEntity.ok(roles);
    }

    @Operation(
        summary = "Get Default Roles in Organisation",
        description = "Retrieves all default (system-defined) roles within the specified organisation with pagination."
    )
    @GetMapping("/default")
    @RequirePermission("roles.read")
    public ResponseEntity<PageResponse<RoleResponse>> getDefaultRolesInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<RoleResponse> roles = rolesService.getDefaultRolesInOrganisation(orgId, page, size);
        return ResponseEntity.ok(roles);
    }

    @Operation(
        summary = "Get Custom Roles in Organisation",
        description = "Retrieves all custom (user-defined) roles within the specified organisation with pagination."
    )
    @GetMapping("/custom")
    @RequirePermission("roles.read")
    public ResponseEntity<PageResponse<RoleResponse>> getCustomRolesInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<RoleResponse> roles = rolesService.getCustomRolesInOrganisation(orgId, page, size);
        return ResponseEntity.ok(roles);
    }

    @Operation(
        summary = "Get Role by ID",
        description = "Retrieves a specific role by its unique identifier within the organisation."
    )
    @GetMapping("/{roleId}")
    @RequirePermission("roles.read")
    public ResponseEntity<RoleResponse> getRoleById(
            @PathVariable String orgId,
            @PathVariable String roleId) {
        return rolesService.getRoleById(orgId, roleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Create Custom Role",
        description = "Creates a new custom role with the specified permissions. Role names must be unique within the organisation."
    )
    @PostMapping("/custom")
    @RequirePermission("roles.admin")
    public ResponseEntity<RoleResponse> createCustomRole(
            @PathVariable String orgId,
            @Valid @RequestBody CreateRoleRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        RoleResponse createdRole = rolesService.createCustomRole(orgId, request, requestedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRole);
    }

    @Operation(
        summary = "Update Custom Role",
        description = "Updates an existing custom role with new details. Only custom roles can be updated. Only provided fields will be updated."
    )
    @PutMapping("/custom/{roleId}")
    @RequirePermission("roles.write")
    public ResponseEntity<RoleResponse> updateCustomRole(
            @PathVariable String orgId,
            @PathVariable String roleId,
            @Valid @RequestBody UpdateRoleRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        return rolesService.updateCustomRole(orgId, roleId, request, requestedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Delete Custom Role",
        description = "Deletes a custom role. Only custom roles can be deleted. This action cannot be undone."
    )
    @DeleteMapping("/custom/{roleId}")
    @RequirePermission("roles.delete")
    public ResponseEntity<Void> deleteCustomRole(
            @PathVariable String orgId,
            @PathVariable String roleId) {
        boolean deleted = rolesService.deleteCustomRole(orgId, roleId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
