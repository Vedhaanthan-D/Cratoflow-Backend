package org.example.cratoflowbackend.dto.response;

import lombok.Data;
import java.time.Instant;

@Data
public class UpdatedInfoResponse {

    private String createdBy;

    private Instant createdOn;

    private String updatedBy;

    private Instant updatedOn;
}
