package com.dsh.api.service;

import com.dsh.api.dto.CreateUserRequest;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateUserRequest;
import com.dsh.api.dto.SuperAdminRequest;
import com.dsh.api.dto.UserResponse;
import com.dsh.api.dto.UserMembershipResponse;
import com.dsh.api.entity.UserEntity;
import com.dsh.api.entity.OrgUserEntity;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.UserEntityRepository;
import com.dsh.api.repository.OrgUserEntityRepository;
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
public class UserService {
    
    private final UserEntityRepository userRepository;
    private final OrgUserEntityRepository orgUserRepository;
    
    @Autowired
    public UserService(UserEntityRepository userRepository, OrgUserEntityRepository orgUserRepository) {
        this.userRepository = userRepository;
        this.orgUserRepository = orgUserRepository;
    }
    
    public List<UserResponse> getAllUsersInOrganisation(String orgId) {
        List<OrgUserEntity> orgUsers = orgUserRepository.findByOrgId(orgId);
        
        return orgUsers.stream()
                .map(orgUser -> userRepository.findById(orgUser.getUserId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        Page<UserEntity> userPage = userRepository.findAll(pageable);
        
        List<UserResponse> users = userPage.getContent().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
        
        return PageResponse.<UserResponse>builder()
                .content(users)
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .pageNumber(page)
                .pageSize(size)
                .first(userPage.isFirst())
                .last(userPage.isLast())
                .hasNext(userPage.hasNext())
                .hasPrevious(userPage.hasPrevious())
                .build();
    }

    public PageResponse<UserResponse> getAllUsersInOrganisation(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Convert to 0-based indexing
        Page<OrgUserEntity> orgUserPage = orgUserRepository.findByOrgId(orgId, pageable);
        
        List<UserResponse> userResponses = orgUserPage.getContent().stream()
                .map(orgUser -> userRepository.findById(orgUser.getUserId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
        
        return PageResponse.<UserResponse>builder()
                .content(userResponses)
                .totalPages(orgUserPage.getTotalPages())
                .totalElements(orgUserPage.getTotalElements())
                .pageNumber(page)
                .pageSize(size)
                .first(orgUserPage.isFirst())
                .last(orgUserPage.isLast())
                .hasNext(orgUserPage.hasNext())
                .hasPrevious(orgUserPage.hasPrevious())
                .build();
    }
    
    public UserResponse addUserToOrganisation(String orgId, CreateUserRequest request, String createdBy) {
        // Check if user already exists by email
        Optional<UserEntity> existingUser = userRepository.findByEmailIgnoreCase(request.getEmail());
        
        UserEntity user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
        } else {
            // Create new user
            user = createNewUser(request, createdBy);
        }
        
        // Check if user is already in the organisation
        boolean alreadyInOrg = orgUserRepository.findByOrgIdAndUserId(orgId, user.getId()).isPresent();
        if (alreadyInOrg) {
            throw new BadRequestException("User is already a member of this organisation");
        }
        
        // Add user to organisation
        OrgUserEntity orgUser = OrgUserEntity.builder()
                .userId(user.getId())
                .orgId(orgId)
                .joinedAt(LocalDateTime.now())
                .invitedBy(createdBy)
                .build();
        
        orgUserRepository.save(orgUser);
        
        return mapToUserResponse(user);
    }

    public UserEntity createNewUser(CreateUserRequest request, String createdBy) {
        UserEntity user;
        user = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .superAdmin(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();

        return userRepository.save(user);
    }

    public boolean removeUserFromOrganisation(String orgId, String userId) {
        Optional<OrgUserEntity> orgUser = orgUserRepository.findByOrgIdAndUserId(orgId, userId);
        if (orgUser.isPresent()) {
            orgUserRepository.delete(orgUser.get());
            return true;
        }
        return false;
    }
    
    public Optional<UserResponse> updateUser(String orgId, String userId, UpdateUserRequest request, String updatedBy) {
        // First check if user is in the organisation
        Optional<OrgUserEntity> orgUser = orgUserRepository.findByOrgIdAndUserId(orgId, userId);
        if (orgUser.isEmpty()) {
            return Optional.empty();
        }
        
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        
        UserEntity user = userOpt.get();
        
        // Update fields if provided
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        
        // Update audit fields
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(updatedBy);
        
        UserEntity updatedUser = userRepository.save(user);
        return Optional.of(mapToUserResponse(updatedUser));
    }
    
    public Optional<UserMembershipResponse> getUserMembership(String orgId, String userId) {
        Optional<OrgUserEntity> orgUser = orgUserRepository.findByOrgIdAndUserId(orgId, userId);
        
        return orgUser.map(this::mapToUserMembershipResponse);
    }
    
    public Optional<UserResponse> updateUserSuperAdmin(String userId, SuperAdminRequest request, String updatedBy) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        
        UserEntity user = userOpt.get();
        
        // Update super admin status if provided
        if (request.getSuperAdmin() != null) {
            user.setSuperAdmin(request.getSuperAdmin());
        }
        
        // Update audit fields
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(updatedBy);
        
        UserEntity updatedUser = userRepository.save(user);
        return Optional.of(mapToUserResponse(updatedUser));
    }

    public Optional<UserResponse> grantSuperAdminAccess(String userId, String updatedBy) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        
        UserEntity user = userOpt.get();
        user.setSuperAdmin(true);
        
        // Update audit fields
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(updatedBy);
        
        UserEntity updatedUser = userRepository.save(user);
        return Optional.of(mapToUserResponse(updatedUser));
    }

    public Optional<UserResponse> revokeSuperAdminAccess(String userId, String updatedBy) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        
        UserEntity user = userOpt.get();
        user.setSuperAdmin(false);
        
        // Update audit fields
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(updatedBy);
        
        UserEntity updatedUser = userRepository.save(user);
        return Optional.of(mapToUserResponse(updatedUser));
    }
    
    private UserResponse mapToUserResponse(UserEntity user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .superAdmin(user.isSuperAdmin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .createdBy(user.getCreatedBy())
                .updatedBy(user.getUpdatedBy())
                .build();
    }
    
    /**
     * Get user by ID
     */
    public Optional<UserEntity> getUserById(String userId) {
        return userRepository.findById(userId);
    }

    /**
     * Check if user is member of organization
     */
    public boolean isUserMemberOfOrganization(String orgId, String userId) {
        return orgUserRepository.findByOrgIdAndUserId(orgId, userId).isPresent();
    }
    
    private UserMembershipResponse mapToUserMembershipResponse(OrgUserEntity orgUser) {
        return UserMembershipResponse.builder()
                .userId(orgUser.getUserId())
                .orgId(orgUser.getOrgId())
                .joinedAt(orgUser.getJoinedAt())
                .invitedBy(orgUser.getInvitedBy())
                .build();
    }
}
