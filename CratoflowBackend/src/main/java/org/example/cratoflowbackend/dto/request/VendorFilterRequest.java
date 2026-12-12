package org.example.cratoflowbackend.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class VendorFilterRequest {

    private List<String> netTerm;

    private List<String> vendorType;

    private List<String> paymentMode;

    private List<String> vendorStatus;
}
