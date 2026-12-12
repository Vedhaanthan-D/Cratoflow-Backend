package org.example.cratoflowbackend.dto.response;

import lombok.Data;
import org.example.cratoflowbackend.enums.BusinessUnit;
import org.example.cratoflowbackend.enums.VendorStatus;

import java.util.List;

@Data
public class RemitToResponse {

    private String remitToID;

    private String remitName;

    private String maskedAccountNumber;

    private List<BusinessUnit> businessUnits;

    private Boolean sameAsLegalAddress;

    private AddressResponse address;

    private String phoneNumber;

    private VendorStatus status;

    private String paymentInformation;
}