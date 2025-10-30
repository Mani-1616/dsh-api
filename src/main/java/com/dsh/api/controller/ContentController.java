package com.dsh.api.controller;

import com.dsh.api.dto.ContentResponse;
import com.dsh.api.dto.CreateContentRequest;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateContentRequest;
import com.dsh.api.security.RequirePermission;
import com.dsh.api.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orgs/{orgId}/resources/contents")
@CrossOrigin(origins = "*")
@Tag(name = "Content Management", description = "APIs for managing digital contents within organisations")
public class ContentController {

    private final ContentService contentService;

    @Autowired
    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @Operation(
        summary = "Get All Contents",
        description = "Retrieves all digital contents within the specified organisation with pagination."
    )
    @GetMapping
    @RequirePermission("contents.admin")
    public ResponseEntity<PageResponse<ContentResponse>> getAllContents(
            @PathVariable String orgId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<ContentResponse> contents = contentService.getAllContents(orgId, page, size);
        return ResponseEntity.ok(contents);
    }

    @Operation(
        summary = "Get Content by ID",
        description = "Retrieves a specific digital content by its unique identifier within the organisation."
    )
    @GetMapping("/{contentId}")
    @RequirePermission("contents.read")
    public ResponseEntity<ContentResponse> getContentById(
            @PathVariable String orgId,
            @PathVariable String contentId) {
        return contentService.getContentById(orgId, contentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Create Content",
        description = "Creates a new digital content within the organisation. Content names must be unique within the organisation."
    )
    @PostMapping
    @RequirePermission("contents.admin")
    public ResponseEntity<ContentResponse> createContent(
            @PathVariable String orgId,
            @Valid @RequestBody CreateContentRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        ContentResponse createdContent = contentService.createContent(orgId, request, requestedBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdContent);
    }

    @Operation(
        summary = "Update Content",
        description = "Updates an existing digital content with new details. Only provided fields will be updated."
    )
    @PutMapping("/{contentId}")
    @RequirePermission("contents.write")
    public ResponseEntity<ContentResponse> updateContent(
            @PathVariable String orgId,
            @PathVariable String contentId,
            @Valid @RequestBody UpdateContentRequest request,
            @RequestAttribute(name = "userId", required = true) String requestedBy) {
        return contentService.updateContent(orgId, contentId, request, requestedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Delete Content",
        description = "Deletes a digital content. This action cannot be undone."
    )
    @DeleteMapping("/{contentId}")
    @RequirePermission("contents.delete")
    public ResponseEntity<Void> deleteContent(
            @PathVariable String orgId,
            @PathVariable String contentId) {
        boolean deleted = contentService.deleteContent(orgId, contentId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
