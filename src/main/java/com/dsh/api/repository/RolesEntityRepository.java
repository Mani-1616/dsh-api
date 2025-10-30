package com.dsh.api.repository;

import com.dsh.api.entity.RolesEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RolesEntityRepository extends MongoRepository<RolesEntity, String> {

    Optional<RolesEntity> findByName(String roleName);
    
    List<RolesEntity> findByOrgId(String orgId);
    
    List<RolesEntity> findByIsCustomRole(boolean isCustomRole);
    
    List<RolesEntity> findByOrgIdAndIsCustomRole(String orgId, boolean isCustomRole);
    
    boolean existsByName(String roleName);
    
    Optional<RolesEntity> findByOrgIdAndName(String orgId, String name);
    
    boolean existsByOrgIdAndName(String orgId, String name);
    
    Page<RolesEntity> findByOrgId(String orgId, Pageable pageable);
    
    Page<RolesEntity> findByOrgIdAndIsCustomRole(String orgId, boolean isCustomRole, Pageable pageable);
} 