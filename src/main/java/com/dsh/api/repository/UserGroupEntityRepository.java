package com.dsh.api.repository;

import com.dsh.api.entity.UserGroupEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserGroupEntityRepository extends MongoRepository<UserGroupEntity, String> {

    List<UserGroupEntity> findByUserId(String userId);

    List<UserGroupEntity> findByGroupId(String groupId);
    
    List<UserGroupEntity> findByOrgId(String orgId);
    
    Optional<UserGroupEntity> findByUserIdAndGroupId(String userId, String groupId);
    
    List<UserGroupEntity> findByUserIdAndOrgId(String userId, String orgId);
    
    boolean existsByUserIdAndGroupId(String userId, String groupId);
    
    void deleteByUserIdAndGroupId(String userId, String groupId);
    
    void deleteByGroupId(String groupId);
    
    void deleteByOrgId(String orgId);
    
    // Pagination methods
    Page<UserGroupEntity> findByGroupId(String groupId, Pageable pageable);
    
    Page<UserGroupEntity> findByOrgId(String orgId, Pageable pageable);
    
    // For finding users not in a specific group
    List<UserGroupEntity> findByOrgIdAndGroupIdNot(String orgId, String groupId);
} 