package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.dto.request.VendorFilterRequest;
import org.example.cratoflowbackend.dto.response.VendorListResponse;
import org.example.cratoflowbackend.dto.response.VendorPageResponse;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.helper.VendorFilterHelper;
import org.example.cratoflowbackend.service.VendorListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class VendorListingServiceTest {

    private ReactiveMongoTemplate reactiveMongoTemplate;

    private VendorListingService vendorListingService;

    @BeforeEach
    void setUp() {

        reactiveMongoTemplate =
                mock(ReactiveMongoTemplate.class);

        vendorListingService = new VendorListingService(
                reactiveMongoTemplate,
                new VendorFilterHelper()
        );
    }

    @Test
    void testNetTermFilter() {

        VendorFilterRequest filter = new VendorFilterRequest();

        filter.setNetTerm(List.of("NET_30"));

        VendorListResponse vendor = new VendorListResponse();

        vendor.setVendorId("V00001");
        vendor.setVendorName("ABC Company");
        vendor.setNetTerm("NET_30");

        VendorPageResponse response = new VendorPageResponse(
                1,
                List.of(vendor)
        );

        when(reactiveMongoTemplate.aggregate(
                any(Aggregation.class),
                eq(Vendor.class),
                eq(VendorPageResponse.class)
        )).thenReturn(Flux.just(response));

        StepVerifier.create(
                        vendorListingService.getVendors(1, 25, filter)
                )
                .assertNext(result -> {

                    assertEquals(1L, result.getTotalCount());

                    assertEquals(1, result.getList().size());

                    assertEquals(
                            "NET_30",
                            result.getList().getFirst().getNetTerm()
                    );
                })
                .verifyComplete();

        verify(reactiveMongoTemplate, times(1))
                .aggregate(
                        any(Aggregation.class),
                        eq(Vendor.class),
                        eq(VendorPageResponse.class)
                );
    }
}