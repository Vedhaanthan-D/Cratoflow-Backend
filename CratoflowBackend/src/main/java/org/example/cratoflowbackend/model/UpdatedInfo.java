package org.example.cratoflowbackend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatedInfo {

    private String createdBy;

    private Instant createdOn;

    private String updatedBy;

    private Instant updatedOn;
}
