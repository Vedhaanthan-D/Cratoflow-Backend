package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.dto.request.RemitToRequest;
import org.springframework.stereotype.Component;

@Component
public class AddressHelper {

    public void applyLegalAddress(
            VendorRequest vendor, RemitToRequest remit) {

        if (Boolean.TRUE.equals(remit.getSameAsLegalAddress())) {

            remit.setAddress(vendor.getAddress());
        }
    }

    public void applyLegalAddresses(VendorRequest vendor) {

        if (vendor.getRemitToInfos() == null) {
            return;
        }

        vendor.getRemitToInfos()
                .forEach(remit -> applyLegalAddress(vendor, remit));
    }
}