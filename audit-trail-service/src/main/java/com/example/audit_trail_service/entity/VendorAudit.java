package com.example.audit_trail_service.entity;

import com.example.audit_trail_service.enums.AuditAction;
import com.example.audit_trail_service.enums.VendorStatus;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.bson.Document;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@org.springframework.data.mongodb.core.mapping.Document(
        collection = "vendorAuditTrail"
)
public class VendorAudit {

    @Id
    private String id;

    private Instant createdOn;

    private AuditAction auditAction;

    private String userName;

    @Indexed
    private String objectId;

    private String description;

    private VendorStatus vendorStatus;

    private Instant timestamp;

    private Document newValue;

    private Document oldValue;
}
