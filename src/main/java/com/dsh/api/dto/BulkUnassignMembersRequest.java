package com.dsh.api.dto;

import jakarta.validation.constraints.NotEmpty;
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
public class BulkUnassignMembersRequest {
    
    @NotEmpty(message = "At least one user ID is required")
    @Size(max = 100, message = "Cannot unassign more than 100 users at once")
    private Set<String> userIds;
}
