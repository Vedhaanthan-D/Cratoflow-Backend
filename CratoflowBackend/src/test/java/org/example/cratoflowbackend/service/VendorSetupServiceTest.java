package org.example.cratoflowbackend.service;

import static org.junit.jupiter.api.Assertions.*;

import org.example.cratoflowbackend.constant.VendorSetupConstants;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.enums.IdCreationType;
import org.example.cratoflowbackend.repository.VendorSetupRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

class VendorSetupServiceTest {

    private VendorSetupRepository vendorSetupRepository;

    private VendorSetupService vendorSetupService;

    @BeforeEach
    void setUp() {

        vendorSetupRepository =
                mock(VendorSetupRepository.class);

        vendorSetupService =
                new VendorSetupService(vendorSetupRepository);
    }

    @Test
    void testGetVendorSetup() {

        VendorSetup setup = new VendorSetup();

        setup.setId(VendorSetupConstants.SETUP_ID);

        setup.setIdCreationType(IdCreationType.ACCOUNTING_SYSTEM);

        setup.setIsSendForApproval(true);

        setup.setIsAddressMandatory(false);

        when(vendorSetupRepository.findById(
                VendorSetupConstants.SETUP_ID
        )).thenReturn(Mono.just(setup));

        StepVerifier.create(vendorSetupService.getSetup())

                .assertNext(result -> {

                    assertEquals(
                            IdCreationType.ACCOUNTING_SYSTEM,
                            result.getIdCreationType()
                    );

                    assertTrue(result.getIsSendForApproval());

                    assertFalse(result.getIsAddressMandatory());
                })

                .verifyComplete();

        verify(vendorSetupRepository, times(1))
                .findById(VendorSetupConstants.SETUP_ID);

        verify(vendorSetupRepository, never())
                .insert(any(VendorSetup.class));
    }
}