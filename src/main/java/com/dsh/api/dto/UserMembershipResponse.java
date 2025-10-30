package com.dsh.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMembershipResponse {
    
    private String userId;
    private String orgId;
    private LocalDateTime joinedAt;
    private String invitedBy;
}
