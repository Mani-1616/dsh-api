package com.dsh.api.service;

import com.dsh.api.config.TrialOrgConfig;
import com.dsh.api.dto.CreateOrganisationRequest;
import com.dsh.api.dto.OrganisationResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateOrganisationRequest;
import com.dsh.api.entity.OrganisationEntity;
import com.dsh.api.entity.OrgUserEntity;
import com.dsh.api.entity.UserEntity;
import com.dsh.api.exception.OrganisationException;
import com.dsh.api.repository.OrganisationEntityRepository;
import com.dsh.api.repository.OrgUserEntityRepository;
import com.dsh.api.repository.UserEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrganisationService {
    
    private final OrganisationEntityRepository organisationRepository;
    private final OrgUserEntityRepository orgUserRepository;
    private final UserEntityRepository userRepository;
    private final GroupsService groupsService;
    private final ContentService contentService;
    private final GatewayService gatewayService;
    private final RolesService rolesService;
    private final TrialOrgConfig trialOrgConfig;
    
    @Autowired
    public OrganisationService(OrganisationEntityRepository organisationRepository,
                             OrgUserEntityRepository orgUserRepository,
                             UserEntityRepository userRepository,
                             GroupsService groupsService,
                             ContentService contentService,
                             GatewayService gatewayService,
                             RolesService rolesService, TrialOrgConfig trialOrgConfig) {
        this.organisationRepository = organisationRepository;
        this.orgUserRepository = orgUserRepository;
        this.userRepository = userRepository;
        this.groupsService = groupsService;
        this.contentService = contentService;
        this.gatewayService = gatewayService;
        this.rolesService = rolesService;
        this.trialOrgConfig = trialOrgConfig;
    }

    public PageResponse<OrganisationResponse> getAllOrganisationsForUser(String userId, int page, int size) {
        // Check if user is portal super admin
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new OrganisationException("User not found");
        }
        
        UserEntity user = userOpt.get();
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        
        Page<OrganisationEntity> organisationPage;
        
        // If user is portal super admin, return all organisations
        if (user.isSuperAdmin()) {
            organisationPage = organisationRepository.findAll(pageable);
        } else {
            // Otherwise, return only organisations where user is a member
            List<OrgUserEntity> orgUsers = orgUserRepository.findByUserId(userId);
            List<String> orgIds = orgUsers.stream()
                    .map(OrgUserEntity::getOrgId)
                    .collect(Collectors.toList());
            
            // For non-super admins, we need to get all organisations first and then paginate
            // This is not ideal for performance but maintains the existing logic
            List<OrganisationEntity> allUserOrgs = organisationRepository.findAllById(orgIds);
            int start = (page - 1) * size;
            int end = Math.min(start + size, allUserOrgs.size());
            
            List<OrganisationEntity> pageContent = allUserOrgs.subList(start, end);
            
            // Create a custom page response
            return PageResponse.<OrganisationResponse>builder()
                    .content(pageContent.stream().map(this::mapToResponse).collect(Collectors.toList()))
                    .totalPages((int) Math.ceil((double) allUserOrgs.size() / size))
                    .totalElements(allUserOrgs.size())
                    .pageNumber(page)
                    .pageSize(size)
                    .first(page == 1)
                    .last(page >= (int) Math.ceil((double) allUserOrgs.size() / size))
                    .hasNext(page < (int) Math.ceil((double) allUserOrgs.size() / size))
                    .hasPrevious(page > 1)
                    .build();
        }
        
        return convertToPageResponse(organisationPage, page);
    }
    
    public Optional<OrganisationResponse> getOrganisationById(String orgId) {
        return organisationRepository.findById(orgId)
                .map(this::mapToResponse);
    }
    
    public OrganisationResponse createOrganisation(CreateOrganisationRequest request, String userId) {
        // Check if organisation with same name already exists (case-insensitive)
        boolean nameExists = organisationRepository.findAll().stream()
                .anyMatch(org -> org.getName().equalsIgnoreCase(request.getName()));
        if (nameExists) {
            throw new OrganisationException("Organisation with name '" + request.getName() + "' already exists");
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime validTill = null;
        
        // If it's a trial org, set the validity period
        if (request.isTrialOrg()) {
            validTill = now.plusDays(trialOrgConfig.getTtlDays());
        }
        
        OrganisationEntity organisation = OrganisationEntity.builder()
                .name(request.getName())
                .displayName(request.getDisplayName())
                .isTrialOrg(request.isTrialOrg())
                .validTill(validTill)
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .createdBy(userId)
                .updatedBy(userId)
                .build();
        
        OrganisationEntity savedOrganisation = organisationRepository.save(organisation);
        
        // Create default groups for the new organization
        // Note: Resource sets are now handled directly in group resource access
        groupsService.createDefaultGroupsForOrganization(savedOrganisation.getId(), userId);
        
        return mapToResponse(savedOrganisation);
    }
    
    public Optional<OrganisationResponse> updateOrganisation(String orgId, UpdateOrganisationRequest request, String userId) {
        Optional<OrganisationEntity> orgOpt = organisationRepository.findById(orgId);
        if (orgOpt.isEmpty()) {
            return Optional.empty();
        }
        
        OrganisationEntity organisation = orgOpt.get();
        
        // Update fields if provided
        if (request.getName() != null) {
            // Check if new name conflicts with existing organisation (case-insensitive)
            if (!request.getName().equalsIgnoreCase(organisation.getName())) {
                boolean nameExists = organisationRepository.findAll().stream()
                        .anyMatch(org -> org.getName().equalsIgnoreCase(request.getName()));
                if (nameExists) {
                    throw new OrganisationException("Organisation with name '" + request.getName() + "' already exists");
                }
            }
            organisation.setName(request.getName());
        }
        
        if (request.getDisplayName() != null) {
            organisation.setDisplayName(request.getDisplayName());
        }
        
        organisation.setTrialOrg(request.isTrialOrg());
        
        // Set updated timestamp and user
        organisation.setUpdatedAt(LocalDateTime.now());
        organisation.setUpdatedBy(userId);
        
        OrganisationEntity updatedOrganisation = organisationRepository.save(organisation);
        return Optional.of(mapToResponse(updatedOrganisation));
    }
    
    public boolean deleteOrganisation(String orgId) {
        if (!organisationRepository.existsById(orgId)) {
            return false;
        }
        
        try {

            // 2. Delete all groups (this will also clean up resource access)
            groupsService.deleteAllGroupsForOrganisation(orgId);
            
            // 3. Delete all roles
            rolesService.deleteAllRolesForOrganisation(orgId);
            
            // 4. Delete all contents
            contentService.deleteAllContentsForOrganisation(orgId);
            
            // 5. Delete all gateways
            gatewayService.deleteAllGatewaysForOrganisation(orgId);
            
            // 6. Delete all org-user mappings
            List<OrgUserEntity> orgUsers = orgUserRepository.findByOrgId(orgId);
            orgUserRepository.deleteAll(orgUsers);
            
            // 7. Finally, delete the organisation itself
            organisationRepository.deleteById(orgId);
            
            return true;
        } catch (Exception e) {
            // Log the error and rethrow or handle appropriately
            throw new OrganisationException("Failed to delete organisation: " + e.getMessage(), e);
        }
    }
    
    private OrganisationResponse mapToResponse(OrganisationEntity entity) {
        return new OrganisationResponse(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.isTrialOrg(),
                entity.getValidTill(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedBy()
        );
    }

    private PageResponse<OrganisationResponse> convertToPageResponse(Page<OrganisationEntity> page, int pageNumber) {
        return PageResponse.<OrganisationResponse>builder()
                .content(page.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()))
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
    
    public boolean extendTrialOrgValidity(String orgId, String userId) {
        Optional<OrganisationEntity> orgOpt = organisationRepository.findById(orgId);
        if (orgOpt.isEmpty() || !orgOpt.get().isTrialOrg()) {
            return false;
        }
        
        OrganisationEntity organisation = orgOpt.get();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentValidTill = organisation.getValidTill();
        
        // Extend validity: if current validity is in the future, extend from there; otherwise extend from now
        LocalDateTime newValidTill = (currentValidTill != null && currentValidTill.isAfter(now)) 
            ? currentValidTill.plusDays(trialOrgConfig.getTtlDays())
            : now.plusDays(trialOrgConfig.getTtlDays());
        
        organisation.setValidTill(newValidTill);
        organisation.setActive(true);
        organisation.setUpdatedAt(now);
        organisation.setUpdatedBy(userId);
        
        organisationRepository.save(organisation);
        return true;
    }
    
    public boolean endTrialOrgValidity(String orgId, String userId) {
        Optional<OrganisationEntity> orgOpt = organisationRepository.findById(orgId);
        if (orgOpt.isEmpty() || !orgOpt.get().isTrialOrg()) {
            return false;
        }
        
        OrganisationEntity organisation = orgOpt.get();
        LocalDateTime now = LocalDateTime.now();
        
        // End the trial by setting it as inactive
        organisation.setActive(false);
        organisation.setValidTill(LocalDateTime.now().minusDays(1));
        organisation.setUpdatedAt(now);
        organisation.setUpdatedBy(userId);
        
        organisationRepository.save(organisation);
        return true;
    }
    
    public boolean isTrialOrgActive(String orgId) {
        Optional<OrganisationEntity> orgOpt = organisationRepository.findById(orgId);
        if (orgOpt.isEmpty()) {
            return false; // Org doesn't exist
        }
        
        OrganisationEntity organisation = orgOpt.get();
        
        // Non-trial orgs are always active if not explicitly deactivated
        if (!organisation.isTrialOrg()) {
            return organisation.isActive();
        }
        
        // Trial orgs are active only if they are marked as active AND not expired
        if (!organisation.isActive()) {
            return false;
        }
        
        // Check if trial period has expired
        if (organisation.getValidTill() != null && organisation.getValidTill().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        return true;
    }
}
