package org.example.cratoflowbackend.helper;

import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.model.UpdatedInfo;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class UpdatedInfoHelper {

    public void initializeUpdatedInfo(
            Vendor vendor,
            String updatedBy) {

        Instant now = Instant.now();

        vendor.setUpdatedInfo(
                new UpdatedInfo(
                        updatedBy,
                        now,
                        updatedBy,
                        now
                )
        );
    }

    public void updateModifiedInfo(
            Vendor vendor,
            String updatedBy) {

        UpdatedInfo updatedInfo = vendor.getUpdatedInfo();

        updatedInfo.setUpdatedBy(updatedBy);

        updatedInfo.setUpdatedOn(Instant.now());
    }
}
