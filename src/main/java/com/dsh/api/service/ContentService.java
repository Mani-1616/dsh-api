package com.dsh.api.service;

import com.dsh.api.dto.ContentResponse;
import com.dsh.api.dto.CreateContentRequest;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateContentRequest;
import com.dsh.api.entity.ContentsEntity;
import com.dsh.api.entity.VisibilityType;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.DigitalContentsEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ContentService {

    private final DigitalContentsEntityRepository contentRepository;
    private final GroupsService groupsService;
    
    @Autowired
    public ContentService(DigitalContentsEntityRepository contentRepository, GroupsService groupsService) {
        this.contentRepository = contentRepository;
        this.groupsService = groupsService;
    }

    /**
     * Create a new content
     */
    public ContentResponse createContent(String orgId, CreateContentRequest request, String createdBy) {
        // Check if content name already exists in the organisation
        if (contentRepository.findByOrgId(orgId).stream()
                .anyMatch(content -> content.getName().equals(request.getName()))) {
            throw new BadRequestException("Content with name '" + request.getName() + "' already exists in this organisation");
        }

        // Set default visibility if not provided
        VisibilityType visibility = request.getVisibility() != null ? request.getVisibility() : VisibilityType.getDefault();

        ContentsEntity content = ContentsEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .orgId(orgId)
                .versions(request.getVersions())
                .contentType(request.getContentType())
                .visibility(visibility)
                .build();

        ContentsEntity savedContent = contentRepository.save(content);
        
        // Add content to appropriate groups based on visibility
        addContentToGroupsByVisibility(orgId, savedContent.getId(), visibility);
        
        return convertToResponse(savedContent);
    }

    /**
     * Get all contents in organisation with pagination
     */
    public PageResponse<ContentResponse> getAllContents(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ContentsEntity> contentPage = contentRepository.findByOrgId(orgId, pageable);

        List<ContentResponse> contents = contentPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return convertToPageResponse(contentPage, page, contents);
    }

    /**
     * Get content by ID
     */
    public Optional<ContentResponse> getContentById(String orgId, String contentId) {
        Optional<ContentsEntity> content = contentRepository.findById(contentId);
        if (content.isPresent() && content.get().getOrgId().equals(orgId)) {
            return Optional.of(convertToResponse(content.get()));
        }
        return Optional.empty();
    }

    /**
     * Update content
     */
    public Optional<ContentResponse> updateContent(String orgId, String contentId, UpdateContentRequest request, String updatedBy) {
        Optional<ContentsEntity> existingContent = contentRepository.findById(contentId);
        
        if (existingContent.isEmpty() || !existingContent.get().getOrgId().equals(orgId)) {
            return Optional.empty();
        }

        ContentsEntity content = existingContent.get();

        // Update fields if provided
        if (request.getName() != null) {
            // Check if new name conflicts with existing contents in the same organisation (excluding current content)
            if (contentRepository.findByOrgId(orgId).stream()
                    .anyMatch(c -> c.getName().equals(request.getName()) && !c.getId().equals(contentId))) {
                throw new BadRequestException("Content with name '" + request.getName() + "' already exists in this organisation");
            }
            content.setName(request.getName());
        }

        if (request.getDescription() != null) {
            content.setDescription(request.getDescription());
        }

        if (request.getContentType() != null) {
            content.setContentType(request.getContentType());
        }

        VisibilityType oldVisibility = content.getVisibility();
        if (request.getVisibility() != null) {
            content.setVisibility(request.getVisibility());
        }

        if (request.getVersions() != null) {
            content.setVersions(request.getVersions());
        }

        ContentsEntity updatedContent = contentRepository.save(content);
        
        // If visibility changed, update group memberships
        if (request.getVisibility() != null && !request.getVisibility().equals(oldVisibility)) {
            updateContentGroupMemberships(orgId, contentId, oldVisibility, request.getVisibility());
        }
        
        return Optional.of(convertToResponse(updatedContent));
    }

    /**
     * Delete content
     */
    public boolean deleteContent(String orgId, String contentId) {
        Optional<ContentsEntity> content = contentRepository.findById(contentId);
        
        if (content.isEmpty() || !content.get().getOrgId().equals(orgId)) {
            return false;
        }

        contentRepository.deleteById(contentId);
        return true;
    }

    /**
     * Delete all contents for an organisation
     */
    public boolean deleteAllContentsForOrganisation(String orgId) {
        List<ContentsEntity> contents = contentRepository.findByOrgId(orgId);
        if (contents.isEmpty()) {
            return false;
        }

        // Delete all contents for the organisation
        contentRepository.deleteAll(contents);
        return true;
    }

    /**
     * Validate that content exists and belongs to the organisation
     */
    public boolean validateContentInOrganisation(String orgId, String contentId) {
        Optional<ContentsEntity> content = contentRepository.findById(contentId);
        return content.isPresent() && content.get().getOrgId().equals(orgId);
    }

    /**
     * Get all contents in organisation (for internal use)
     */
    public List<ContentsEntity> getAllContentsInOrganisation(String orgId) {
        return contentRepository.findByOrgId(orgId);
    }

    /**
     * Get content by ID (for internal use)
     */
    public Optional<ContentsEntity> getContentEntityById(String contentId) {
        return contentRepository.findById(contentId);
    }

    /**
     * Convert ContentsEntity to ContentResponse
     */
    private ContentResponse convertToResponse(ContentsEntity content) {
        return ContentResponse.builder()
                .id(content.getId())
                .name(content.getName())
                .description(content.getDescription())
                .orgId(content.getOrgId())
                .versions(content.getVersions())
                .contentType(content.getContentType())
                .visibility(content.getVisibility())
                .build();
    }

    /**
     * Convert Page to PageResponse
     */
    private PageResponse<ContentResponse> convertToPageResponse(Page<ContentsEntity> page, int pageNumber, List<ContentResponse> content) {
        return PageResponse.<ContentResponse>builder()
                .content(content)
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageNumber(pageNumber)
                .pageSize(page.getSize())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    /**
     * Add content to appropriate groups based on visibility
     */
    private void addContentToGroupsByVisibility(String orgId, String contentId, VisibilityType visibility) {
        switch (visibility) {
            case EXTERNAL:
                // Add to external user group
                groupsService.addContentToExternalUserGroup(orgId, contentId);
                break;
            case PUBLIC:
                // Add to both external and public user groups
                groupsService.addContentToExternalUserGroup(orgId, contentId);
                groupsService.addContentToPublicUserGroup(orgId, contentId);
                break;
            case INTERNAL:
            default:
                // Internal content is accessible to all internal users by default
                // No need to add to specific groups
                break;
        }
    }

    /**
     * Update content group memberships when visibility changes
     */
    private void updateContentGroupMemberships(String orgId, String contentId, VisibilityType oldVisibility, VisibilityType newVisibility) {
        // Remove from old groups first
        removeContentFromGroupsByVisibility(orgId, contentId, oldVisibility);
        
        // Add to new groups
        addContentToGroupsByVisibility(orgId, contentId, newVisibility);
    }

    /**
     * Remove content from groups based on visibility
     */
    private void removeContentFromGroupsByVisibility(String orgId, String contentId, VisibilityType visibility) {
        switch (visibility) {
            case EXTERNAL:
                // Remove from external user group
                groupsService.removeContentFromExternalUserGroup(orgId, contentId);
                break;
            case PUBLIC:
                // Remove from both external and public user groups
                groupsService.removeContentFromExternalUserGroup(orgId, contentId);
                groupsService.removeContentFromPublicUserGroup(orgId, contentId);
                break;
            case INTERNAL:
            default:
                // Internal content doesn't need to be removed from specific groups
                break;
        }
    }
}
