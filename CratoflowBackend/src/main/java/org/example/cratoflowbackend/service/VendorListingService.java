package org.example.cratoflowbackend.service;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.example.cratoflowbackend.annotation.LogExecution;
import org.example.cratoflowbackend.dto.response.VendorPageResponse;
import org.example.cratoflowbackend.entity.Vendor;
import org.example.cratoflowbackend.helper.VendorFilterHelper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.example.cratoflowbackend.dto.request.VendorFilterRequest;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorListingService {

    private final ReactiveMongoTemplate reactiveMongoTemplate;
    private final VendorFilterHelper vendorFilterHelper;

    @LogExecution("Retrieve Vendor Listing")
    public Mono<VendorPageResponse> getVendors(int page, int count,VendorFilterRequest filter) {

        Pageable pageable = PageRequest.of(
                page - 1,
                count,
                Sort.by(
                        Sort.Order.desc("updatedInfo.updatedOn"),
                        Sort.Order.asc("_id")
                )
        );

        Aggregation aggregation = Aggregation.newAggregation(

                Aggregation.match(
                        vendorFilterHelper.buildCriteria(filter)
                ),
                Aggregation.facet(

                                Aggregation.count().as("totalCount")

                        ).as("count")

                        .and(

                                Aggregation.sort(pageable.getSort()),

                                Aggregation.skip(pageable.getOffset()),

                                Aggregation.limit(pageable.getPageSize()),

                                listingProjection()

                        ).as("list"),

                finalProjection()
        );

        return reactiveMongoTemplate.aggregate(
                        aggregation,
                        Vendor.class,
                        VendorPageResponse.class
                )
                .next()
                .defaultIfEmpty(
                        new VendorPageResponse(0, List.of())
                );
    }

    private AggregationOperation listingProjection() {

        return context -> new Document("$project",

                new Document("_id", 0)

                        .append("vendorId", "$_id")
                        .append("vendorName", 1)
                        .append("vendorType", 1)
                        .append("netTerm", 1)
                        .append("paymentMode", 1)
                        .append("vendorStatus", 1)
                        .append("updatedOn", "$updatedInfo.updatedOn")

                        .append("remitToCount",
                                new Document("$size",
                                        new Document("$ifNull",
                                                List.of(
                                                        "$remitToInfos",
                                                        List.of()
                                                )
                                        )
                                )
                        )
        );
    }

    private AggregationOperation finalProjection() {

        return context -> new Document("$project",

                new Document("_id", 0)

                        .append("totalCount",
                                new Document("$ifNull",
                                        List.of(
                                                new Document("$arrayElemAt",
                                                        List.of(
                                                                "$count.totalCount",
                                                                0
                                                        )
                                                ),
                                                0
                                        )
                                )
                        )

                        .append("list", 1)
        );
    }
}