package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.dto.request.VendorRequest;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.entity.VendorSetup;
import org.example.cratoflowbackend.enums.VendorStatus;
import org.example.cratoflowbackend.exception.VendorValidationException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class VendorApprovalHelper {

    public void validateApproval(
            VendorRequest request,
            VendorSetup setup
    ) {

        if (setup.getIsSendForApproval() == null) {

            throw new VendorValidationException(
                    "Approval configuration is missing"
            );
        }

        if (Boolean.TRUE.equals(setup.getIsSendForApproval())
                && !StringUtils.hasText(request.getApproverId())) {

            throw new VendorValidationException(
                    "Approver is mandatory when approval is enabled"
            );
        }
    }

    public void applyApproval(
            Vendor vendor,
            VendorRequest request,
            VendorSetup setup
    ) {

        if (Boolean.TRUE.equals(setup.getIsSendForApproval())) {

            vendor.setApproverId(
                    request.getApproverId().trim()
            );

            vendor.setVendorStatus(
                    VendorStatus.AWAITING_APPROVAL
            );

        } else {

            vendor.setApproverId(null);

            vendor.setVendorStatus(
                    VendorStatus.ACTIVE
            );
        }
    }
}
