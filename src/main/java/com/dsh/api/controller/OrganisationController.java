package com.dsh.api.controller;

import com.dsh.api.dto.CreateOrganisationRequest;
import com.dsh.api.dto.OrganisationResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateOrganisationRequest;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.OrganisationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/orgs")
@CrossOrigin(origins = "*")
@Tag(name = "Organisation Management", description = "APIs for managing organisations")
public class OrganisationController {
    
    private final OrganisationService organisationService;
    
    @Autowired
    public OrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }
    
    @Operation(
        summary = "Get All Organisations",
        description = "Retrieves all organisations where the user is a member with pagination. Portal super admins can access all organisations."
    )
    @GetMapping
    public ResponseEntity<PageResponse<OrganisationResponse>> getAllOrganisations(
            @RequestAttribute(name = "userId", required = true) String requestedBy,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<OrganisationResponse> organisations = organisationService.getAllOrganisationsForUser(requestedBy, page, size);
        return ResponseEntity.ok(organisations);
    }
    
    @Operation(
        summary = "Get Organisation by ID",
        description = "Retrieves a specific organisation by its unique identifier."
    )
    @GetMapping("/{orgId}")
    public ResponseEntity<OrganisationResponse> getOrganisationById(@PathVariable String orgId) {
        return organisationService.getOrganisationById(orgId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Create New Organisation",
        description = "Creates a new organisation with the specified details. Organisation names must be unique."
    )
    @PostMapping
    @RequirePermission
    public ResponseEntity<OrganisationResponse> createOrganisation(
            @Valid @RequestBody CreateOrganisationRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        OrganisationResponse createdOrganisation = organisationService.createOrganisation(request, requestedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrganisation);
    }
    
    @Operation(
        summary = "Update Organisation",
        description = "Updates an existing organisation with new details. Only provided fields will be updated."
    )
    @RequirePermission
    @PutMapping("/{orgId}")
    public ResponseEntity<OrganisationResponse> updateOrganisation(
            @PathVariable String orgId,
            @Valid @RequestBody UpdateOrganisationRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        return organisationService.updateOrganisation(orgId, request, requestedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Delete Organisation",
        description = "Deletes an organisation and all associated user mappings. This action cannot be undone."
    )
    @DeleteMapping("/{orgId}")
    @RequirePermission
    public ResponseEntity<Void> deleteOrganisation(@PathVariable String orgId) {
        boolean deleted = organisationService.deleteOrganisation(orgId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @Operation(
        summary = "Extend Trial Organisation Validity",
        description = "Extends the validity period for a trial organisation by the configured TTL period. " +
                     "If the organisation is not a trial org or doesn't exist, returns 404."
    )
    @RequirePermission
    @PutMapping("/{orgId}/extend-trial")
    public ResponseEntity<OrganisationResponse> extendTrialOrgValidity(
            @PathVariable String orgId,
            @RequestAttribute(name = "userId", required = true) String userId) {
        
        boolean extended = organisationService.extendTrialOrgValidity(orgId, userId);
        if (extended) {
            Optional<OrganisationResponse> orgResponse = organisationService.getOrganisationById(orgId);
            return orgResponse.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @Operation(
        summary = "End Trial Organisation Validity",
        description = "Ends the validity of a trial organisation by marking it as inactive. " +
                     "If the organisation is not a trial org or doesn't exist, returns 404."
    )
    @RequirePermission
    @PutMapping("/{orgId}/end-trial")
    public ResponseEntity<OrganisationResponse> endTrialOrgValidity(
            @PathVariable String orgId,
            @RequestAttribute(name = "userId", required = true) String userId) {
        
        boolean ended = organisationService.endTrialOrgValidity(orgId, userId);
        if (ended) {
            Optional<OrganisationResponse> orgResponse = organisationService.getOrganisationById(orgId);
            return orgResponse.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
