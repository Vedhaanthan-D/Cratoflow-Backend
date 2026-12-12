package org.example.cratoflowbackend.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class VendorFacetResponse {

    private List<CountResult> count;

    private List<VendorListResponse> list;

    @Data
    public static class CountResult {

        private long totalCount;
    }
}
