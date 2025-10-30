package com.dsh.api.security;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Aspect to handle @RequirePermission annotation
 */
@Aspect
@Component
@Slf4j
public class PermissionAspect {
    
    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication instanceof UserPermissionAuthentication) {
            UserPermissionAuthentication userAuth = (UserPermissionAuthentication) authentication;
            String requiredPermission = requirePermission.value();
            
            // If no permission is required, only super admin can access
            if (requiredPermission == null || requiredPermission.isEmpty()) {
                if (!userAuth.isSuperAdmin()) {
                    throw new AccessDeniedException("Access denied. Super admin privileges required.");
                }
            } else {
                // Check if user has the required permission
                if (!userAuth.hasPermission(requiredPermission)) {
                    throw new AccessDeniedException("Access denied. Required permission: " + requiredPermission);
                }
            }
        } else {
            throw new AccessDeniedException("Access denied. Invalid authentication.");
        }
        
        return joinPoint.proceed();
    }
}
