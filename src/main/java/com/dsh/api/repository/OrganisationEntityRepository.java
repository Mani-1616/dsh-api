package com.dsh.api.repository;

import com.dsh.api.entity.OrganisationEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OrganisationEntityRepository extends MongoRepository<OrganisationEntity, String> {

    Optional<OrganisationEntity> findByName(String name);
    
    boolean existsByName(String name);
} 