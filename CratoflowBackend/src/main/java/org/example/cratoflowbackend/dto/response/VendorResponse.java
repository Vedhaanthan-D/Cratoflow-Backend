package org.example.cratoflowbackend.dto.response;

import lombok.Data;
import org.example.cratoflowbackend.enums.*;

import java.util.List;

@Data
public class VendorResponse {

    private String id;

    private String vendorName;
    private VendorType vendorType;
    private CurrencyCode currencyCode;
    private GLCode defaultGlCode;

    private CodingMethod codingMethod;
    private Boolean isEligible1099;

    private BusinessType businessType;
    private String maskedTaxId;

    private AddressResponse address;

    private List<RemitToResponse> remitToInfos;

    private NetTerm netTerm;
    private PaymentMode paymentMode;
    private List<BankDetailResponse> bankDetails;

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String emailID;
    private String faxID;
    private String website;

    private VendorStatus vendorStatus;

    private UpdatedInfoResponse updatedInfo;

    private String approverId;
}