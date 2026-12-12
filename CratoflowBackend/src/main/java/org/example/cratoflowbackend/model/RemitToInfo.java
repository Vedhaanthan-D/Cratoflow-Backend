package org.example.cratoflowbackend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.example.cratoflowbackend.enums.BusinessUnit;
import org.example.cratoflowbackend.enums.VendorStatus;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemitToInfo {

    private String remitToID;

    private String remitName;

    private String accountNumber;

    private List<BusinessUnit> businessUnits;

    private Boolean sameAsLegalAddress;

    private Address address;

    private String phoneNumber;

    private VendorStatus status;

    private String paymentInformation;
}