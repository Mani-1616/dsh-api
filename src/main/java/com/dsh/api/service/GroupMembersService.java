package com.dsh.api.service;

import com.dsh.api.dto.BulkAssignMembersRequest;
import com.dsh.api.dto.BulkUnassignMembersRequest;
import com.dsh.api.dto.GroupMemberResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.entity.GroupsEntity;
import com.dsh.api.entity.OrgUserEntity;
import com.dsh.api.entity.UserEntity;
import com.dsh.api.entity.UserGroupEntity;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.GroupsEntityRepository;
import com.dsh.api.repository.OrgUserEntityRepository;
import com.dsh.api.repository.UserEntityRepository;
import com.dsh.api.repository.UserGroupEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GroupMembersService {

    private final UserGroupEntityRepository userGroupRepository;
    private final UserEntityRepository userRepository;
    private final GroupsEntityRepository groupsRepository;
    private final OrgUserEntityRepository orgUserRepository;

    @Autowired
    public GroupMembersService(UserGroupEntityRepository userGroupRepository,
                              UserEntityRepository userRepository,
                              GroupsEntityRepository groupsRepository,
                              OrgUserEntityRepository orgUserRepository) {
        this.userGroupRepository = userGroupRepository;
        this.userRepository = userRepository;
        this.groupsRepository = groupsRepository;
        this.orgUserRepository = orgUserRepository;
    }

    /**
     * Bulk assign members to a group
     */
    public void bulkAssignMembers(String orgId, String groupId, BulkAssignMembersRequest request, String assignedBy) {
        // Validate group exists and belongs to organisation
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        if (group.isEmpty() || !group.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        // Validate all users exist and are part of the organisation
        validateUsersInOrganisation(orgId, request.getUserIds());

        List<UserGroupEntity> userGroupsToCreate = new ArrayList<>();

        for (String userId : request.getUserIds()) {
            // Check if user is already assigned to this group
            if (userGroupRepository.existsByUserIdAndGroupId(userId, groupId)) {
                continue; // Skip if already assigned
            }

            UserGroupEntity userGroup = UserGroupEntity.builder()
                    .userId(userId)
                    .groupId(groupId)
                    .orgId(orgId)
                    .build();
            userGroupsToCreate.add(userGroup);
        }

        if (!userGroupsToCreate.isEmpty()) {
            userGroupRepository.saveAll(userGroupsToCreate);
        }
    }

    /**
     * Bulk unassign members from a group
     */
    public void bulkUnassignMembers(String orgId, String groupId, BulkUnassignMembersRequest request) {
        // Validate group exists and belongs to organisation
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        if (group.isEmpty() || !group.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        // Unassign users from the group
        for (String userId : request.getUserIds()) {
            userGroupRepository.deleteByUserIdAndGroupId(userId, groupId);
        }
    }

    /**
     * Get all members of a group with pagination
     */
    public PageResponse<GroupMemberResponse> getGroupMembers(String orgId, String groupId, int page, int size) {
        // Validate group exists and belongs to organisation
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        if (group.isEmpty() || !group.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<UserGroupEntity> userGroupPage = userGroupRepository.findByGroupId(groupId, pageable);

        List<GroupMemberResponse> members = userGroupPage.getContent().stream()
                .map(this::convertToGroupMemberResponse)
                .collect(Collectors.toList());

        return convertToPageResponse(userGroupPage, page, members);
    }

    /**
     * Get all users in organisation who are not members of the specified group
     */
    public PageResponse<GroupMemberResponse> getNonMembers(String orgId, String groupId, int page, int size) {
        // Validate group exists and belongs to organisation
        Optional<GroupsEntity> group = groupsRepository.findById(groupId);
        if (group.isEmpty() || !group.get().getOrgId().equals(orgId)) {
            throw new BadRequestException("Group not found in this organisation");
        }

        // Get all users in the organisation
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<OrgUserEntity> orgUserPage = orgUserRepository.findByOrgId(orgId, pageable);

        // Get all user IDs that are already members of this group
        List<UserGroupEntity> existingMembers = userGroupRepository.findByGroupId(groupId);
        Set<String> memberUserIds = existingMembers.stream()
                .map(UserGroupEntity::getUserId)
                .collect(Collectors.toSet());

        // Filter out users who are already members of the group
        List<GroupMemberResponse> nonMembers = orgUserPage.getContent().stream()
                .filter(orgUser -> !memberUserIds.contains(orgUser.getUserId()))
                .map(orgUser -> {
                    Optional<UserEntity> user = userRepository.findById(orgUser.getUserId());
                    if (user.isPresent()) {
                        return GroupMemberResponse.builder()
                                .id(null) // No user-group relationship ID
                                .userId(user.get().getId())
                                .username(user.get().getUsername())
                                .email(user.get().getEmail())
                                .firstName(user.get().getFirstName())
                                .lastName(user.get().getLastName())
                                .groupId(groupId)
                                .orgId(orgId)
                                .assignedAt(null) // Not assigned yet
                                .build();
                    }
                    return null;
                })
                .filter(member -> member != null)
                .collect(Collectors.toList());

        // Create a custom page response for non-members
        return PageResponse.<GroupMemberResponse>builder()
                .content(nonMembers)
                .totalPages(orgUserPage.getTotalPages())
                .totalElements(orgUserPage.getTotalElements() - memberUserIds.size())
                .pageNumber(page)
                .pageSize(size)
                .first(page == 1)
                .last(page >= orgUserPage.getTotalPages())
                .hasNext(page < orgUserPage.getTotalPages())
                .hasPrevious(page > 1)
                .build();
    }

    /**
     * Validate that all users exist and are part of the organisation
     */
    private void validateUsersInOrganisation(String orgId, Set<String> userIds) {
        for (String userId : userIds) {
            // Check if user exists
            Optional<UserEntity> user = userRepository.findById(userId);
            if (user.isEmpty()) {
                throw new BadRequestException("User with ID '" + userId + "' does not exist");
            }

            // Check if user is part of the organisation
            Optional<OrgUserEntity> orgUser = orgUserRepository.findByUserIdAndOrgId(userId, orgId);
            if (orgUser.isEmpty()) {
                throw new BadRequestException("User with ID '" + userId + "' is not a member of this organisation");
            }
        }
    }

    /**
     * Convert UserGroupEntity to GroupMemberResponse
     */
    private GroupMemberResponse convertToGroupMemberResponse(UserGroupEntity userGroup) {
        Optional<UserEntity> user = userRepository.findById(userGroup.getUserId());
        if (user.isEmpty()) {
            return null;
        }

        return GroupMemberResponse.builder()
                .id(userGroup.getId())
                .userId(user.get().getId())
                .username(user.get().getUsername())
                .email(user.get().getEmail())
                .firstName(user.get().getFirstName())
                .lastName(user.get().getLastName())
                .groupId(userGroup.getGroupId())
                .orgId(userGroup.getOrgId())
                .assignedAt(null) // UserGroupEntity doesn't have createdAt field
                .build();
    }

    /**
     * Delete all user-group entries for a specific group
     */
    public void deleteAllUserGroupEntriesForGroup(String groupId) {
        userGroupRepository.deleteByGroupId(groupId);
    }

    /**
     * Delete all user-group entries for an entire organisation
     */
    public void deleteAllUserGroupEntriesForOrganisation(String orgId) {
        userGroupRepository.deleteByOrgId(orgId);
    }

    /**
     * Get all groups for a user in a specific organization
     */
    public List<UserGroupEntity> getUserGroupsByUserIdAndOrgId(String userId, String orgId) {
        return userGroupRepository.findByUserId(userId).stream()
                .filter(ug -> ug.getOrgId().equals(orgId))
                .collect(Collectors.toList());
    }

    /**
     * Convert Page to PageResponse
     */
    private PageResponse<GroupMemberResponse> convertToPageResponse(Page<UserGroupEntity> page, int pageNumber, List<GroupMemberResponse> content) {
        return PageResponse.<GroupMemberResponse>builder()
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
}
