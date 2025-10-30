package com.dsh.api.filter;

import com.dsh.api.entity.UserEntity;
import com.dsh.api.entity.ResourceType;
import com.dsh.api.entity.PermissionLevel;
import com.dsh.api.repository.UserEntityRepository;
import com.dsh.api.security.UserPermissionAuthentication;
import com.dsh.api.service.UserPermissionService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class UserAuthFilter implements Filter {

    private static final String USER_ID_HEADER = "X-User-ID";
    private static final String USER_ID_ATTRIBUTE = "userId";
    private static final Pattern ORG_ID_PATTERN = Pattern.compile("/api/orgs/([^/]+)");
    private static final Pattern GATEWAY_ID_PATTERN = Pattern.compile("/api/orgs/[^/]+/resources/gateways/([^/]+)");
    private static final Pattern CONTENT_ID_PATTERN = Pattern.compile("/api/orgs/[^/]+/resources/contents/([^/]+)");
    private static final Set<String> PUBLIC_PREFIX_PATHS = Set.of("/actuator", "/health", "/swagger-ui", "/api-docs", "/v3/api-docs", "/css/", "/js/", "/images/", "/favicon.ico");
    private static final Set<String> PUBLIC_EXACT_PATHS = Set.of("/", "/index.html", "/script.js", "/styles.css");
    private final UserEntityRepository userRepository;
    private final UserPermissionService userPermissionService;
    
    public UserAuthFilter(UserEntityRepository userRepository, UserPermissionService userPermissionService) {
        this.userRepository = userRepository;
        this.userPermissionService = userPermissionService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();

        // Step 1: Skip filtering for public endpoints
        if (isPublicEndpoint(path, httpRequest.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Step 2: Validate and extract user ID
        UserEntity user = validateAndExtractUser(httpRequest, httpResponse);
        if (user == null) {
            return;
        }
        String userId = user.getId();
        httpRequest.setAttribute(USER_ID_ATTRIBUTE, userId);

        // this endpoint needs userId attribute
        if(path.equals("/api/orgs") && "GET".equals(httpRequest.getMethod())){
            filterChain.doFilter(request, response);
            return;
        }
        
        // Step 3: Extract orgId and resource IDs from URL
        String orgId = extractOrgIdFromPath(path);
        String gatewayId = extractGatewayIdFromPath(path);
        String contentId = extractContentIdFromPath(path);
        
        // Step 4: If orgId is null, block request if user is not super admin
        if (orgId == null) {
            if (!user.isSuperAdmin()) {
                sendForbiddenResponse(httpResponse, "Access denied. Super admin privileges required for portal-level operations.");
                return;
            }
        }
        
        // Step 5: Prepare user context
        UserPermissionAuthentication userContext = userPermissionService.prepareUserContext(user, orgId);
        
        // Step 6: Check resource access for gatewayId if present
        if (gatewayId != null) {
            if (!checkGatewayResourceAccess(userContext, gatewayId, httpRequest.getMethod(), httpResponse)) {
                return;
            }
        }
        
        // Step 7: Check resource access for contentId if present
        if (contentId != null) {
            if (!checkContentResourceAccess(userContext, contentId, httpRequest.getMethod(), httpResponse)) {
                return;
            }
        }
        
        // Step 8: Set authentication context and allow request
        SecurityContextHolder.getContext().setAuthentication(userContext);
        
        filterChain.doFilter(request, response);
    }

    /**
     * Extract organization ID from the request path
     */
    private String extractOrgIdFromPath(String path) {
        Matcher matcher = ORG_ID_PATTERN.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    /**
     * Extract gateway ID from the request path
     */
    private String extractGatewayIdFromPath(String path) {
        Matcher matcher = GATEWAY_ID_PATTERN.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    /**
     * Extract content ID from the request path
     */
    private String extractContentIdFromPath(String path) {
        Matcher matcher = CONTENT_ID_PATTERN.matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    /**
     * Get required permission level based on HTTP method
     */
    private PermissionLevel getRequiredPermissionLevel(String method) {
        switch (method.toUpperCase()) {
            case "GET":
                return PermissionLevel.READ;
            case "PUT":
            case "POST":
                return PermissionLevel.WRITE;
            case "DELETE":
                return PermissionLevel.DELETE;
            default:
                return PermissionLevel.READ; // Default to READ for safety
        }
    }
    
    /**
     * Check if the endpoint is public and should skip authentication
     */
    private boolean isPublicEndpoint(String path, String method) {
        return PUBLIC_PREFIX_PATHS.stream().anyMatch(path::startsWith) || 
               PUBLIC_EXACT_PATHS.contains(path) || 
               (path.equals("/api/portal/users") && "GET".equals(method)) ||
               (path.equals("/api/portal/permissions") && "GET".equals(method));
    }
    
    /**
     * Validate and extract user from request header
     */
    private UserEntity validateAndExtractUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String userId = request.getHeader(USER_ID_HEADER);
        
        if (userId == null || userId.trim().isEmpty()) {
            sendUnauthorizedResponse(response, "X-User-ID header is required");
            return null;
        }
        
        userId = userId.trim();
        
        // Check if user exists - this is the only place where we check user existence
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            sendUnauthorizedResponse(response, "User not found");
            return null;
        }
        
        return userOpt.get();
    }
    
    /**
     * Check resource access for gateway resources
     */
    private boolean checkGatewayResourceAccess(UserPermissionAuthentication userContext, String gatewayId, 
                                             String method, HttpServletResponse response) throws IOException {
        if (userContext == null) {
            sendUnauthorizedResponse(response, "User not found or not member of organization");
            return false;
        }
        
        PermissionLevel requiredLevel = getRequiredPermissionLevel(method);
        
        if (!userPermissionService.hasResourceAccessFromContext(userContext, ResourceType.GATEWAY, gatewayId, requiredLevel)) {
            sendForbiddenResponse(response, "Access denied. Insufficient permissions for gateway resource.");
            return false;
        }
        
        return true;
    }
    
    /**
     * Check resource access for content resources
     */
    private boolean checkContentResourceAccess(UserPermissionAuthentication userContext, String contentId, 
                                             String method, HttpServletResponse response) throws IOException {
        if (userContext == null) {
            sendUnauthorizedResponse(response, "User not found or not member of organization");
            return false;
        }
        
        PermissionLevel requiredLevel = getRequiredPermissionLevel(method);
        
        if (!userPermissionService.hasResourceAccessFromContext(userContext, ResourceType.DIGITAL_CONTENT, contentId, requiredLevel)) {
            sendForbiddenResponse(response, "Access denied. Insufficient permissions for content resource.");
            return false;
        }
        
        return true;
    }
    
    /**
     * Send unauthorized response
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}");
    }
    
    /**
     * Send forbidden response
     */
    private void sendForbiddenResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"" + message + "\"}");
    }
}