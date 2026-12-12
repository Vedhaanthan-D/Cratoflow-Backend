package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.constant.ErrorConstants;
import org.example.cratoflowbackend.dto.request.BankDetailRequest;
import org.example.cratoflowbackend.dto.request.RemitToRequest;
import org.example.cratoflowbackend.dto.request.VendorRequest;

import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.model.RemitToInfo;
import org.example.cratoflowbackend.model.BankDetail;

import org.example.cratoflowbackend.exception.VendorValidationException;

import org.springframework.stereotype.Component;
import org.example.cratoflowbackend.constant.VendorConstants;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class VendorIdHelper {

    public List<RemitToRequest> generateRemitToIds(
            VendorRequest request,
            String vendorId) {

        if (request.getRemitToInfos() == null) {
            return Collections.emptyList();
        }

        List<RemitToRequest> remits =
                request.getRemitToInfos();

        int sequence = VendorConstants.INITIAL_SEQUENCE;

        for (RemitToRequest remit : remits) {

            remit.setRemitToID(vendorId + sequence);

            sequence++;
        }

        return remits;
    }

    public List<BankDetailRequest> generateBankDetailIds(
            VendorRequest request,
            String vendorId) {

        if (request.getBankDetails() == null) {
            return Collections.emptyList();
        }

        List<BankDetailRequest> banks =
                request.getBankDetails();

        int sequence = VendorConstants.INITIAL_SEQUENCE;

        for (BankDetailRequest bank : banks) {

            bank.setBankId(vendorId + VendorConstants.BANK_ID_PREFIX + sequence);

            sequence++;
        }

        return banks;
    }

    public List<RemitToRequest> generateRemitToIdsForUpdate(
            VendorRequest request,
            Vendor existingVendor) {

        if (request.getRemitToInfos() == null) {
            return Collections.emptyList();
        }

        String vendorId = existingVendor.getId();

        List<RemitToInfo> existingRemits =
                existingVendor.getRemitToInfos() == null
                        ? Collections.emptyList()
                        : existingVendor.getRemitToInfos();

        Set<String> existingIds = new HashSet<>();
        Set<String> processedIds = new HashSet<>();

        int maxSequence = 0;

        for (RemitToInfo remit : existingRemits) {

            String id = remit.getRemitToID();

            existingIds.add(id);

            maxSequence = Math.max(
                    maxSequence,
                    extractSequence(id, vendorId)
            );
        }

        for (RemitToRequest remit :
                request.getRemitToInfos()) {

            String remitId = remit.getRemitToID();

            if (remitId == null || remitId.isBlank()) {

                maxSequence++;

                remit.setRemitToID(vendorId + maxSequence);

            } else if (!existingIds.contains(remitId)) {

                throw new VendorValidationException(
                        ErrorConstants.INVALID_REMIT_ID + remitId
                );
            }

            if (!processedIds.add(remit.getRemitToID())) {

                throw new VendorValidationException(
                        ErrorConstants.DUPLICATE_REMIT_ID
                );
            }
        }

        return request.getRemitToInfos();
    }


    public List<BankDetailRequest> generateBankDetailIdsForUpdate(
            VendorRequest request,
            Vendor existingVendor) {

        if (request.getBankDetails() == null) {
            return Collections.emptyList();
        }

        String vendorId = existingVendor.getId();

        String prefix = vendorId + VendorConstants.BANK_ID_PREFIX;

        List<BankDetail> existingBanks =
                existingVendor.getBankDetails() == null
                        ? Collections.emptyList()
                        : existingVendor.getBankDetails();

        Set<String> existingIds = new HashSet<>();
        Set<String> processedIds = new HashSet<>();

        int maxSequence = 0;

        for (BankDetail bank : existingBanks) {

            String id = bank.getBankId();

            existingIds.add(id);

            maxSequence = Math.max(
                    maxSequence,
                    extractSequence(id, prefix)
            );
        }

        for (BankDetailRequest bank :
                request.getBankDetails()) {

            String bankId = bank.getBankId();

            if (bankId == null || bankId.isBlank()) {

                maxSequence++;

                bank.setBankId(prefix + maxSequence);

            } else if (!existingIds.contains(bankId)) {

                throw new VendorValidationException(
                        ErrorConstants.INVALID_BANK_ID + bankId
                );
            }

            if (!processedIds.add(bank.getBankId())) {

                throw new VendorValidationException(
                        ErrorConstants.DUPLICATE_BANK_ID
                );
            }
        }

        return request.getBankDetails();
    }

    private int extractSequence(
            String id,
            String prefix) {

        if (id == null || !id.startsWith(prefix)) {

            throw new VendorValidationException(
                    "Invalid ID format: " + id
            );
        }

        try {

            return Integer.parseInt(
                    id.substring(prefix.length())
            );

        } catch (NumberFormatException ex) {

            throw new VendorValidationException(
                    "Invalid ID sequence: " + id
            );
        }
    }
}
