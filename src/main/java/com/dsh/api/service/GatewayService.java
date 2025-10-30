package com.dsh.api.service;

import com.dsh.api.dto.CreateGatewayRequest;
import com.dsh.api.dto.GatewayResponse;
import com.dsh.api.dto.PageResponse;
import com.dsh.api.dto.UpdateGatewayRequest;
import com.dsh.api.entity.GatewayEntity;
import com.dsh.api.exception.BadRequestException;
import com.dsh.api.repository.GatewayEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GatewayService {

    private final GatewayEntityRepository gatewayRepository;

    @Autowired
    public GatewayService(GatewayEntityRepository gatewayRepository) {
        this.gatewayRepository = gatewayRepository;
    }

    /**
     * Create a new gateway
     */
    public GatewayResponse createGateway(String orgId, CreateGatewayRequest request, String createdBy) {
        // Check if gateway name already exists in the organisation
        if (gatewayRepository.findByOrgId(orgId).stream()
                .anyMatch(gateway -> gateway.getName().equals(request.getName()))) {
            throw new BadRequestException("Gateway with name '" + request.getName() + "' already exists in this organisation");
        }

        GatewayEntity gateway = GatewayEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .url(request.getUrl())
                .orgId(orgId)
                .createdBy(createdBy)
                .build();

        GatewayEntity savedGateway = gatewayRepository.save(gateway);
        return convertToResponse(savedGateway);
    }

    /**
     * Get all gateways in organisation with pagination
     */
    public PageResponse<GatewayResponse> getAllGateways(String orgId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<GatewayEntity> gatewayPage = gatewayRepository.findByOrgId(orgId, pageable);

        List<GatewayResponse> gateways = gatewayPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return convertToPageResponse(gatewayPage, page, gateways);
    }

    /**
     * Get gateway by ID
     */
    public Optional<GatewayResponse> getGatewayById(String orgId, String gatewayId) {
        Optional<GatewayEntity> gateway = gatewayRepository.findById(gatewayId);
        if (gateway.isPresent() && gateway.get().getOrgId().equals(orgId)) {
            return Optional.of(convertToResponse(gateway.get()));
        }
        return Optional.empty();
    }

    /**
     * Update gateway
     */
    public Optional<GatewayResponse> updateGateway(String orgId, String gatewayId, UpdateGatewayRequest request, String updatedBy) {
        Optional<GatewayEntity> existingGateway = gatewayRepository.findById(gatewayId);
        
        if (existingGateway.isEmpty() || !existingGateway.get().getOrgId().equals(orgId)) {
            return Optional.empty();
        }

        GatewayEntity gateway = existingGateway.get();

        // Update fields if provided
        if (request.getName() != null) {
            // Check if new name conflicts with existing gateways in the same organisation (excluding current gateway)
            if (gatewayRepository.findByOrgId(orgId).stream()
                    .anyMatch(g -> g.getName().equals(request.getName()) && !g.getId().equals(gatewayId))) {
                throw new BadRequestException("Gateway with name '" + request.getName() + "' already exists in this organisation");
            }
            gateway.setName(request.getName());
        }

        if (request.getDescription() != null) {
            gateway.setDescription(request.getDescription());
        }

        if (request.getUrl() != null) {
            gateway.setUrl(request.getUrl());
        }

        GatewayEntity updatedGateway = gatewayRepository.save(gateway);
        return Optional.of(convertToResponse(updatedGateway));
    }

    /**
     * Delete gateway
     */
    public boolean deleteGateway(String orgId, String gatewayId) {
        Optional<GatewayEntity> gateway = gatewayRepository.findById(gatewayId);
        
        if (gateway.isEmpty() || !gateway.get().getOrgId().equals(orgId)) {
            return false;
        }

        gatewayRepository.deleteById(gatewayId);
        return true;
    }

    /**
     * Delete all gateways for an organisation
     */
    public boolean deleteAllGatewaysForOrganisation(String orgId) {
        List<GatewayEntity> gateways = gatewayRepository.findByOrgId(orgId);
        if (gateways.isEmpty()) {
            return false;
        }

        // Delete all gateways for the organisation
        gatewayRepository.deleteAll(gateways);
        return true;
    }

    /**
     * Validate that gateway exists and belongs to the organisation
     */
    public boolean validateGatewayInOrganisation(String orgId, String gatewayId) {
        Optional<GatewayEntity> gateway = gatewayRepository.findById(gatewayId);
        return gateway.isPresent() && gateway.get().getOrgId().equals(orgId);
    }

    /**
     * Get all gateways in organisation (for internal use)
     */
    public List<GatewayEntity> getAllGatewaysInOrganisation(String orgId) {
        return gatewayRepository.findByOrgId(orgId);
    }

    /**
     * Get gateway by ID (for internal use)
     */
    public Optional<GatewayEntity> getGatewayEntityById(String gatewayId) {
        return gatewayRepository.findById(gatewayId);
    }

    /**
     * Convert GatewayEntity to GatewayResponse
     */
    private GatewayResponse convertToResponse(GatewayEntity gateway) {
        return GatewayResponse.builder()
                .id(gateway.getId())
                .name(gateway.getName())
                .description(gateway.getDescription())
                .url(gateway.getUrl())
                .orgId(gateway.getOrgId())
                .createdBy(gateway.getCreatedBy())
                .build();
    }

    /**
     * Convert Page to PageResponse
     */
    private PageResponse<GatewayResponse> convertToPageResponse(Page<GatewayEntity> page, int pageNumber, List<GatewayResponse> content) {
        return PageResponse.<GatewayResponse>builder()
                .content(content)
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageNumber(pageNumber)
                .pageSize(page.getSize())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}
