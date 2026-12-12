package org.example.cratoflowbackend.service;

import lombok.RequiredArgsConstructor;
import org.example.cratoflowbackend.constant.VendorSetupConstants;
import org.example.cratoflowbackend.dto.request.VendorSetupRequest;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.enums.IdCreationType;
import org.example.cratoflowbackend.repository.VendorSetupRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class VendorSetupService {

    private final VendorSetupRepository vendorSetupRepository;

    public Mono<VendorSetup> getSetup() {

        return vendorSetupRepository
                .findById(VendorSetupConstants.SETUP_ID)
                .switchIfEmpty(
                        Mono.defer(this::createDefaultSetup)
                );
    }

    public Mono<VendorSetup> updateSetup(
            VendorSetupRequest request
    ) {

        return getSetup()
                .flatMap(setup -> {

                    setup.setIdCreationType(
                            request.getIdCreationType()
                    );

                    setup.setIsSendForApproval(
                            request.getIsSendForApproval()
                    );

                    setup.setIsAddressMandatory(
                            request.getIsAddressMandatory()
                    );

                    return vendorSetupRepository.save(setup);
                });
    }

    private Mono<VendorSetup> createDefaultSetup() {

        VendorSetup setup = new VendorSetup();

        setup.setId(VendorSetupConstants.SETUP_ID);

        setup.setIdCreationType(IdCreationType.CRATOFLOW);

        setup.setIsSendForApproval(false);

        setup.setIsAddressMandatory(true);

        return vendorSetupRepository.insert(setup)
                .onErrorResume(
                        org.springframework.dao.DuplicateKeyException.class,
                        ex -> vendorSetupRepository.findById(
                                VendorSetupConstants.SETUP_ID
                        )
                );
    }
}
