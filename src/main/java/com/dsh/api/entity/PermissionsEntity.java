package com.dsh.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionsEntity {
    @Id
    private String id;
    @Indexed(unique = true)
    private String name;
    private String description;
}