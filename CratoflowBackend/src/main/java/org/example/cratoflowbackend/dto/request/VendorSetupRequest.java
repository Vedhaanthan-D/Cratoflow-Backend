package org.example.cratoflowbackend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.cratoflowbackend.enums.IdCreationType;

@Data
public class VendorSetupRequest {

    @NotNull(message = "ID creation type is required")
    private IdCreationType idCreationType;

    @NotNull(message = "Approval configuration is required")
    private Boolean isSendForApproval;

    @NotNull(message = "Address configuration is required")
    private Boolean isAddressMandatory;
}
