package com.dsh.api.entity;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("user_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserGroupEntity {
    @Id
    private String id;
    
    @NotNull
    private String userId;
    
    @NotNull
    private String groupId;
    
    @NotNull
    private String orgId;
} 