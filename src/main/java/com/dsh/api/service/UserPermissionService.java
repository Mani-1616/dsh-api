package com.dsh.api.service;

import com.dsh.api.entity.UserEntity;
import com.dsh.api.entity.UserGroupEntity;
import com.dsh.api.entity.GroupsEntity;
import com.dsh.api.entity.RolesEntity;
import com.dsh.api.entity.PermissionsEntity;
import com.dsh.api.entity.ResourceAccess;
import com.dsh.api.entity.ResourceType;
import com.dsh.api.entity.ResourceSelectionType;
import com.dsh.api.entity.PermissionLevel;
import com.dsh.api.security.UserPermissionAuthentication;
import com.dsh.api.repository.UserEntityRepository;
import com.dsh.api.repository.UserGroupEntityRepository;
import com.dsh.api.repository.GroupsEntityRepository;
import com.dsh.api.repository.RolesEntityRepository;
import com.dsh.api.repository.PermissionEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserPermissionService {
    
    private final UserEntityRepository userRepository;
    private final UserGroupEntityRepository userGroupRepository;
    private final GroupsEntityRepository groupsRepository;
    private final RolesEntityRepository rolesRepository;
    private final PermissionEntityRepository permissionRepository;
    
    @Autowired
    public UserPermissionService(UserEntityRepository userRepository,
                               UserGroupEntityRepository userGroupRepository,
                               GroupsEntityRepository groupsRepository,
                               RolesEntityRepository rolesRepository,
                               PermissionEntityRepository permissionRepository) {
        this.userRepository = userRepository;
        this.userGroupRepository = userGroupRepository;
        this.groupsRepository = groupsRepository;
        this.rolesRepository = rolesRepository;
        this.permissionRepository = permissionRepository;
    }
    
    /**
     * Get all permissions for a user in a specific organization
     */
    public Set<String> getUserPermissions(String userId, String orgId) {
        Set<String> permissions = new HashSet<>();
        
        // Check if user is super admin
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent() && userOpt.get().isSuperAdmin()) {
            // Super admin has all permissions
            return getAllPermissionNames();
        }
        
        // If no orgId provided, return empty permissions (user needs to be in an org to have permissions)
        if (orgId == null || orgId.trim().isEmpty()) {
            return permissions;
        }
        
        // Get user's groups in the organization
        List<UserGroupEntity> userGroups = userGroupRepository.findByUserIdAndOrgId(userId, orgId);
        if (userGroups.isEmpty()) {
            return permissions; // No groups, no permissions
        }
        
        // Get all group IDs
        Set<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toSet());
        
        // Get all groups
        List<GroupsEntity> groups = groupsRepository.findAllById(groupIds);
        
        // Get all roles from all groups
        Set<String> roleIds = new HashSet<>();
        for (GroupsEntity group : groups) {
            if (group.getRoleIds() != null) {
                roleIds.addAll(group.getRoleIds());
            }
        }
        
        // Get all roles
        List<RolesEntity> roles = rolesRepository.findAllById(roleIds);
        
        // Get all permissions from all roles and expand hierarchy
        for (RolesEntity role : roles) {
            if (role.getPermissions() != null) {
                for (String permission : role.getPermissions()) {
                    permissions.addAll(expandPermissionHierarchy(permission));
                }
            }
        }
        
        return permissions;
    }

    /**
     * Get all permission names from the database
     */
    private Set<String> getAllPermissionNames() {
        return permissionRepository.findAll().stream()
                .map(PermissionsEntity::getName)
                .collect(Collectors.toSet());
    }
    
    /**
     * Expand permission hierarchy (e.g., gateway.admin includes gateway.read, gateway.write, gateway.delete)
     */
    public Set<String> expandPermissionHierarchy(String permission) {
        Set<String> expandedPermissions = new HashSet<>();
        expandedPermissions.add(permission);
        if (permission.endsWith(".admin")) {
            String basePermission = permission.substring(0, permission.lastIndexOf(".admin"));
            expandedPermissions.add(basePermission + ".read");
            expandedPermissions.add(basePermission + ".write");
            expandedPermissions.add(basePermission + ".delete");
        } else if (permission.endsWith(".delete")) {
            String basePermission = permission.substring(0, permission.lastIndexOf(".delete"));
            expandedPermissions.add(basePermission + ".read");
            expandedPermissions.add(basePermission + ".write");
        } else if (permission.endsWith(".write")) {
            String basePermission = permission.substring(0, permission.lastIndexOf(".write"));
            expandedPermissions.add(basePermission + ".read");
        }
        return expandedPermissions;
    }
    
    /**
     * Check if user has access to a specific resource with the required permission level
     */
    public boolean hasResourceAccess(String userId, String orgId, ResourceType resourceType, String resourceId, PermissionLevel requiredLevel) {
        // Check if user is super admin
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent() && userOpt.get().isSuperAdmin()) {
            return true;
        }
        
        // If no orgId provided, user needs to be in an org to have resource access
        if (orgId == null || orgId.trim().isEmpty()) {
            return false;
        }
        
        // Get user's groups in the organization
        List<UserGroupEntity> userGroups = userGroupRepository.findByUserIdAndOrgId(userId, orgId);
        if (userGroups.isEmpty()) {
            return false; // No groups, no resource access
        }
        
        // Get all group IDs
        Set<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toSet());
        
        // Get all groups
        List<GroupsEntity> groups = groupsRepository.findAllById(groupIds);
        
        // Check if user has access to all resources (ORG_ADMIN_GROUP or ALL access)
        boolean hasAllAccess = groups.stream()
                .anyMatch(group -> "ORG_ADMIN_GROUP".equals(group.getName()));
        
        if (!hasAllAccess) {
            // Check for ALL access in resource access
            for (GroupsEntity group : groups) {
                if (group.getResourceAccesses() != null) {
                    for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                        if (resourceAccess.getResourceType() == resourceType &&
                            resourceAccess.getResourceSelectionType() == ResourceSelectionType.ALL &&
                            hasRequiredPermissionLevel(resourceAccess.getPermissionLevel(), requiredLevel)) {
                            return true;
                        }
                    }
                }
            }
        } else {
            // User is in ORG_ADMIN_GROUP, check if they have the required permission level
            // For admin group, we assume they have ADMIN level access
            return hasRequiredPermissionLevel(PermissionLevel.ADMIN, requiredLevel);
        }
        
        // Check for SELECTED access to specific resource
        for (GroupsEntity group : groups) {
            if (group.getResourceAccesses() != null) {
                for (ResourceAccess resourceAccess : group.getResourceAccesses()) {
                    if (resourceAccess.getResourceType() == resourceType &&
                        resourceAccess.getResourceSelectionType() == ResourceSelectionType.SELECTED &&
                        resourceAccess.getResourceIds() != null &&
                        resourceAccess.getResourceIds().contains(resourceId) &&
                        hasRequiredPermissionLevel(resourceAccess.getPermissionLevel(), requiredLevel)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Check if the user's permission level meets the required permission level
     * Permission hierarchy: ADMIN > DELETE > WRITE > READ > NONE
     */
    private boolean hasRequiredPermissionLevel(PermissionLevel userLevel, PermissionLevel requiredLevel) {
        if (userLevel == null || requiredLevel == null) {
            return false;
        }
        
        // Define permission hierarchy
        Map<PermissionLevel, Integer> hierarchy = new HashMap<>();
        hierarchy.put(PermissionLevel.NONE, 0);
        hierarchy.put(PermissionLevel.READ, 1);
        hierarchy.put(PermissionLevel.WRITE, 2);
        hierarchy.put(PermissionLevel.DELETE, 3);
        hierarchy.put(PermissionLevel.ADMIN, 4);
        
        Integer userLevelValue = hierarchy.get(userLevel);
        Integer requiredLevelValue = hierarchy.get(requiredLevel);
        
        return userLevelValue != null && requiredLevelValue != null && userLevelValue >= requiredLevelValue;
    }
    
    /**
     * Prepare UserPermissionAuthentication context with all user data
     */
    public UserPermissionAuthentication prepareUserContext(UserEntity user, String orgId) {
        String userId = user.getId();
        
        // If no orgId provided, return context for super admin only
        if (orgId == null || orgId.trim().isEmpty()) {
            if (user.isSuperAdmin()) {
                return new UserPermissionAuthentication(userId, null, getAllPermissionNames(), true, null);
            }
            return null; // Non-super admin without orgId
        }
        
        // Get user's groups in the organization
        List<UserGroupEntity> userGroups = userGroupRepository.findByUserIdAndOrgId(userId, orgId);
        if (userGroups.isEmpty()) {
            return new UserPermissionAuthentication(userId, orgId, new HashSet<>(), user.isSuperAdmin(), new ArrayList<>());
        }
        
        // Get all group IDs
        Set<String> groupIds = userGroups.stream()
                .map(UserGroupEntity::getGroupId)
                .collect(Collectors.toSet());
        
        // Get all groups
        List<GroupsEntity> groups = groupsRepository.findAllById(groupIds);
        
        // Get all roles from all groups
        Set<String> roleIds = new HashSet<>();
        for (GroupsEntity group : groups) {
            if (group.getRoleIds() != null) {
                roleIds.addAll(group.getRoleIds());
            }
        }
        
        // Get all roles
        List<RolesEntity> roles = rolesRepository.findAllById(roleIds);
        
        // Get all permissions from all roles and expand hierarchy
        Set<String> permissions = new HashSet<>();
        for (RolesEntity role : roles) {
            if (role.getPermissions() != null) {
                for (String permission : role.getPermissions()) {
                    permissions.addAll(expandPermissionHierarchy(permission));
                }
            }
        }
        
        // Collect all resource accesses from groups
        List<ResourceAccess> resourceAccesses = new ArrayList<>();
        for (GroupsEntity group : groups) {
            if (group.getResourceAccesses() != null) {
                resourceAccesses.addAll(group.getResourceAccesses());
            }
        }
        
        return new UserPermissionAuthentication(userId, orgId, permissions, user.isSuperAdmin(), resourceAccesses);
    }
    
    /**
     * Check if user has access to a specific resource using prepared context
     */
    public boolean hasResourceAccessFromContext(UserPermissionAuthentication context, ResourceType resourceType, String resourceId, PermissionLevel requiredLevel) {
        if (context == null) {
            return false;
        }
        
        // Super admin has access to all resources
        if (context.isSuperAdmin()) {
            return true;
        }
        
        // Check if user has access to all resources (ORG_ADMIN_GROUP or ALL access)
        boolean hasAllAccess = context.getResourceAccesses().stream()
                .anyMatch(ra -> ra.getResourceType() == resourceType &&
                               ra.getResourceSelectionType() == ResourceSelectionType.ALL &&
                               hasRequiredPermissionLevel(ra.getPermissionLevel(), requiredLevel));
        
        if (hasAllAccess) {
            return true;
        }
        
        // Check for SELECTED access to specific resource
        return context.getResourceAccesses().stream()
                .anyMatch(ra -> ra.getResourceType() == resourceType &&
                               ra.getResourceSelectionType() == ResourceSelectionType.SELECTED &&
                               ra.getResourceIds() != null &&
                               ra.getResourceIds().contains(resourceId) &&
                               hasRequiredPermissionLevel(ra.getPermissionLevel(), requiredLevel));
    }
}
