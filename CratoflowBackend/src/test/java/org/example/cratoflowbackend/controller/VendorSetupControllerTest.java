package org.example.cratoflowbackend.controller;

import org.example.cratoflowbackend.dto.request.VendorSetupRequest;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.enums.IdCreationType;
import org.example.cratoflowbackend.service.VendorSetupService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.http.MediaType;

import reactor.core.publisher.Mono;

import static org.mockito.Mockito.*;

@WebFluxTest(VendorSetupController.class)
class VendorSetupControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private VendorSetupService vendorSetupService;

    @Test
    void testGetSetup() {

        var setup = new VendorSetup();

        setup.setId("VENDOR_SETUP");
        setup.setIdCreationType(IdCreationType.CRATOFLOW);
        setup.setIsSendForApproval(false);
        setup.setIsAddressMandatory(true);

        when(vendorSetupService.getSetup())
                .thenReturn(Mono.just(setup));

        webTestClient.get()
                .uri("/vendor/setup")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.idCreationType")
                .isEqualTo("CRATOFLOW")
                .jsonPath("$.isSendForApproval")
                .isEqualTo(false)
                .jsonPath("$.isAddressMandatory")
                .isEqualTo(true);
    }

    @Test
    void testUpdateSetup() {

        var setup = new VendorSetup();

        setup.setId("VENDOR_SETUP");
        setup.setIdCreationType(IdCreationType.ACCOUNTING_SYSTEM);
        setup.setIsSendForApproval(true);
        setup.setIsAddressMandatory(false);

        when(vendorSetupService.updateSetup(
                any(VendorSetupRequest.class)
        )).thenReturn(Mono.just(setup));

        webTestClient.put()
                .uri("/vendor/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                            "idCreationType": "ACCOUNTING_SYSTEM",
                            "isSendForApproval": true,
                            "isAddressMandatory": false
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.idCreationType")
                .isEqualTo("ACCOUNTING_SYSTEM")
                .jsonPath("$.isSendForApproval")
                .isEqualTo(true)
                .jsonPath("$.isAddressMandatory")
                .isEqualTo(false);
    }


    @Test
    void testInvalidSetupRequest() {

        webTestClient.put()
                .uri("/vendor/setup")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{}")
                .exchange()
                .expectStatus().isBadRequest();

        verifyNoInteractions(vendorSetupService);
    }
}