package org.example.cratoflowbackend.controller;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.dto.request.VendorFilterRequest;
import org.example.cratoflowbackend.dto.response.VendorResponse;
import org.example.cratoflowbackend.dto.response.VendorPageResponse;
import org.example.cratoflowbackend.service.VendorService;
import org.example.cratoflowbackend.service.VendorListingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.http.MediaType;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.*;

@WebFluxTest(VendorController.class)
class VendorControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private VendorService vendorService;

    @MockitoBean
    private VendorListingService vendorListingService;

    private VendorResponse createResponse() {
        var response = new VendorResponse();
        response.setId("V00001");
        response.setVendorName("ABC Company");
        return response;
    }

    private String createRequestBody() {
        return """
                {
                    "vendorName": "ABC Company",
                    "vendorType": "Vendor",
                    "currencyCode": "INR",
                    "codingMethod": "Line_item",
                    "isEligible1099": false,
                    "netTerm": "NET_30",
                    "paymentMode": "COD",
                    "firstName": "Arun",
                    "lastName": "Kumar",
                    "emailID": "abc@example.com",
                    "phoneNumber": "9876543210",
                    "address": {
                        "addressLine1": "101 Main Street",
                        "country": "IN",
                        "state": "TN",
                        "city": "Erode",
                        "zipCode": "638001"
                    },
                    "remitToInfos": [
                        {
                            "remitName": "Main Branch",
                            "businessUnits": ["FINANCE"],
                            "sameAsLegalAddress": true
                        }
                    ],
                    "bankDetails": []
                }
                """;
    }

    @Test
    void testCreateVendor() {

        when(vendorService.createVendor(
                any(VendorRequest.class), eq("Admin")))
                .thenReturn(Mono.just(createResponse()));

        webTestClient.post()
                .uri("/vendor/createvendor")
                .header("updatedBy", "Admin")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createRequestBody())
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("V00001");
    }

    @Test
    void testUpdateVendor() {

        var response = createResponse();
        response.setVendorName("ABC Updated Company");

        when(vendorService.updateVendor(
                eq("V00001"),
                any(VendorRequest.class),
                eq("Admin")))
                .thenReturn(Mono.just(response));

        webTestClient.put()
                .uri("/vendor/updatevendor/V00001")
                .header("updatedBy", "Admin")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createRequestBody().replace(
                        "ABC Company", "ABC Updated Company"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.vendorName")
                .isEqualTo("ABC Updated Company");
    }

    @Test
    void testGetAllVendors() {

        when(vendorService.getAll())
                .thenReturn(Flux.just(createResponse()));

        webTestClient.get()
                .uri("/vendor/getall")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].vendorName")
                .isEqualTo("ABC Company");
    }

    @Test
    void testGetVendorsByCurrency() {

        when(vendorService.getVendorsByCurrency("INR"))
                .thenReturn(Flux.just(createResponse()));

        webTestClient.get()
                .uri("/vendor/currency?code=INR")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].vendorName")
                .isEqualTo("ABC Company");
    }

    @Test
    void testGetVendorList() {

        when(vendorListingService.getVendors(
                eq(1), eq(25),
                any(VendorFilterRequest.class)))
                .thenReturn(Mono.just(new VendorPageResponse()));

        webTestClient.get()
                .uri("/vendor/vendorlist?page=1&count=25&vendorStatus=ACTIVE&netTerm=NET_30")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").exists();

        verify(vendorListingService).getVendors(
                eq(1), eq(25),
                argThat(filter ->
                        filter.getVendorStatus().contains("ACTIVE")
                                && filter.getNetTerm().contains("NET_30"))
        );
    }

    @Test
    void testApproveVendor() {

        when(vendorService.approveVendor(
                "V00001", "Admin@cratoflow"))
                .thenReturn(Mono.just(createResponse()));

        webTestClient.patch()
                .uri("/vendor/V00001/approve")
                .header("approverId", "Admin@cratoflow")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("V00001");
    }
}