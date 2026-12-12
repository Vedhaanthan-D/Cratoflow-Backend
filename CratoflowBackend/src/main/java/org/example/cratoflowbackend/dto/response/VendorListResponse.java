package org.example.cratoflowbackend.dto.response;

import lombok.Data;
import java.time.Instant;

@Data
public class VendorListResponse {

    private String vendorId;
    private String vendorName;
    private String vendorType;
    private String netTerm;
    private String paymentMode;
    private int remitToCount;
    private String vendorStatus;
    private Instant updatedOn;
}