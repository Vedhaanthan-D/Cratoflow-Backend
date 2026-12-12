package org.example.cratoflowbackend.entity;

import lombok.Data;
import org.example.cratoflowbackend.enums.IdCreationType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@Document(collection = "vendorSetup")
public class VendorSetup {

    @Id
    private String id;

    private IdCreationType idCreationType;

    @Field("isSendForApproval")
    private Boolean isSendForApproval;

    @Field("isAddressMandatory")
    private Boolean isAddressMandatory;
}
