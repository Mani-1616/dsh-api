package com.dsh.api.dto;

import com.dsh.api.entity.DigitalContentType;
import com.dsh.api.entity.ContentVersion;
import com.dsh.api.entity.VisibilityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateContentRequest {
    
    @NotBlank(message = "Content name is required")
    @Size(min = 3, max = 100, message = "Content name must be between 3 and 100 characters")
    private String name;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @NotNull(message = "Content type is required")
    private DigitalContentType contentType;
    
    @Builder.Default
    private VisibilityType visibility = VisibilityType.getDefault();
    
    private List<ContentVersion> versions;
}
