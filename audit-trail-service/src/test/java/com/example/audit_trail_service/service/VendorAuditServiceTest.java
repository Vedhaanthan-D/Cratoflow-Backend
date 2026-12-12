package com.example.audit_trail_service.service;

import com.example.audit_trail_service.dto.event.AuditEvent;
import com.example.audit_trail_service.entity.VendorAudit;
import com.example.audit_trail_service.repository.VendorAuditRepository;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VendorAuditServiceTest {

    @Mock
    private VendorAuditRepository vendorAuditRepository;

    @InjectMocks
    private VendorAuditService vendorAuditService;

    @Test
    void testSaveCreateAudit() {

        var event = new AuditEvent();

        event.setEventId("event-001");
        event.setObjectId("V00001");
        event.setAction("CREATED");
        event.setUserName("Admin");
        event.setCurrentStatus("ACTIVE");
        event.setDescription("Vendor Created");
        event.setTimestamp(Instant.now());

        event.setNewValue(
                new Document("vendorName", "ABC Company")
        );

        when(vendorAuditRepository.insert(any(VendorAudit.class)))
                .thenAnswer(invocation ->
                        Mono.just(invocation.getArgument(0)));

        StepVerifier.create(vendorAuditService.saveAudit(event))
                .assertNext(audit -> {
                    assertEquals("V00001", audit.getObjectId());
                    assertNull(audit.getOldValue());
                    assertEquals(
                            "ABC Company",
                            audit.getNewValue().getString("vendorName")
                    );
                })
                .verifyComplete();
    }

    @Test
    void testSaveUpdateAudit() {

        var event = new AuditEvent();

        event.setEventId("event-002");
        event.setObjectId("V00001");
        event.setAction("UPDATED");
        event.setUserName("Admin");
        event.setCurrentStatus("ACTIVE");
        event.setDescription("Vendor Updated");
        event.setTimestamp(Instant.now());

        event.setOldValue(
                new Document("vendorName", "ABC Company")
        );

        event.setNewValue(
                new Document("vendorName", "ABC Updated Company")
        );

        when(vendorAuditRepository.insert(any(VendorAudit.class)))
                .thenAnswer(invocation ->
                        Mono.just(invocation.getArgument(0)));

        StepVerifier.create(vendorAuditService.saveAudit(event))
                .assertNext(audit -> {
                    assertEquals("V00001", audit.getObjectId());

                    assertEquals(
                            "ABC Company",
                            audit.getOldValue().getString("vendorName")
                    );

                    assertEquals(
                            "ABC Updated Company",
                            audit.getNewValue().getString("vendorName")
                    );
                })
                .verifyComplete();
    }
}