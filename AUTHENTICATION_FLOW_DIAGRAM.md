# Authentication and Authorization Flow Diagram

## Complete Flow: UserAuthFilter → PermissionAspect

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           REQUEST ARRIVES                                        │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                        UserAuthFilter.doFilter()                                │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 1: Check if endpoint is public                                            │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │ isPublicEndpoint(path, method)                                         │   │
│  │ • /actuator, /health, /swagger-ui, /api-docs, /v3/api-docs            │   │
│  │ • /css/, /js/, /images/, /favicon.ico                                  │   │
│  │ • /, /index.html, /script.js, /styles.css                             │   │
│  │ • /api/portal/users (GET only)                                         │   │
│  │ • /api/portal/permissions (GET only)                                   │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
                              ┌─────────────────┐
                              │   Is Public?    │
                              └─────────────────┘
                                        │
                              ┌─────────┴─────────┐
                              │ YES               │ NO
                              ▼                   ▼
                    ┌─────────────────┐   ┌─────────────────────────────────────┐
                    │ ALLOW REQUEST   │   │ STEP 2: Validate and extract user  │
                    │ (skip auth)     │   │ ┌─────────────────────────────────┐ │
                    └─────────────────┘   │ │ validateAndExtractUser()        │ │
                                          │ │ • Check X-User-ID header        │ │
                                          │ │ • userRepository.findById()     │ │
                                          │ │ • Return UserEntity or null     │ │
                                          │ └─────────────────────────────────┘ │
                                          └─────────────────────────────────────┘
                                                        │
                                                        ▼
                                              ┌─────────────────┐
                                              │  User Found?    │
                                              └─────────────────┘
                                                        │
                                              ┌─────────┴─────────┐
                                              │ NO                │ YES
                                              ▼                   ▼
                                    ┌─────────────────┐   ┌─────────────────────────────────────┐
                                    │ 401 UNAUTHORIZED│   │ STEP 3: Extract IDs from URL        │
                                    │ "User not found"│   │ • orgId = extractOrgIdFromPath()    │
                                    └─────────────────┘   │ • gatewayId = extractGatewayId()    │
                                                          │ • contentId = extractContentId()    │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
                                                          ┌─────────────────────────────────────┐
                                                          │ STEP 4: Check super admin for null  │
                                                          │ orgId                                │
                                                          │ ┌─────────────────────────────────┐ │
                                                          │ │ if (orgId == null) {            │ │
                                                          │ │   if (!user.isSuperAdmin()) {   │ │
                                                          │ │     return 403 FORBIDDEN        │ │
                                                          │ │   }                              │ │
                                                          │ │ }                                │ │
                                                          │ └─────────────────────────────────┘ │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
                                                          ┌─────────────────────────────────────┐
                                                          │ STEP 5: Prepare user context        │
                                                          │ ┌─────────────────────────────────┐ │
                                                          │ │ prepareUserContext(user, orgId)  │ │
                                                          │ │ • Get user groups in org         │ │
                                                          │ │ • Get roles from groups          │ │
                                                          │ │ • Expand permission hierarchy    │ │
                                                          │ │ • Collect resource accesses      │ │
                                                          │ │ • Return UserPermissionAuth      │ │
                                                          │ └─────────────────────────────────┘ │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
                                                          ┌─────────────────────────────────────┐
                                                          │ STEP 6: Check gateway resource      │
                                                          │ access (if gatewayId present)       │
                                                          │ ┌─────────────────────────────────┐ │
                                                          │ │ checkGatewayResourceAccess()     │ │
                                                          │ │ • Get required permission level  │ │
                                                          │ │ • Check ALL access               │ │
                                                          │ │ • Check SELECTED access          │ │
                                                          │ │ • Return 403 if denied           │ │
                                                          │ └─────────────────────────────────┘ │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
                                                          ┌─────────────────────────────────────┐
                                                          │ STEP 7: Check content resource      │
                                                          │ access (if contentId present)       │
                                                          │ ┌─────────────────────────────────┐ │
                                                          │ │ checkContentResourceAccess()     │ │
                                                          │ │ • Get required permission level  │ │
                                                          │ │ • Check ALL access               │ │
                                                          │ │ • Check SELECTED access          │ │
                                                          │ │ • Return 403 if denied           │ │
                                                          │ └─────────────────────────────────┘ │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
                                                          ┌─────────────────────────────────────┐
                                                          │ STEP 8: Set authentication context  │
                                                          │ SecurityContextHolder.setAuth()     │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
                                                          ┌─────────────────────────────────────┐
                                                          │           ALLOW REQUEST              │
                                                          │        (proceed to controller)      │
                                                          └─────────────────────────────────────┘
                                                                        │
                                                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           CONTROLLER METHOD                                     │
│                    (with @RequirePermission annotation)                         │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                        PermissionAspect.checkPermission()                       │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 1: Get authentication from SecurityContext                               │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │ Authentication auth = SecurityContextHolder.getContext()               │   │
│  │ .getAuthentication()                                                   │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 2: Validate authentication type                                           │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │ if (auth instanceof UserPermissionAuthentication) {                    │   │
│  │   // Continue with permission check                                    │   │
│  │ } else {                                                               │   │
│  │   throw AccessDeniedException("Invalid authentication")                │   │
│  │ }                                                                      │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│  STEP 3: Check required permission                                              │
│  ┌─────────────────────────────────────────────────────────────────────────┐   │
│  │ String requiredPermission = requirePermission.value()                  │   │
│  │                                                                         │   │
│  │ if (requiredPermission == null || requiredPermission.isEmpty()) {      │   │
│  │   // No specific permission required                                    │   │
│  │   if (!userAuth.isSuperAdmin()) {                                      │   │
│  │     throw AccessDeniedException("Super admin required")                │   │
│  │   }                                                                     │   │
│  │ } else {                                                                │   │
│  │   // Specific permission required                                       │   │
│  │   if (!userAuth.hasPermission(requiredPermission)) {                   │   │
│  │     throw AccessDeniedException("Required permission: " +              │   │
│  │       requiredPermission)                                              │   │
│  │   }                                                                     │   │
│  │ }                                                                       │   │
│  └─────────────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
                              ┌─────────────────┐
                              │ Permission OK?  │
                              └─────────────────┘
                                        │
                              ┌─────────┴─────────┐
                              │ NO                │ YES
                              ▼                   ▼
                    ┌─────────────────┐   ┌─────────────────────────────────────┐
                    │ 403 FORBIDDEN   │   │ EXECUTE CONTROLLER METHOD          │
                    │ AccessDenied    │   │ joinPoint.proceed()                │
                    │ Exception       │   └─────────────────────────────────────┘
                    └─────────────────┘
```

## Permission Level Hierarchy

```
ADMIN (4) > DELETE (3) > WRITE (2) > READ (1) > NONE (0)
```

## Resource Access Types

### ALL Access
- User has access to all resources of a specific type
- Checked first in resource access validation

### SELECTED Access  
- User has access to specific resource IDs only
- Checked after ALL access validation
- Resource ID must be in user's accessible resource list

## HTTP Method to Permission Level Mapping

```
GET    → READ   permission required
PUT    → WRITE  permission required  
POST   → WRITE  permission required
DELETE → DELETE permission required
```

## Key Security Points

1. **User Existence**: Checked only once in `validateAndExtractUser()`
2. **Super Admin Access**: Required for portal-level operations (null orgId)
3. **Resource Access**: Validated before organization permissions
4. **Permission Hierarchy**: Higher levels include lower levels automatically
5. **Context Reuse**: UserPermissionAuthentication prepared once and reused
6. **Method-Level Security**: Final permission check via @RequirePermission annotation
