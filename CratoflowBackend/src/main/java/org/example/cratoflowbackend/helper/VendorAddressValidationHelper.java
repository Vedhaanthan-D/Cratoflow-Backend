package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.exception.VendorValidationException;
import org.springframework.stereotype.Component;

@Component
public class VendorAddressValidationHelper {

    public void validateAddress(
            VendorRequest request,
            VendorSetup setup
    ) {

        if (setup.getIsAddressMandatory() == null) {

            throw new VendorValidationException(
                    "Address configuration is missing"
            );
        }

        if (Boolean.TRUE.equals(setup.getIsAddressMandatory())
                && request.getAddress() == null) {

            throw new VendorValidationException(
                    "Vendor address is mandatory"
            );
        }
    }
}
