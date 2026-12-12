package org.example.cratoflowbackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorPageResponse {

    private long totalCount;

    private List<VendorListResponse> list;
}
