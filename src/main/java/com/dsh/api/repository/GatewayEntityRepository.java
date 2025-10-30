package com.dsh.api.repository;

import com.dsh.api.entity.GatewayEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface GatewayEntityRepository extends MongoRepository<GatewayEntity, String> {

    List<GatewayEntity> findByOrgId(String orgId);
    
    Optional<GatewayEntity> findByName(String name);
    
    boolean existsByName(String name);
    
    List<GatewayEntity> findByOrgIdAndNameContainingIgnoreCase(String orgId, String name);
    
    // Pagination methods
    Page<GatewayEntity> findByOrgId(String orgId, Pageable pageable);
} 