package org.example.cratoflowbackend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import org.example.cratoflowbackend.enums.BusinessUnit;
import org.example.cratoflowbackend.enums.VendorStatus;

import java.util.List;

@Data
public class RemitToRequest {

    private String remitToID;

    private String reference;

    @NotBlank(message = "Remit name is required")
    @Size(max = 100, message = "Remit name cannot exceed 100 characters")
    private String remitName;

    @Size(max = 50, message = "Account number cannot exceed 50 characters")
    private String accountNumber;

    @NotEmpty(message = "At least one business unit is required")
    private List<@NotNull BusinessUnit> businessUnits;

    @NotNull(message = "Same as legal address selection is required")
    private Boolean sameAsLegalAddress;

    @Valid
    private AddressRequest address;

    @Pattern(
            regexp = "^\\+?[0-9]{5,15}$",
            message = "Invalid phone number"
    )
    private String phoneNumber;

    private VendorStatus status;

    private String paymentInformation;
}