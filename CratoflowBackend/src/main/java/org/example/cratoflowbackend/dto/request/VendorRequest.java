package org.example.cratoflowbackend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.example.cratoflowbackend.enums.*;

import java.util.List;

@Data
public class VendorRequest {


    private String vendorId;

    @NotBlank(message = "Vendor name is required")
    @Size(max = 150, message = "Vendor name cannot exceed 150 characters")
    private String vendorName;

    private VendorType vendorType;

    @NotNull(message = "Currency code is required")
    private CurrencyCode currencyCode;

    private GLCode defaultGlCode;

    @NotNull(message = "Coding method is required")
    private CodingMethod codingMethod;

    @NotNull(message = "1099 eligibility is required")
    private Boolean isEligible1099 = false;

    private BusinessType businessType;

    @Size(max = 30, message = "Invalid Tax ID length")
    private String taxId;

    @Valid
    private AddressRequest address;

    @Valid
    private List<@NotNull(message = "Remit information cannot be null")
            RemitToRequest> remitToInfos;

    @NotNull(message = "Net term is required")
    private NetTerm netTerm;

    private PaymentMode paymentMode;

    @Valid
    private List<@NotNull(message = "Bank details cannot be null")
            BankDetailRequest> bankDetails;

    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @Pattern(
            regexp = "^$|^\\+?[0-9]{5,15}$",
            message = "Invalid phone number"
    )
    private String phoneNumber;

    @Email(message = "Invalid email address")
    @Size(max = 254, message = "Email is too long")
    private String emailID;

    @Pattern(
            regexp = "^$|^\\+?[0-9]{5,15}$",
            message = "Invalid fax number"
    )
    private String faxID;

    @Size(max = 2048, message = "Website URL is too long")
    @Pattern(
            regexp = "^$|^https?://[^\\s]+$",
            message = "Invalid website URL"
    )
    private String website;

    private VendorStatus vendorStatus;

    private String approverId;
}