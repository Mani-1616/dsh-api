package com.dsh.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GatewayResponse {
    private String id;
    private String name;
    private String description;
    private String url;
    private String orgId;
    private String createdBy;
}
