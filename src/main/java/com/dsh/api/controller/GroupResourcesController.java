package com.dsh.api.controller;

import com.dsh.api.dto.BulkAssignResourcesRequest;
import com.dsh.api.dto.BulkUnassignResourcesRequest;
import com.dsh.api.dto.ContentResponse;
import com.dsh.api.dto.GatewayResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateResourcePermissionRequest;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.GroupResourcesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/groups")
@CrossOrigin(origins = "*")
@Tag(name = "Group Resources Management", description = "APIs for managing group resources within organisations")
public class GroupResourcesController {

    private final GroupResourcesService groupResourcesService;

    @Autowired
    public GroupResourcesController(GroupResourcesService groupResourcesService) {
        this.groupResourcesService = groupResourcesService;
    }

    @Operation(
        summary = "Bulk Assign Resources to Custom Group",
        description = "Assigns multiple resources to a custom group. All resources must belong to the organisation. Resources already assigned to the group will be skipped. Only custom groups support resource management."
    )
    @RequirePermission("org.admin")
    @PostMapping("/custom/{groupId}/bulk-assign-resources")
    public ResponseEntity<Void> bulkAssignResources(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @Valid @RequestBody BulkAssignResourcesRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        groupResourcesService.bulkAssignResources(orgId, groupId, request, requestedBy);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Bulk Unassign Resources from Custom Group",
        description = "Removes multiple resources from a custom group. Only resources currently assigned to the group will be removed. Only custom groups support resource management."
    )
    @RequirePermission("org.admin")
    @PostMapping("/custom/{groupId}/bulk-unassign-resources")
    public ResponseEntity<Void> bulkUnassignResources(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @Valid @RequestBody BulkUnassignResourcesRequest request) {
        groupResourcesService.bulkUnassignResources(orgId, groupId, request);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Update Resource Permission Level",
        description = "Updates the permission level for existing resource access without changing the resource selection. Only custom groups support resource management."
    )
    @RequirePermission("org.admin")
    @PutMapping("/custom/{groupId}/update-resource-permission")
    public ResponseEntity<Void> updateResourcePermission(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @Valid @RequestBody UpdateResourcePermissionRequest request) {
        groupResourcesService.updateResourcePermission(orgId, groupId, request);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Get Selected Gateways for Group",
        description = "Retrieves all gateways that are selected/assigned to the specified group with pagination. If the group has access to all gateways, all gateways will be returned."
    )
    @RequirePermission("org.admin")
    @GetMapping("/{groupId}/resources/gateways/selected")
    public ResponseEntity<PageResponse<GatewayResponse>> getSelectedGateways(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GatewayResponse> gateways = groupResourcesService.getSelectedGateways(orgId, groupId, page, size);
        return ResponseEntity.ok(gateways);
    }

    @Operation(
        summary = "Get Non-Selected Gateways for Group",
        description = "Retrieves all gateways in the organisation that are not selected/assigned to the specified group with pagination. If the group has access to all gateways, an empty list will be returned."
    )
    @RequirePermission("org.admin")
    @GetMapping("/{groupId}/resources/gateways/non-selected")
    public ResponseEntity<PageResponse<GatewayResponse>> getNonSelectedGateways(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GatewayResponse> gateways = groupResourcesService.getNonSelectedGateways(orgId, groupId, page, size);
        return ResponseEntity.ok(gateways);
    }

    @Operation(
        summary = "Get Selected Contents for Group",
        description = "Retrieves all contents that are selected/assigned to the specified group with pagination. If the group has access to all contents, all contents will be returned."
    )
    @RequirePermission("org.admin")
    @GetMapping("/{groupId}/resources/contents/selected")
    public ResponseEntity<PageResponse<ContentResponse>> getSelectedContents(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<ContentResponse> contents = groupResourcesService.getSelectedContents(orgId, groupId, page, size);
        return ResponseEntity.ok(contents);
    }

    @Operation(
        summary = "Get Non-Selected Contents for Group",
        description = "Retrieves all contents in the organisation that are not selected/assigned to the specified group with pagination. If the group has access to all contents, an empty list will be returned."
    )
    @RequirePermission("org.admin")
    @GetMapping("/{groupId}/resources/contents/non-selected")
    public ResponseEntity<PageResponse<ContentResponse>> getNonSelectedContents(
            @PathVariable String orgId,
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<ContentResponse> contents = groupResourcesService.getNonSelectedContents(orgId, groupId, page, size);
        return ResponseEntity.ok(contents);
    }
}
