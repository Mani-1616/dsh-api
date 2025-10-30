package com.dsh.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("gateways")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GatewayEntity {
    private String id;
    private String name;
    private String description;
    private String url;
    private String orgId;
    private String createdBy;
}
