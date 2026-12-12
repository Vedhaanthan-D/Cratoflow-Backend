package org.example.cratoflowbackend.mapper;

import lombok.RequiredArgsConstructor;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.dto.response.VendorResponse;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.model.UpdatedInfo;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VendorMapper {


    private final ModelMapper modelMapper;

    public Vendor toEntity(VendorRequest request) {
        return modelMapper.map(request, Vendor.class);
    }

    public VendorResponse toResponse(Vendor vendor) {
        return modelMapper.map(vendor, VendorResponse.class);
    }

    public Vendor updateEntity(
            VendorRequest request,
            Vendor existingVendor) {

        modelMapper.map(request, existingVendor);

        return existingVendor;
    }
}
