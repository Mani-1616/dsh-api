package com.dsh.api.controller;

import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UserResponse;
import com.dsh.api.entity.PermissionsEntity;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.PermissionService;
import com.dsh.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/portal")
@CrossOrigin(origins = "*")
@Tag(name = "Portal Management", description = "APIs for portal-level operations")
public class PortalController {

    private final PermissionService permissionService;
    private final UserService userService;

    @Autowired
    public PortalController(PermissionService permissionService, UserService userService) {
        this.permissionService = permissionService;
        this.userService = userService;
    }

    @Operation(
        summary = "Get All Permissions",
        description = "Retrieves all available permissions in the system with pagination."
    )
    @GetMapping("/permissions")
    public ResponseEntity<PageResponse<PermissionsEntity>> getAllPermissions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<PermissionsEntity> permissions = permissionService.getAllPermissions(page, size);
        return ResponseEntity.ok(permissions);
    }

    @Operation(
        summary = "Get All Users",
        description = "Retrieves all users across all organizations with pagination. For POC purposes."
    )
    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size) {
        PageResponse<UserResponse> users = userService.getAllUsers(page, size);
        return ResponseEntity.ok(users);
    }

    @Operation(
        summary = "Grant Super Admin Access",
        description = "Grants super admin privileges to a user. Only existing super admins can perform this action."
    )
    @RequirePermission
    @PutMapping("/users/{userId}/super-admin/grant")
    public ResponseEntity<UserResponse> grantSuperAdminAccess(
            @PathVariable String userId,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        
        Optional<UserResponse> updatedUser = userService.grantSuperAdminAccess(userId, requestedBy);
        return updatedUser.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Revoke Super Admin Access",
        description = "Revokes super admin privileges from a user. Only existing super admins can perform this action."
    )
    @RequirePermission
    @PutMapping("/users/{userId}/super-admin/revoke")
    public ResponseEntity<UserResponse> revokeSuperAdminAccess(
            @PathVariable String userId,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        
        Optional<UserResponse> updatedUser = userService.revokeSuperAdminAccess(userId, requestedBy);
        return updatedUser.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
