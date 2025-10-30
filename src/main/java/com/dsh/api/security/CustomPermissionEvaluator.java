package com.dsh.api.security;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Custom permission evaluator for checking user permissions
 */
@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {
    
    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication instanceof UserPermissionAuthentication) {
            UserPermissionAuthentication userAuth = (UserPermissionAuthentication) authentication;
            String requiredPermission = (String) permission;
            
            // If no permission is required, only super admin can access
            if (requiredPermission == null || requiredPermission.isEmpty()) {
                return userAuth.isSuperAdmin();
            }
            
            // Check if user has the required permission
            return userAuth.hasPermission(requiredPermission);
        }
        
        return false;
    }
    
    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return hasPermission(authentication, null, permission);
    }
}
