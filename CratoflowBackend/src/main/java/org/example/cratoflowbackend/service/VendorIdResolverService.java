package org.example.cratoflowbackend.service;

import lombok.RequiredArgsConstructor;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.enums.IdCreationType;
import org.example.cratoflowbackend.exception.VendorValidationException;
import org.example.cratoflowbackend.repository.VendorRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class VendorIdResolverService {

    private final VendorIdGeneratorService vendorIdGeneratorService;

    private final VendorRepository vendorRepository;

    public Mono<String> resolveVendorId(
            VendorRequest request,
            VendorSetup setup
    ) {

        if (IdCreationType.CRATOFLOW.equals(
                setup.getIdCreationType()
        )) {

            return vendorIdGeneratorService.generateVendorId();
        }

        if (IdCreationType.ACCOUNTING_SYSTEM.equals(
                setup.getIdCreationType()
        )) {

            return validateManualVendorId(request.getVendorId());
        }

        return Mono.error(
                new VendorValidationException(
                        "Invalid vendor ID creation configuration"
                )
        );
    }

    private Mono<String> validateManualVendorId(String vendorId) {

        if (!StringUtils.hasText(vendorId)) {

            return Mono.error(
                    new VendorValidationException(
                            "Vendor ID is mandatory in Accounting System mode"
                    )
            );
        }

        String id = vendorId.trim();

        return vendorRepository.existsById(id)
                .flatMap(exists -> {

                    if (exists) {

                        return Mono.error(
                                new VendorValidationException(
                                        "Vendor ID already exists: " + id
                                )
                        );
                    }

                    return Mono.just(id);
                });
    }
}
