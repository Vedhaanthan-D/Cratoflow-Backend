package org.example.cratoflowbackend.dto.response;

import lombok.Data;

@Data
public class AddressResponse {

    private String addressLine1;
    private String addressLine2;
    private String country;
    private String state;
    private String city;
    private String zipCode;
}
