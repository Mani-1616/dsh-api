package com.dsh.api.controller;

import com.dsh.api.dto.CreateUserRequest;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateUserRequest;
import com.dsh.api.dto.UserResponse;
import com.dsh.api.dto.UserMembershipResponse;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/users")
@CrossOrigin(origins = "*")
@Tag(name = "User Management", description = "APIs for managing users within organisations")
public class UserController {
    
    private final UserService userService;
    
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @Operation(
        summary = "Get All Users in Organisation",
        description = "Retrieves all users who are members of the specified organisation with pagination."
    )
    @GetMapping
    @RequirePermission("users.read")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsersInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<UserResponse> users = userService.getAllUsersInOrganisation(orgId, page, size);
        return ResponseEntity.ok(users);
    }
    
    @Operation(
        summary = "Add User to Organisation",
        description = "Adds a user to the organisation. If the user already exists (by email), they are added to the org. Otherwise, a new user is created and added. Requires org.admin permission."
    )
    @PostMapping
    @RequirePermission("org.admin")
    public ResponseEntity<UserResponse> addUserToOrganisation(
            @PathVariable String orgId,
            @Valid @RequestBody CreateUserRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        UserResponse user = userService.addUserToOrganisation(orgId, request, requestedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
    
    @Operation(
        summary = "Remove User from Organisation",
        description = "Removes a user from the specified organisation. The user entity itself is not deleted."
    )
    @RequirePermission("org.admin")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeUserFromOrganisation(
            @PathVariable String orgId,
            @PathVariable String userId,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        boolean removed = userService.removeUserFromOrganisation(orgId, userId);
        if (removed) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @Operation(
        summary = "Update User in Organisation",
        description = "Updates user details within the organisation. Only provided fields will be updated."
    )
    @RequirePermission("org.admin")
    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String orgId,
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        return userService.updateUser(orgId, userId, request, requestedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Get User Membership",
        description = "Retrieves the membership information of a specific user within the organisation."
    )
    @GetMapping("/{userId}/membership")
    public ResponseEntity<UserMembershipResponse> getUserMembership(
            @PathVariable String orgId,
            @PathVariable String userId) {
        return userService.getUserMembership(orgId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
}
