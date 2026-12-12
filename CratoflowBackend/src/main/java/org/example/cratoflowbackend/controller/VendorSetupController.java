package org.example.cratoflowbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.cratoflowbackend.dto.request.VendorSetupRequest;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.service.VendorSetupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/vendor/setup")
@RequiredArgsConstructor
public class VendorSetupController {

    private final VendorSetupService vendorSetupService;

    @GetMapping
    public Mono<ResponseEntity<VendorSetup>> getSetup() {

        return vendorSetupService.getSetup()
                .map(ResponseEntity::ok);
    }

    @PutMapping
    public Mono<ResponseEntity<VendorSetup>> updateSetup(
            @Valid @RequestBody VendorSetupRequest request
    ) {

        return vendorSetupService.updateSetup(request)
                .map(ResponseEntity::ok);
    }
}
