package com.example.audit_trail_service.service;


import com.example.audit_trail_service.dto.event.AuditEvent;
import com.example.audit_trail_service.entity.VendorAudit;
import com.example.audit_trail_service.enums.AuditAction;
import com.example.audit_trail_service.enums.VendorStatus;
import com.example.audit_trail_service.repository.VendorAuditRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class VendorAuditService {

    private final VendorAuditRepository vendorAuditRepository;

    public Mono<VendorAudit> saveAudit(AuditEvent event) {

        return Mono.defer(() -> {

            VendorAudit audit = new VendorAudit();

            audit.setId(event.getEventId());

            audit.setObjectId(event.getObjectId());

            audit.setAuditAction(
                    AuditAction.valueOf(event.getAction())
            );

            audit.setUserName(event.getUserName());

            audit.setDescription(event.getDescription());

            audit.setVendorStatus(
                    VendorStatus.valueOf(
                            event.getCurrentStatus()
                    )
            );

            audit.setTimestamp(event.getTimestamp());

            audit.setCreatedOn(Instant.now());

            audit.setNewValue(event.getNewValue());

            audit.setOldValue(event.getOldValue());

            return vendorAuditRepository.insert(audit)

                    .doOnNext(saved ->
                            log.info(
                                    "Audit saved | ObjectId: {} | AuditAction: {}",
                                    saved.getObjectId(),
                                    saved.getAuditAction()
                            )
                    )

                    .onErrorResume(DuplicateKeyException.class, ex -> {

                        log.warn(
                                "Duplicate audit event: {}",
                                event.getEventId()
                        );

                        return vendorAuditRepository
                                .findById(event.getEventId())
                                .switchIfEmpty(Mono.error(ex));
                    })

                    .doOnError(ex ->
                            log.error(
                                    "Audit save failed: {}",
                                    event.getEventId(), ex
                            )
                    );
        });
    }
}
