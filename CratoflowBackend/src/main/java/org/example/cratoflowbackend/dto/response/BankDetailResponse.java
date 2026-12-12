package org.example.cratoflowbackend.dto.response;

import lombok.Data;
import org.example.cratoflowbackend.enums.VendorStatus;

@Data
public class BankDetailResponse {

    private String bankId;

    private String bankName;

    private String maskedAccountNumber;

    private String routingNumber;

    private String accountHolderName;

    private String accountType;

    private String maskedIbanNumber;

    private String wireRoutingNumber;

    private String swiftBic;

    private String sortCode;

    private VendorStatus status;
}