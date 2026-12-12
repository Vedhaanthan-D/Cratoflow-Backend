package org.example.cratoflowbackend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.example.cratoflowbackend.enums.*;
import org.example.cratoflowbackend.model.Address;
import org.example.cratoflowbackend.model.BankDetail;
import org.example.cratoflowbackend.model.RemitToInfo;
import org.example.cratoflowbackend.model.UpdatedInfo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "vendors")
public class Vendor {

    @Id
    private String id;

    private String vendorName;
    private VendorType vendorType;
    private CurrencyCode currencyCode;
    private GLCode defaultGlCode;
    private CodingMethod codingMethod;
    private Boolean isEligible1099;

    private BusinessType businessType;
    private String taxId;

    private Address address;

    private List<RemitToInfo> remitToInfos;

    private NetTerm netTerm;
    private PaymentMode paymentMode;
    private List<BankDetail> bankDetails;

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String emailID;
    private String faxID;
    private String website;

    private VendorStatus vendorStatus;

    private UpdatedInfo updatedInfo;

    private String approverId;
}