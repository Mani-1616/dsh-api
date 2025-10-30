package com.dsh.api.security;

import com.dsh.api.entity.ResourceAccess;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Custom authentication object that holds user permissions for a specific organization
 */
public class UserPermissionAuthentication extends AbstractAuthenticationToken {
    
    private final String userId;
    private final String orgId;
    private final Set<String> permissions;
    private final boolean isSuperAdmin;
    private final List<ResourceAccess> resourceAccesses;
    
    public UserPermissionAuthentication(String userId, String orgId, Set<String> permissions, boolean isSuperAdmin) {
        this(userId, orgId, permissions, isSuperAdmin, null);
    }
    
    public UserPermissionAuthentication(String userId, String orgId, Set<String> permissions, boolean isSuperAdmin, List<ResourceAccess> resourceAccesses) {
        super(permissions.stream()
                .map(permission -> new SimpleGrantedAuthority("PERMISSION_" + permission))
                .collect(Collectors.toList()));
        
        this.userId = userId;
        this.orgId = orgId;
        this.permissions = permissions;
        this.isSuperAdmin = isSuperAdmin;
        this.resourceAccesses = resourceAccesses;
        setAuthenticated(true);
    }
    
    @Override
    public Object getCredentials() {
        return null;
    }
    
    @Override
    public Object getPrincipal() {
        return userId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getOrgId() {
        return orgId;
    }
    
    public Set<String> getPermissions() {
        return permissions;
    }
    
    public boolean isSuperAdmin() {
        return isSuperAdmin;
    }
    
    public boolean hasPermission(String permission) {
        return isSuperAdmin || permissions.contains(permission);
    }
    
    public List<ResourceAccess> getResourceAccesses() {
        return resourceAccesses;
    }
}
