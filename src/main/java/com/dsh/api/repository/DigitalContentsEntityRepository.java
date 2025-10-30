package com.dsh.api.repository;

import com.dsh.api.entity.ContentsEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DigitalContentsEntityRepository extends MongoRepository<ContentsEntity, String> {

    List<ContentsEntity> findByOrgId(String orgId);
    
    Optional<ContentsEntity> findByName(String name);
    
    boolean existsByName(String name);
    
    List<ContentsEntity> findByOrgIdAndNameContainingIgnoreCase(String orgId, String name);
    
    // Pagination methods
    Page<ContentsEntity> findByOrgId(String orgId, Pageable pageable);
} 