package com.dsh.api.controller;

import com.dsh.api.dto.BulkAssignMembersRequest;
import com.dsh.api.dto.BulkUnassignMembersRequest;
import com.dsh.api.dto.GroupMemberResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.GroupMembersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/groups/{groupId}")
@CrossOrigin(origins = "*")
@Tag(name = "Group Members Management", description = "APIs for managing group members within organisations")
public class GroupMembersController {

    private final GroupMembersService groupMembersService;

    @Autowired
    public GroupMembersController(GroupMembersService groupMembersService) {
        this.groupMembersService = groupMembersService;
    }

    @Operation(
        summary = "Bulk Assign Members to Group",
        description = "Assigns multiple users to a group. All users must be members of the organisation. Users already assigned to the group will be skipped."
    )
    @PostMapping("/bulk-assign-members")
    @RequirePermission("org.admin")
    public ResponseEntity<Void> bulkAssignMembers(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @Valid @RequestBody BulkAssignMembersRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        groupMembersService.bulkAssignMembers(orgId, groupId, request, requestedBy);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Bulk Unassign Members from Group",
        description = "Removes multiple users from a group. Only users currently assigned to the group will be removed."
    )
    @PostMapping("/bulk-unassign-members")
    @RequirePermission("org.admin")
    public ResponseEntity<Void> bulkUnassignMembers(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @Valid @RequestBody BulkUnassignMembersRequest request) {
        groupMembersService.bulkUnassignMembers(orgId, groupId, request);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Get Group Members",
        description = "Retrieves all users who are members of the specified group with pagination."
    )
    @GetMapping("/members")
    @RequirePermission("org.admin")
    public ResponseEntity<PageResponse<GroupMemberResponse>> getGroupMembers(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GroupMemberResponse> members = groupMembersService.getGroupMembers(orgId, groupId, page, size);
        return ResponseEntity.ok(members);
    }

    @Operation(
        summary = "Get Non-Members",
        description = "Retrieves all users in the organisation who are not members of the specified group with pagination."
    )
    @GetMapping("/non-members")
    @RequirePermission("org.admin")
    public ResponseEntity<PageResponse<GroupMemberResponse>> getNonMembers(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GroupMemberResponse> nonMembers = groupMembersService.getNonMembers(orgId, groupId, page, size);
        return ResponseEntity.ok(nonMembers);
    }
}
