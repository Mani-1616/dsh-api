package com.dsh.api.controller;

import com.dsh.api.dto.CreateGatewayRequest;
import com.dsh.api.dto.GatewayResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateGatewayRequest;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.GatewayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/resources/gateways")
@CrossOrigin(origins = "*")
@Tag(name = "Gateway Management", description = "APIs for managing gateways within organisations")
public class GatewayController {

    private final GatewayService gatewayService;

    @Autowired
    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @Operation(
        summary = "Get All Gateways",
        description = "Retrieves all gateways within the specified organisation with pagination."
    )
    @GetMapping
    @RequirePermission("gateways.admin")
    public ResponseEntity<PageResponse<GatewayResponse>> getAllGateways(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<GatewayResponse> gateways = gatewayService.getAllGateways(orgId, page, size);
        return ResponseEntity.ok(gateways);
    }

    @Operation(
        summary = "Get Gateway by ID",
        description = "Retrieves a specific gateway by its unique identifier within the organisation."
    )
    @GetMapping("/{gatewayId}")
    @RequirePermission("gateways.read")
    public ResponseEntity<GatewayResponse> getGatewayById(
            @PathVariable String orgId,
            @PathVariable String gatewayId) {
        return gatewayService.getGatewayById(orgId, gatewayId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Create Gateway",
        description = "Creates a new gateway within the organisation. Gateway names must be unique within the organisation."
    )
    @PostMapping
    @RequirePermission("gateways.admin")
    public ResponseEntity<GatewayResponse> createGateway(
            @PathVariable String orgId,
            @Valid @RequestBody CreateGatewayRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        GatewayResponse createdGateway = gatewayService.createGateway(orgId, request, requestedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGateway);
    }

    @Operation(
        summary = "Update Gateway",
        description = "Updates an existing gateway with new details. Only provided fields will be updated."
    )
    @PutMapping("/{gatewayId}")
    @RequirePermission("gateways.write")
    public ResponseEntity<GatewayResponse> updateGateway(
            @PathVariable String orgId,
            @PathVariable String gatewayId,
            @Valid @RequestBody UpdateGatewayRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        return gatewayService.updateGateway(orgId, gatewayId, request, requestedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Delete Gateway",
        description = "Deletes a gateway. This action cannot be undone."
    )
    @DeleteMapping("/{gatewayId}")
    @RequirePermission("gateways.delete")
    public ResponseEntity<Void> deleteGateway(
            @PathVariable String orgId,
            @PathVariable String gatewayId) {
        boolean deleted = gatewayService.deleteGateway(orgId, gatewayId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
