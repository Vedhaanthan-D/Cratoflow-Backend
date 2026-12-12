package org.example.cratoflowbackend.repository;

import org.example.cratoflowbackend.entity.Vendor;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.bson.Document;


@Repository
public interface VendorRepository extends ReactiveMongoRepository<Vendor,String> {

    Mono<Boolean> existsByEmailID(String emailID);

    Mono<Boolean> existsByEmailIDAndIdNot(
            String emailID,
            String vendorId
    );

    Flux<Vendor> findByCurrencyCode(String currencyCode);


}