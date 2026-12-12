package org.example.cratoflowbackend.service;

import org.bson.Document;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.dto.response.VendorResponse;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.enums.IdCreationType;
import org.example.cratoflowbackend.enums.VendorStatus;
import org.example.cratoflowbackend.helper.*;
import org.example.cratoflowbackend.mapper.VendorMapper;
import org.example.cratoflowbackend.repository.VendorRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VendorServiceTest {

    @Mock
    private VendorRepository vendorRepository;

    @Mock
    private VendorMapper vendorMapper;

    @Mock
    private VendorValidationService vendorValidationService;

    @Mock
    private VendorIdHelper vendorIdHelper;

    @Mock
    private AddressHelper addressHelper;

    @Mock
    private BankAssociationHelper bankAssociationHelper;

    @Mock
    private VendorStatusHelper vendorStatusHelper;

    @Mock
    private UpdatedInfoHelper updatedInfoHelper;

    @Mock
    private VendorAuditEventService vendorAuditEventService;

    @Mock
    private VendorSnapshotService vendorSnapshotService;

    @Mock
    private VendorSetupService vendorSetupService;

    @Mock
    private VendorIdResolverService vendorIdResolverService;

    @Mock
    private VendorApprovalHelper vendorApprovalHelper;

    @InjectMocks
    private VendorService vendorService;


    @Test
    void testGetAllVendors() {

        var vendor = new Vendor();
        vendor.setVendorName("ABC Company");

        var response = new VendorResponse();
        response.setVendorName("ABC Company");

        when(vendorRepository.findAll())
                .thenReturn(Flux.just(vendor));

        when(vendorMapper.toResponse(vendor))
                .thenReturn(response);

        StepVerifier.create(vendorService.getAll())
                .expectNext(response)
                .verifyComplete();
    }


    @Test
    void testCreateVendor() {

        var setup = new VendorSetup();
        setup.setIdCreationType(IdCreationType.CRATOFLOW);
        setup.setIsSendForApproval(false);
        setup.setIsAddressMandatory(false);

        var request = new VendorRequest();
        request.setVendorName("ABC Company");

        var vendor = new Vendor();
        vendor.setVendorName("ABC Company");

        var response = new VendorResponse();
        response.setId("V00001");
        response.setVendorName("ABC Company");

        when(vendorSetupService.getSetup())
                .thenReturn(Mono.just(setup));

        when(vendorValidationService.validateCreate(
                request, setup))
                .thenReturn(Mono.empty());

        when(vendorIdResolverService.resolveVendorId(
                request, setup))
                .thenReturn(Mono.just("V00001"));

        when(vendorIdHelper.generateRemitToIds(
                request, "V00001"))
                .thenReturn(Collections.emptyList());

        when(vendorIdHelper.generateBankDetailIds(
                request, "V00001"))
                .thenReturn(Collections.emptyList());

        when(vendorMapper.toEntity(request))
                .thenReturn(vendor);

        when(vendorRepository.insert(vendor))
                .thenReturn(Mono.just(vendor));

        when(vendorAuditEventService.publishCreateEvent(
                vendor, "Admin"))
                .thenReturn(Mono.just("message-001"));

        when(vendorMapper.toResponse(vendor))
                .thenReturn(response);

        StepVerifier.create(
                        vendorService.createVendor(
                                request, "Admin"
                        )
                )
                .expectNext(response)
                .verifyComplete();

        assertEquals("V00001", vendor.getId());

        verify(vendorApprovalHelper)
                .applyApproval(vendor, request, setup);
    }


    @Test
    void testUpdateVendor() {

        var setup = new VendorSetup();
        setup.setIdCreationType(IdCreationType.CRATOFLOW);
        setup.setIsSendForApproval(true);
        setup.setIsAddressMandatory(false);

        var request = new VendorRequest();
        request.setVendorName("ABC Updated Company");

        var existingVendor = new Vendor();
        existingVendor.setId("V00001");
        existingVendor.setVendorName("ABC Company");
        existingVendor.setVendorStatus(
                VendorStatus.AWAITING_APPROVAL
        );
        existingVendor.setApproverId("USR001");

        var updatedVendor = new Vendor();
        updatedVendor.setId("V00001");
        updatedVendor.setVendorName("ABC Updated Company");

        var response = new VendorResponse();
        response.setId("V00001");
        response.setVendorName("ABC Updated Company");

        var before = new Document(
                "vendorName", "ABC Company"
        );

        when(vendorRepository.findById("V00001"))
                .thenReturn(Mono.just(existingVendor));

        when(vendorSnapshotService.createSnapshot(
                existingVendor))
                .thenReturn(before);

        when(vendorSetupService.getSetup())
                .thenReturn(Mono.just(setup));

        when(vendorValidationService.validateUpdate(
                "V00001", request, setup))
                .thenReturn(Mono.empty());

        when(vendorIdHelper.generateRemitToIdsForUpdate(
                request, existingVendor))
                .thenReturn(Collections.emptyList());

        when(vendorIdHelper.generateBankDetailIdsForUpdate(
                request, existingVendor))
                .thenReturn(Collections.emptyList());

        when(vendorMapper.updateEntity(
                request, existingVendor))
                .thenReturn(updatedVendor);

        when(vendorRepository.save(updatedVendor))
                .thenReturn(Mono.just(updatedVendor));

        when(vendorAuditEventService.publishUpdateEvent(
                updatedVendor, before, "Admin"))
                .thenReturn(Mono.just("message-002"));

        when(vendorMapper.toResponse(updatedVendor))
                .thenReturn(response);

        StepVerifier.create(
                        vendorService.updateVendor(
                                "V00001", request, "Admin"
                        )
                )
                .expectNext(response)
                .verifyComplete();

        assertEquals(
                "V00001",
                updatedVendor.getId()
        );

        assertEquals(
                VendorStatus.AWAITING_APPROVAL,
                updatedVendor.getVendorStatus()
        );

        assertEquals(
                "USR001",
                updatedVendor.getApproverId()
        );

        verifyNoInteractions(vendorIdResolverService);

        verifyNoInteractions(vendorApprovalHelper);
    }
}