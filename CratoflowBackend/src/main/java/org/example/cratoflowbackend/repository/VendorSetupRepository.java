package org.example.cratoflowbackend.repository;

import org.example.cratoflowbackend.entity.VendorSetup;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface VendorSetupRepository extends ReactiveMongoRepository<VendorSetup,String>{
}
