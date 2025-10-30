package com.dsh.api.entity;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Document("groups")
@CompoundIndexes({
    @CompoundIndex(name = "orgId_name_unique", def = "{'orgId': 1, 'name': 1}", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupsEntity {
    @Id
    private String id;
    private String name;
    private String description;
    @NotNull
    private String orgId;
    private boolean defaultGroup;
    private Set<String> roleIds;
    private List<ResourceAccess> resourceAccesses;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
