package org.example.cratoflowbackend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import org.example.cratoflowbackend.enums.VendorStatus;

import java.util.List;

@Data
public class BankDetailRequest {

    private String bankId;

    @NotBlank(message = "Bank name is required")
    @Size(max = 100, message = "Bank name cannot exceed 100 characters")
    private String bankName;

    @Pattern(
            regexp = "^[0-9]{5,34}$",
            message = "Invalid bank account number"
    )
    private String accountNumber;

    @Pattern(
            regexp = "^[0-9]{9}$",
            message = "ACH routing number must contain 9 digits"
    )
    private String routingNumber;

    @Size(max = 100, message = "Account holder name cannot exceed 100 characters")
    private String accountHolderName;

    private String accountType;

    @NotEmpty(message = "At least one remit-to address is required")
    private List<@NotBlank(message = "Invalid remit-to ID") String> remitToIds;

    @Pattern(
            regexp = "^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$",
            message = "Invalid IBAN format"
    )
    private String ibanNumber;

    @Size(max = 34, message = "Invalid wire routing number")
    private String wireRoutingNumber;

    @Pattern(
            regexp = "^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$",
            message = "Invalid SWIFT/BIC code"
    )
    private String swiftBic;

    @Pattern(
            regexp = "^[0-9]{6}$",
            message = "Sort code must contain 6 digits"
    )
    private String sortCode;

    private VendorStatus status;
}