package org.example.cratoflowbackend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.example.cratoflowbackend.annotation.LogExecution;
import org.example.cratoflowbackend.constant.ErrorConstants;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.dto.response.VendorResponse;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.enums.VendorStatus;
import org.example.cratoflowbackend.exception.VendorNotFoundException;
import org.example.cratoflowbackend.exception.VendorValidationException;
import org.example.cratoflowbackend.helper.*;
import org.example.cratoflowbackend.mapper.VendorMapper;
import org.example.cratoflowbackend.repository.VendorRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class VendorService {

    private final VendorRepository vendorRepository;

    private final VendorValidationService vendorValidationService;
    private final VendorSnapshotService vendorSnapshotService;
    private final VendorAuditEventService vendorAuditEventService;

    private final VendorMapper vendorMapper;

    private final AddressHelper addressHelper;
    private final BankAssociationHelper bankAssociationHelper;
    private final VendorIdHelper vendorIdHelper;
    private final UpdatedInfoHelper updatedInfoHelper;
    private final VendorStatusHelper vendorStatusHelper;

    private final VendorSetupService vendorSetupService;
    private final VendorIdResolverService vendorIdResolverService;
    private final VendorApprovalHelper vendorApprovalHelper;


    @LogExecution("Create Vendor")
    public Mono<VendorResponse> createVendor(
            VendorRequest request,
            String updatedBy
    ) {

        return vendorSetupService.getSetup()

                .flatMap(setup ->

                        vendorValidationService
                                .validateCreate(request, setup)

                                .doOnSuccess(unused ->
                                        log.info("Vendor validation completed"))

                                .then(Mono.defer(() ->
                                        vendorIdResolverService
                                                .resolveVendorId(request, setup)
                                ))

                                .map(vendorId -> {

                                    var remitToInfos =
                                            vendorIdHelper.generateRemitToIds(
                                                    request, vendorId
                                            );

                                    var bankDetails =
                                            vendorIdHelper.generateBankDetailIds(
                                                    request, vendorId
                                            );

                                    log.info("Vendor ID resolved: {}", vendorId);

                                    request.setRemitToInfos(remitToInfos);

                                    request.setBankDetails(bankDetails);

                                    addressHelper.applyLegalAddresses(request);

                                    bankAssociationHelper
                                            .associateRemitToBank(request);

                                    Vendor vendor =
                                            vendorMapper.toEntity(request);

                                    vendor.setId(vendorId);

                                    vendorStatusHelper
                                            .applyDefaultStatus(vendor);

                                    vendorApprovalHelper.applyApproval(
                                            vendor, request, setup
                                    );

                                    updatedInfoHelper.initializeUpdatedInfo(
                                            vendor, updatedBy
                                    );

                                    return vendor;
                                })
                )

                .flatMap(vendor ->
                        vendorRepository.insert(vendor)

                                .onErrorResume(
                                        DuplicateKeyException.class,
                                        ex -> Mono.error(
                                                new VendorValidationException(
                                                        ErrorConstants.DUPLICATE_UNIQUE_VALUE
                                                )
                                        )
                                )
                )

                .doOnNext(savedVendor ->
                        log.info(
                                "Vendor created successfully: {}",
                                savedVendor.getId()
                        )
                )

                .flatMap(savedVendor ->
                        vendorAuditEventService
                                .publishCreateEvent(savedVendor, updatedBy)
                                .thenReturn(savedVendor)
                )

                .map(vendorMapper::toResponse)

                .doOnSubscribe(sub ->
                        log.info("Vendor creation started"));
    }


    @LogExecution("Update Vendor")
    public Mono<VendorResponse> updateVendor(
            String vendorId,
            VendorRequest request,
            String updatedBy) {

        return vendorRepository.findById(vendorId)

                .switchIfEmpty(Mono.error(
                        new VendorNotFoundException(
                                ErrorConstants.VENDOR_NOT_FOUND
                                        + vendorId
                        )
                ))

                .flatMap(existingVendor -> {

                    Document before =
                            vendorSnapshotService.createSnapshot(
                                    existingVendor
                            );

                    var existingStatus = existingVendor.getVendorStatus();

                    String existingApproverId = existingVendor.getApproverId();

                    return vendorSetupService.getSetup()

                            .flatMap(setup ->
                                    vendorValidationService.validateUpdate(
                                            vendorId,
                                            request,
                                            setup
                                    )
                            )

                            .then(Mono.fromSupplier(() -> {

                                request.setRemitToInfos(
                                        vendorIdHelper
                                                .generateRemitToIdsForUpdate(
                                                        request,
                                                        existingVendor
                                                )
                                );

                                request.setBankDetails(
                                        vendorIdHelper
                                                .generateBankDetailIdsForUpdate(
                                                        request,
                                                        existingVendor
                                                )
                                );

                                addressHelper.applyLegalAddresses(request);

                                bankAssociationHelper
                                        .associateRemitToBank(request);

                                vendorStatusHelper
                                        .preserveExistingStatus(
                                                request,
                                                existingVendor
                                        );

                                Vendor vendor =
                                        vendorMapper.updateEntity(
                                                request,
                                                existingVendor
                                        );

                                vendor.setId(vendorId);

                                vendor.setVendorStatus(existingStatus);

                                vendor.setApproverId(existingApproverId);

                                updatedInfoHelper.updateModifiedInfo(
                                        vendor, updatedBy
                                );

                                return vendor;
                            }))

                            .flatMap(vendor ->
                                    vendorRepository.save(vendor)

                                            .onErrorMap(
                                                    DuplicateKeyException.class,
                                                    ex -> new VendorValidationException(
                                                            ErrorConstants.DUPLICATE_UNIQUE_VALUE
                                                    )
                                            )
                            )

                            .doOnNext(vendor ->
                                    log.info(
                                            "Vendor saved: {}",
                                            vendor.getId()
                                    )
                            )

                            .flatMap(vendor ->
                                    vendorAuditEventService
                                            .publishUpdateEvent(
                                                    vendor,
                                                    before,
                                                    updatedBy
                                            )
                                            .thenReturn(vendor)
                            );
                })

                .map(vendorMapper::toResponse);
    }


    @LogExecution("Retrieve All Vendors")
    public Flux<VendorResponse> getAll() {

        return vendorRepository.findAll()
                .map(vendorMapper::toResponse);
    }

    @LogExecution("Retrieve Vendors By Currency")
    public Flux<VendorResponse> getVendorsByCurrency(
            String code) {

        return vendorRepository.findByCurrencyCode(code)
                .map(vendorMapper::toResponse);
    }

    @LogExecution
    public Mono<VendorResponse> approveVendor(
            String vendorId,
            String approverId
    ) {

        return vendorRepository.findById(vendorId)

                .switchIfEmpty(Mono.error(
                        new VendorNotFoundException(
                                "Vendor not found: " + vendorId
                        )
                ))

                .flatMap(vendor -> {

                    if (vendor.getVendorStatus()
                            != VendorStatus.AWAITING_APPROVAL) {

                        return Mono.error(
                                new VendorValidationException(
                                        "Vendor is not awaiting approval"
                                )
                        );
                    }

                    if (approverId.isBlank()
                            || !approverId.equals(vendor.getApproverId())) {

                        return Mono.error(
                                new VendorValidationException(
                                        "Invalid approver ID"
                                )
                        );
                    }

                    Document before =
                            vendorSnapshotService.createSnapshot(vendor);

                    vendor.setVendorStatus(VendorStatus.ACTIVE);

                    updatedInfoHelper.updateModifiedInfo(
                            vendor, approverId
                    );

                    return vendorRepository.save(vendor)

                            .flatMap(savedVendor ->
                                    vendorAuditEventService
                                            .publishUpdateEvent(
                                                    savedVendor,
                                                    before,
                                                    approverId
                                            )
                                            .thenReturn(savedVendor)
                            )

                            .map(vendorMapper::toResponse);
                });
    }
}