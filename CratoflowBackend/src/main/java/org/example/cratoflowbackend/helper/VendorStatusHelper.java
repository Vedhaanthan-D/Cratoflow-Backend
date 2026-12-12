package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.enums.VendorStatus;
import org.example.cratoflowbackend.model.RemitToInfo;
import org.example.cratoflowbackend.model.BankDetail;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class VendorStatusHelper {

    public void applyDefaultStatus(Vendor vendor) {

        vendor.setVendorStatus(
                resolveStatus(vendor.getVendorStatus())
        );

        if (vendor.getRemitToInfos() != null) {

            vendor.getRemitToInfos().forEach(remit ->
                    remit.setStatus(
                            resolveStatus(remit.getStatus())
                    )
            );
        }

        if (vendor.getBankDetails() != null) {

            vendor.getBankDetails().forEach(bank ->
                    bank.setStatus(
                            resolveStatus(bank.getStatus())
                    )
            );
        }
    }

    public void preserveExistingStatus(
            VendorRequest request,
            Vendor existingVendor) {

        if (request.getVendorStatus() == null) {

            request.setVendorStatus(
                    resolveStatus(existingVendor.getVendorStatus())
            );
        }

        preserveRemitStatus(request, existingVendor);

        preserveBankStatus(request, existingVendor);
    }


    private void preserveRemitStatus(
            VendorRequest request,
            Vendor existingVendor) {

        Map<String, VendorStatus> existingStatuses =
                new HashMap<>();

        if (existingVendor.getRemitToInfos() != null) {

            for (RemitToInfo remit :
                    existingVendor.getRemitToInfos()) {

                existingStatuses.put(
                        remit.getRemitToID(),
                        resolveStatus(remit.getStatus())
                );
            }
        }

        if (request.getRemitToInfos() != null) {

            request.getRemitToInfos().forEach(remit -> {

                if (remit.getStatus() == null) {

                    remit.setStatus(
                            existingStatuses.getOrDefault(
                                    remit.getRemitToID(),
                                    VendorStatus.ACTIVE
                            )
                    );
                }
            });
        }
    }


    private void preserveBankStatus(
            VendorRequest request,
            Vendor existingVendor) {

        Map<String, VendorStatus> existingStatuses =
                new HashMap<>();

        if (existingVendor.getBankDetails() != null) {

            for (BankDetail bank :
                    existingVendor.getBankDetails()) {

                existingStatuses.put(
                        bank.getBankId(),
                        resolveStatus(bank.getStatus())
                );
            }
        }

        if (request.getBankDetails() != null) {

            request.getBankDetails().forEach(bank -> {

                if (bank.getStatus() == null) {

                    bank.setStatus(
                            existingStatuses.getOrDefault(
                                    bank.getBankId(),
                                    VendorStatus.ACTIVE
                            )
                    );
                }
            });
        }
    }


    private VendorStatus resolveStatus(VendorStatus status) {

        return status == null
                ? VendorStatus.ACTIVE
                : status;
    }
}