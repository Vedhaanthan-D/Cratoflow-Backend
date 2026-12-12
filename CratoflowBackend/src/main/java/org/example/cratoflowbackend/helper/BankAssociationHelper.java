package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.constant.ErrorConstants;
import org.example.cratoflowbackend.dto.request.BankDetailRequest;
import org.example.cratoflowbackend.dto.request.RemitToRequest;
import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.exception.VendorValidationException;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BankAssociationHelper {

    public void associateRemitToBank(VendorRequest request) {

        Map<String, RemitToRequest> remitMap =
                buildRemitMap(request);

        if (request.getBankDetails() == null ||
                request.getBankDetails().isEmpty()) {

            return;
        }

        for (BankDetailRequest bank : request.getBankDetails()) {

            associateBank(bank, remitMap);
        }
    }


    private Map<String, RemitToRequest> buildRemitMap(
            VendorRequest request) {

        Map<String, RemitToRequest> remitMap =
                new HashMap<>();

        if (request.getRemitToInfos() == null) {

            return remitMap;
        }

        for (RemitToRequest remit : request.getRemitToInfos()) {

            remit.setPaymentInformation(null);

            String remitId = remit.getRemitToID();

            if (remitId == null || remitId.isBlank()) {

                throw new VendorValidationException(
                        "Remit-to ID is missing"
                );
            }

            if (remitMap.putIfAbsent(remitId, remit) != null) {

                throw new VendorValidationException(
                        "Duplicate Remit-to ID: " + remitId
                );
            }

            String reference = remit.getReference();

            if (reference != null &&
                    !reference.isBlank() &&
                    !reference.equals(remitId)) {

                if (remitMap.putIfAbsent(reference, remit) != null) {

                    throw new VendorValidationException(
                            ErrorConstants.DUPLICATE_REMIT_REFERENCE
                                    + reference
                    );
                }
            }
        }

        return remitMap;
    }


    private void associateBank(
            BankDetailRequest bank,
            Map<String, RemitToRequest> remitMap) {

        String bankId = bank.getBankId();

        if (bankId == null || bankId.isBlank()) {

            throw new VendorValidationException(
                    "Bank ID is missing"
            );
        }

        List<String> references = bank.getRemitToIds();

        if (references == null || references.isEmpty()) {

            throw new VendorValidationException(
                    "At least one remit-to address is required"
            );
        }

        for (String reference : references) {

            RemitToRequest remit = remitMap.get(reference);

            if (remit == null) {

                throw new VendorValidationException(
                        ErrorConstants.INVALID_REMIT_REFERENCE + reference
                );
            }

            if (remit.getPaymentInformation() != null &&
                    !remit.getPaymentInformation().equals(bankId)) {

                throw new VendorValidationException(
                        "Remit-to already associated with another bank: "
                                + remit.getRemitToID()
                );
            }

            remit.setPaymentInformation(bankId);
        }
    }
}
