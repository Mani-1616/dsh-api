package com.dsh.api.repository;

import com.dsh.api.entity.OrgUserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface OrgUserEntityRepository extends MongoRepository<OrgUserEntity, String> {

    List<OrgUserEntity> findByUserId(String userId);

    List<OrgUserEntity> findByOrgId(String orgId);

    Optional<OrgUserEntity> findByUserIdAndOrgId(String userId, String orgId);

    boolean existsByUserIdAndOrgId(String userId, String orgId);

    void deleteByUserIdAndOrgId(String userId, String orgId);
    
    Optional<OrgUserEntity> findByOrgIdAndUserId(String orgId, String userId);
    
    Page<OrgUserEntity> findByOrgId(String orgId, Pageable pageable);
} 