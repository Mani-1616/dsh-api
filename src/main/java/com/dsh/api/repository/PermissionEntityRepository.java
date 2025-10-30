package com.dsh.api.repository;

import com.dsh.api.entity.PermissionsEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PermissionEntityRepository extends MongoRepository<PermissionsEntity, String> {

    Optional<PermissionsEntity> findByName(String permissionName);
}