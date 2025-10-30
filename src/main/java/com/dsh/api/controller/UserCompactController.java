package com.dsh.api.controller;

import com.dsh.api.dto.UserCompactResponse;
import com.dsh.api.dto.GatewayResponse;
import com.dsh.api.dto.ContentResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.service.UserCompactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orgs/{orgId}/users/{userId}")
@CrossOrigin(origins = "*")
@Tag(name = "User Compact Information", description = "APIs for retrieving compact user information including permissions and resource access")
public class UserCompactController {
    
    private final UserCompactService userCompactService;
    
    @Autowired
    public UserCompactController(UserCompactService userCompactService) {
        this.userCompactService = userCompactService;
    }
    
    @Operation(
        summary = "Get User Compact Information",
        description = "Retrieves compact user information including permissions and resource access for the specified organisation."
    )
    @GetMapping("/user-compact")
    public ResponseEntity<UserCompactResponse> getUserCompact(
            @PathVariable String orgId,
            @PathVariable String userId) {
        UserCompactResponse response = userCompactService.getUserCompact(orgId, userId);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Get User Groups in Organization",
        description = "Retrieves all groups that the user belongs to within the specified organization."
    )
    @GetMapping("/groups")
    public ResponseEntity<List<Object>> getUserGroups(
            @PathVariable String orgId,
            @PathVariable String userId) {
        List<Object> groups = userCompactService.getUserGroups(orgId, userId);
        return ResponseEntity.ok(groups);
    }
    
    @Operation(
        summary = "Get User Accessible Gateways",
        description = "Retrieves gateways that the user has access to based on their group memberships and permissions. For super admin, returns all gateways in any organization. Supports pagination."
    )
    @GetMapping("/resources/gateways")
    public ResponseEntity<PageResponse<GatewayResponse>> getUserAccessibleGateways(
            @PathVariable String orgId,
            @PathVariable String userId,
            @Parameter(description = "Page number (1-based)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<GatewayResponse> gateways = userCompactService.getUserAccessibleGateways(orgId, userId, page, size);
        return ResponseEntity.ok(gateways);
    }
    
    @Operation(
        summary = "Get User Accessible Contents",
        description = "Retrieves contents that the user has access to based on their group memberships and permissions. For super admin, returns all contents in any organization. Supports pagination."
    )
    @GetMapping("/resources/contents")
    public ResponseEntity<PageResponse<ContentResponse>> getUserAccessibleContents(
            @PathVariable String orgId,
            @PathVariable String userId,
            @Parameter(description = "Page number (1-based)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ContentResponse> contents = userCompactService.getUserAccessibleContents(orgId, userId, page, size);
        return ResponseEntity.ok(contents);
    }
}
