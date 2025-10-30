package com.dsh.api.dto;

import com.dsh.api.entity.DigitalContentType;
import com.dsh.api.entity.ContentVersion;
import com.dsh.api.entity.VisibilityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentResponse {
    private String id;
    private String name;
    private String description;
    private String orgId;
    private List<ContentVersion> versions;
    private DigitalContentType contentType;
    private VisibilityType visibility;
}
