package com.dsh.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document("contents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentsEntity {
    private String id;
    private String name;
    private String description;
    private String orgId;
    private List<ContentVersion> versions;
    private DigitalContentType contentType;
    @Builder.Default
    private VisibilityType visibility = VisibilityType.getDefault();
}
