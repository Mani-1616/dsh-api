package com.dsh.api.repository;

import com.dsh.api.entity.GroupsEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface GroupsEntityRepository extends MongoRepository<GroupsEntity, String> {

    List<GroupsEntity> findByName(String name);
    
    List<GroupsEntity> findByOrgId(String orgId);
    
    List<GroupsEntity> findByDefaultGroup(boolean defaultGroup);
    
    List<GroupsEntity> findByOrgIdAndDefaultGroup(String orgId, boolean defaultGroup);
    
    boolean existsByName(String name);
    
    Optional<GroupsEntity> findByOrgIdAndName(String orgId, String name);
    
    boolean existsByOrgIdAndName(String orgId, String name);
    
    Page<GroupsEntity> findByOrgId(String orgId, Pageable pageable);
    
    Page<GroupsEntity> findByOrgIdAndDefaultGroup(String orgId, boolean defaultGroup, Pageable pageable);
} 