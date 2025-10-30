package com.dsh.api.config;

import com.dsh.api.dto.CreateUserRequest;
import com.dsh.api.dto.SuperAdminRequest;
import com.dsh.api.service.PermissionService;
import com.dsh.api.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@Slf4j
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        setup();
    }

    private void setup() {
        setupPermissions();
//        setupSuperAdminUser();
    }

    private void setupSuperAdminUser() {
        CreateUserRequest user = CreateUserRequest.builder()
                .email("system-admin@dsh.com")
                .firstName("System")
                .lastName("Admin")
                .username("admin")
                .build();
        userService.createNewUser(user, "system");
        userService.updateUserSuperAdmin("admin", new SuperAdminRequest(true), "system");
    }

    private void setupPermissions() {
        // Create organization permissions
        permissionService.createPermissionIfNotExists(
                "org.admin",
                "Full administrative access to organization"
        );
        permissionService.createPermissionIfNotExists(
                "org.read",
                "Read-only access to organization"
        );
        permissionService.createPermissionIfNotExists(
                "org.write",
                "Write access to organization"
        );
        permissionService.createPermissionIfNotExists(
                "org.delete",
                "Delete access to organization"
        );

        // Create gateway permissions
        permissionService.createPermissionIfNotExists(
                "gateways.admin",
                "Full administrative access to gateways"
        );
        permissionService.createPermissionIfNotExists(
                "gateways.read",
                "Read-only access to gateways"
        );
        permissionService.createPermissionIfNotExists(
                "gateways.write",
                "Write access to gateways"
        );
        permissionService.createPermissionIfNotExists(
                "gateways.delete",
                "Delete access to gateways"
        );

        // Create content permissions
        permissionService.createPermissionIfNotExists(
                "contents.admin",
                "Full administrative access to contents"
        );
        permissionService.createPermissionIfNotExists(
                "contents.read",
                "Read-only access to contents"
        );
        permissionService.createPermissionIfNotExists(
                "contents.write",
                "Write access to contents"
        );
        permissionService.createPermissionIfNotExists(
                "contents.delete",
                "Delete access to contents"
        );

        // Create user permissions
        permissionService.createPermissionIfNotExists(
                "users.admin",
                "Full administrative access to users"
        );
        permissionService.createPermissionIfNotExists(
                "users.read",
                "Read-only access to users"
        );
        permissionService.createPermissionIfNotExists(
                "users.write",
                "Write access to users"
        );
        permissionService.createPermissionIfNotExists(
                "users.delete",
                "Delete access to users"
        );

        // Create group permissions
        permissionService.createPermissionIfNotExists(
                "groups.admin",
                "Full administrative access to groups"
        );
        permissionService.createPermissionIfNotExists(
                "groups.read",
                "Read-only access to groups"
        );
        permissionService.createPermissionIfNotExists(
                "groups.write",
                "Write access to groups"
        );
        permissionService.createPermissionIfNotExists(
                "groups.delete",
                "Delete access to groups"
        );

        // Create role permissions
        permissionService.createPermissionIfNotExists(
                "roles.admin",
                "Full administrative access to roles"
        );
        permissionService.createPermissionIfNotExists(
                "roles.read",
                "Read-only access to roles"
        );
        permissionService.createPermissionIfNotExists(
                "roles.write",
                "Write access to roles"
        );
        permissionService.createPermissionIfNotExists(
                "roles.delete",
                "Delete access to roles"
        );

        log.info("Permission data initialization completed successfully! Created 24 permissions.");
    }
} 