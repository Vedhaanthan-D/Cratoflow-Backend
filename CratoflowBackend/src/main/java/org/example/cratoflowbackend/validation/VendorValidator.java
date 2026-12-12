package org.example.cratoflowbackend.validation;

import org.example.cratoflowbackend.dto.request.RemitToRequest;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.enums.CodingMethod;
import org.example.cratoflowbackend.exception.VendorValidationException;
import org.springframework.stereotype.Component;

@Component
public class VendorValidator {

    public void validate(VendorRequest request) {

        validateCodingMethod(request);
        validate1099(request);
        validateRemitAddress(request);
    }

    private void validateCodingMethod(VendorRequest request) {

        if (request.getCodingMethod() == CodingMethod.Line_item
                && request.getDefaultGlCode() != null) {

            throw new VendorValidationException(
                    "Default GL Code is not allowed for Line Item"
            );
        }
    }

    private void validate1099(VendorRequest request) {

        if (Boolean.FALSE.equals(request.getIsEligible1099())) {

            if (request.getBusinessType() != null
                    || request.getTaxId() != null) {

                throw new VendorValidationException(
                        "Business Type and Tax ID are not allowed"
                );
            }
        }
    }

    private void validateRemitAddress(VendorRequest request) {

        if (request.getRemitToInfos() == null) {
            return;
        }

        for (RemitToRequest remit : request.getRemitToInfos()) {

            if (Boolean.TRUE.equals(remit.getSameAsLegalAddress())
                    && request.getAddress() == null) {

                throw new VendorValidationException(
                        "Legal address is required when sameAsLegalAddress is enabled"
                );
            }

            if (Boolean.FALSE.equals(remit.getSameAsLegalAddress())
                    && remit.getAddress() == null) {

                throw new VendorValidationException(
                        "Remit-to address is required"
                );
            }
        }
    }


}
