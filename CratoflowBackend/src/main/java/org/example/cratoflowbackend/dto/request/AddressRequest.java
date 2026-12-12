package org.example.cratoflowbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressRequest {

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 150, message = "Address line 1 cannot exceed 150 characters")
    private String addressLine1;

    @Size(max = 150, message = "Address line 2 cannot exceed 150 characters")
    private String addressLine2;

    @NotBlank(message = "Country is required")
    @Pattern(
            regexp = "^[A-Z]{2}$",
            message = "Invalid country code"
    )
    private String country;

    @NotBlank(message = "State is required")
    @Size(max = 10, message = "Invalid state code length")
    private String state;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @NotBlank(message = "Zip code is required")
    @Pattern(
            regexp = "^[A-Za-z0-9 -]{3,12}$",
            message = "Invalid zip code format"
    )
    private String zipCode;
}
