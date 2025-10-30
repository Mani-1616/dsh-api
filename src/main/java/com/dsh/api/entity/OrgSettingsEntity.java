package com.dsh.api.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("org_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrgSettingsEntity {
    @Id
    private String id;
    private String organisationId;
/*  private List<PortalSettingsModel> portalsSettings;
    private List<MetadataSettingsModel> metadataSettings;
    private List<GatewayTypeSettingsModel> gatewayTypeSettings;
    private UiCustomisationSettingsModel uiCustomisationSettings;
    private AffinitySettingsModel affinitySettings;
    private AnalyticsSettingsModel analyticsSettings;
    private WorkflowSettingsModel workflowSettings;*/
}
