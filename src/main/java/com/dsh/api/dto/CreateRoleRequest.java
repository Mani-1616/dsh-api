package com.dsh.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRoleRequest {
    
    @NotBlank(message = "Role name is required")
    @Pattern(regexp = "^[a-zA-Z0-9_\\s]{3,50}$", message = "Role name must be 3-50 characters long and contain only letters, numbers, underscores, and spaces")
    private String name;
    
    @Size(max = 200, message = "Description must not exceed 200 characters")
    private String description;
    
    @NotEmpty(message = "At least one permission is required")
    private Set<String> permissions;
}
