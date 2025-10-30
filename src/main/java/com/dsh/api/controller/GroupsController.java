package com.dsh.api.controller;

import com.dsh.api.dto.CreateGroupRequest;
import com.dsh.api.dto.GroupResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateGroupRequest;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.GroupsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/groups")
@CrossOrigin(origins = "*")
@Tag(name = "Groups Management", description = "APIs for managing groups within organisations")
public class GroupsController {

    private final GroupsService groupsService;

    @Autowired
    public GroupsController(GroupsService groupsService) {
        this.groupsService = groupsService;
    }

    @Operation(
        summary = "Get All Groups in Organisation",
        description = "Retrieves all groups (both default and custom) within the specified organisation with pagination."
    )
    @RequirePermission("org.admin")
    @GetMapping
    public ResponseEntity<PageResponse<GroupResponse>> getAllGroupsInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GroupResponse> groups = groupsService.getAllGroupsInOrganisation(orgId, page, size);
        return ResponseEntity.ok(groups);
    }

    @Operation(
        summary = "Get Default Groups in Organisation",
        description = "Retrieves all default (system-defined) groups within the specified organisation with pagination."
    )
    @RequirePermission("org.admin")
    @GetMapping("/default")
    public ResponseEntity<PageResponse<GroupResponse>> getDefaultGroupsInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GroupResponse> groups = groupsService.getDefaultGroupsInOrganisation(orgId, page, size);
        return ResponseEntity.ok(groups);
    }

    @Operation(
        summary = "Get Custom Groups in Organisation",
        description = "Retrieves all custom (user-defined) groups within the specified organisation with pagination."
    )
    @RequirePermission("org.admin")
    @GetMapping("/custom")
    public ResponseEntity<PageResponse<GroupResponse>> getCustomGroupsInOrganisation(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GroupResponse> groups = groupsService.getCustomGroupsInOrganisation(orgId, page, size);
        return ResponseEntity.ok(groups);
    }

    @Operation(
        summary = "Get Group by ID",
        description = "Retrieves a specific group by its unique identifier within the organisation."
    )
    @RequirePermission("org.admin")
    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponse> getGroupById(
            @PathVariable String orgId,
            @PathVariable String groupId) {
        return groupsService.getGroupById(orgId, groupId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Create Custom Group",
        description = "Creates a new custom group with the specified roles. Group names must be unique within the organisation."
    )
    @RequirePermission("org.admin")
    @PostMapping("/custom")
    public ResponseEntity<GroupResponse> createCustomGroup(
            @PathVariable String orgId,
            @Valid @RequestBody CreateGroupRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        GroupResponse createdGroup = groupsService.createCustomGroup(orgId, request, requestedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGroup);
    }

    @Operation(
        summary = "Update Custom Group",
        description = "Updates an existing custom group with new details. Only custom groups can be updated. Only provided fields will be updated."
    )
    @RequirePermission("org.admin")
    @PutMapping("/custom/{groupId}")
    public ResponseEntity<GroupResponse> updateCustomGroup(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @Valid @RequestBody UpdateGroupRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        return groupsService.updateCustomGroup(orgId, groupId, request, requestedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Delete Custom Group",
        description = "Deletes a custom group. Only custom groups can be deleted. This action cannot be undone."
    )
    @RequirePermission("org.admin")
    @DeleteMapping("/custom/{groupId}")
    public ResponseEntity<Void> deleteCustomGroup(
            @PathVariable String orgId,
            @PathVariable String groupId) {
        boolean deleted = groupsService.deleteCustomGroup(orgId, groupId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
