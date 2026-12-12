package org.example.cratoflowbackend.controller;

import org.example.cratoflowbackend.dto.request.VendorFilterRequest;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.dto.response.VendorPageResponse;
import org.example.cratoflowbackend.dto.response.VendorResponse;
import org.example.cratoflowbackend.service.VendorListingService;
import org.example.cratoflowbackend.service.VendorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;



@RestController
@RequiredArgsConstructor
@RequestMapping("/vendor")
@Slf4j
public class VendorController {

    private final VendorService vendorService;
    private final VendorListingService vendorListingService;



    @PostMapping("/createvendor")
    public Mono<ResponseEntity<VendorResponse>> createVendor(@Valid @RequestBody VendorRequest request, @RequestHeader("updatedBy") String updatedBy){
        log.info("Create vendor request received");
        return vendorService.createVendor(request,updatedBy)
                .map(res ->
                        ResponseEntity.status(HttpStatus.CREATED)
                                .body(res));
    }

    @PutMapping("/updatevendor/{vendorId}")
    public Mono<ResponseEntity<VendorResponse>> updateVendor(@PathVariable("vendorId") String vendorId,@Valid @RequestBody VendorRequest request, @RequestHeader("updatedBy") String updatedBy){
        log.info("Update vendor request received. Vendor ID: {}",
                vendorId);
        return vendorService.updateVendor(vendorId,request,updatedBy).map(res -> ResponseEntity.ok(res));

    }

    @GetMapping("/getall")
    public ResponseEntity<Flux<VendorResponse>> getAll() {
        log.info("Get all vendors request received");
        return ResponseEntity.ok(vendorService.getAll());
    }

    @GetMapping("/currency")
    public Flux<VendorResponse> getVendors(

            @RequestParam String code) {

        return vendorService.getVendorsByCurrency(code);
    }

    @GetMapping("/vendorlist")
    public Mono<ResponseEntity<VendorPageResponse>> getVendorList(

            @RequestParam(defaultValue = "1") int page,

            @RequestParam(defaultValue = "25") int count,

            @ModelAttribute VendorFilterRequest filter
    ) {

        if (page < 1 || !List.of(25, 50, 100).contains(count)) {

            return Mono.just(ResponseEntity.badRequest().build());
        }

        return vendorListingService.getVendors(page, count, filter)
                .map(ResponseEntity::ok);
    }

    @PatchMapping("/{vendorId}/approve")
    public Mono<ResponseEntity<VendorResponse>> approveVendor(
            @PathVariable String vendorId,
            @RequestHeader("approverId") String approverId
    ) {

        return vendorService.approveVendor(vendorId, approverId)
                .map(ResponseEntity::ok);
    }

}
