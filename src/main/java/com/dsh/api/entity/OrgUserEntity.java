package com.dsh.api.entity;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("org_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrgUserEntity {
    @Id
    private String id;
    
    @NotNull
    private String userId;
    
    @NotNull
    private String orgId;
    
    private LocalDateTime joinedAt;
    
    private String invitedBy;
    
}