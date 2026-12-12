package org.example.cratoflowbackend.service;

import lombok.RequiredArgsConstructor;

import org.example.cratoflowbackend.entity.Counter;
import org.example.cratoflowbackend.constant.VendorConstants;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class VendorIdGeneratorService {

    private final ReactiveMongoTemplate mongoTemplate;


    private Mono<Long> generateSequence(String id) {

        Query query = new Query(
                Criteria.where("_id").is(id)
        );

        Update update = new Update()
                .inc("seq", 1L);

        FindAndModifyOptions options = FindAndModifyOptions
                .options()
                .upsert(true)
                .returnNew(true);

        return mongoTemplate.findAndModify(
                query,
                update,
                options,
                Counter.class
        ).map(Counter::getSeq);
    }

    public Mono<String> generateVendorId() {

        return generateSequence(VendorConstants.VENDOR_SEQUENCE)
                .map(seq -> String.format(
                        VendorConstants.VENDOR_ID_FORMAT, seq
                ));
    }
}