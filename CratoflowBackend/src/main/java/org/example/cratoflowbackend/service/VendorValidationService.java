package org.example.cratoflowbackend.service;

import org.example.cratoflowbackend.constant.ErrorConstants;
import lombok.RequiredArgsConstructor;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.exception.DuplicateEmailException;
import org.example.cratoflowbackend.helper.VendorAddressValidationHelper;
import org.example.cratoflowbackend.helper.VendorApprovalHelper;
import org.example.cratoflowbackend.repository.VendorRepository;
import org.example.cratoflowbackend.validation.VendorValidator;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class VendorValidationService {

    private final VendorValidator vendorValidator;
    private final VendorRepository vendorRepository;
    private final VendorAddressValidationHelper vendorAddressValidationHelper;
    private final VendorApprovalHelper vendorApprovalHelper;

    public Mono<Void> validateCreate(
            VendorRequest request,
            VendorSetup setup
    ) {

        return Mono.fromRunnable(() -> {

            vendorAddressValidationHelper.validateAddress(
                    request, setup
            );

            vendorApprovalHelper.validateApproval(
                    request, setup
            );

        }).then(Mono.defer(() -> validate(request)));
    }

    public Mono<Void> validate(VendorRequest request) {

        return Mono.fromRunnable(() ->
                vendorValidator.validate(request)
        ).then(Mono.defer(() ->
                validateDuplicateEmail(request)
        ));
    }

    private Mono<Void> validateDuplicateEmail(
            VendorRequest request) {

        String email = request.getEmailID();

        if (!StringUtils.hasText(email)) {
            return Mono.empty();
        }

        return vendorRepository.existsByEmailID(email)
                .flatMap(exists -> {

                    if (exists) {
                        return Mono.error(
                                new DuplicateEmailException(
                                        ErrorConstants.DUPLICATE_EMAIL
                                )
                        );
                    }

                    return Mono.empty();
                });
    }


    private Mono<Void> validateDuplicateEmailForUpdate(
            String vendorId,
            VendorRequest request) {

        String email = request.getEmailID();

        if (!StringUtils.hasText(email)) {
            return Mono.empty();
        }

        return vendorRepository
                .existsByEmailIDAndIdNot(
                        email, vendorId
                )
                .flatMap(exists -> {

                    if (exists) {
                        return Mono.error(
                                new DuplicateEmailException(
                                        ErrorConstants.DUPLICATE_EMAIL
                                )
                        );
                    }

                    return Mono.empty();
                });
    }

    public Mono<Void> validateUpdate(
            String vendorId,
            VendorRequest request,
            VendorSetup setup
    ) {

        return Mono.fromRunnable(() -> {

            vendorAddressValidationHelper.validateAddress(
                    request, setup
            );

            vendorValidator.validate(request);

        }).then(Mono.defer(() ->
                validateDuplicateEmailForUpdate(
                        vendorId, request
                )
        ));
    }
}