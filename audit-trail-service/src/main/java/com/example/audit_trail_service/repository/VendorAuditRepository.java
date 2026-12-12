package com.example.audit_trail_service.repository;

import com.example.audit_trail_service.entity.VendorAudit;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface VendorAuditRepository extends ReactiveMongoRepository<VendorAudit,String> {
}
