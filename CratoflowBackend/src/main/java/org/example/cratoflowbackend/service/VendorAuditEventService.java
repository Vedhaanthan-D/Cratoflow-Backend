package org.example.cratoflowbackend.service;


import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.example.cratoflowbackend.annotation.LogExecution;
import org.example.cratoflowbackend.constant.AuditConstants;
import org.example.cratoflowbackend.dto.event.AuditEvent;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.publisher.AuditEventPublisher;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorAuditEventService {

    private final VendorSnapshotService vendorSnapshotService;
    private final AuditEventPublisher auditEventPublisher;

    @LogExecution("Publish Vendor Create Audit")
    public Mono<String> publishCreateEvent(
            Vendor vendor,
            String updatedBy) {

        return publishAuditEvent(
                vendor,
                null,
                updatedBy,
                AuditConstants.CREATED
        );
    }

    @LogExecution("Publish Vendor Update Audit")
    public Mono<String> publishUpdateEvent(
            Vendor vendor,
            Document oldValue,
            String updatedBy) {

        return publishAuditEvent(
                vendor,
                oldValue,
                updatedBy,
                AuditConstants.UPDATED
        );
    }

    private Mono<String> publishAuditEvent(
            Vendor vendor,
            Document oldValue,
            String updatedBy,
            String action) {

        AuditEvent event = new AuditEvent();

        event.setEventId(UUID.randomUUID().toString());

        event.setObjectId(vendor.getId());

        event.setAction(action);

        event.setUserName(updatedBy);

        event.setDescription(
                AuditConstants.CREATED.equals(action)
                        ? AuditConstants.VENDOR_CREATED_DESCRIPTION
                        : AuditConstants.VENDOR_UPDATED_DESCRIPTION
        );

        event.setCurrentStatus(
                vendor.getVendorStatus().name()
        );

        event.setTimestamp(Instant.now());

        event.setOldValue(oldValue);

        event.setNewValue(
                vendorSnapshotService.createSnapshot(vendor)
        );

        return auditEventPublisher.publish(event);
    }
}
