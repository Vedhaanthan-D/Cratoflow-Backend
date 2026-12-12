package org.example.cratoflowbackend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.example.cratoflowbackend.enums.VendorStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankDetail {

    private String bankId;

    private String bankName;

    private String accountNumber;

    private String routingNumber;

    private String accountHolderName;

    private String accountType;

    private String ibanNumber;

    private String wireRoutingNumber;

    private String swiftBic;

    private String sortCode;

    private VendorStatus status;
}