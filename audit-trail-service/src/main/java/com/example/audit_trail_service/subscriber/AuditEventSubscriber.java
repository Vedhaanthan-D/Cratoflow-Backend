package com.example.audit_trail_service.subscriber;

import com.google.cloud.pubsub.v1.Subscriber;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.example.audit_trail_service.dto.event.AuditEvent;
import com.example.audit_trail_service.service.VendorAuditService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventSubscriber {

    private final PubSubTemplate pubSubTemplate;

    private final VendorAuditService vendorAuditService;

    private final JsonMapper jsonMapper;

    @Value("${app.pubsub.subscription}")
    private String subscription;

    private Subscriber subscriber;


    @PostConstruct
    public void subscribe() {

        subscriber = pubSubTemplate.subscribe(
                subscription,
                this::processMessage
        );

        log.info(
                "Audit subscriber initialized: {}",
                subscription
        );
    }


    private void processMessage(
            BasicAcknowledgeablePubsubMessage message) {

        String payload = message.getPubsubMessage()
                .getData()
                .toStringUtf8();

        String messageId = message.getPubsubMessage()
                .getMessageId();

        log.info(
                "Audit event received | MessageId: {}",
                messageId
        );

        Mono.fromCallable(() ->
                        jsonMapper.readValue(
                                payload,
                                AuditEvent.class
                        )
                )

                .flatMap(vendorAuditService::saveAudit)

                .switchIfEmpty(Mono.error(
                        new IllegalStateException(
                                "Audit save returned empty"
                        )
                ))

                .flatMap(savedAudit ->
                        Mono.fromFuture(() -> message.ack())

                                .doOnSuccess(unused ->
                                        log.info(
                                                "Audit saved and ACK completed | ObjectId: {} | MessageId: {}",
                                                savedAudit.getObjectId(),
                                                messageId
                                        )
                                )
                )

                .onErrorResume(ex -> {

                    log.error(
                            "Audit processing failed | MessageId: {}",
                            messageId,
                            ex
                    );

                    return Mono.fromFuture(() -> message.nack())

                            .doOnSuccess(unused ->
                                    log.warn(
                                            "NACK completed | MessageId: {}",
                                            messageId
                                    )
                            );
                })

                .subscribe(
                        unused -> {},
                        ex -> log.error(
                                "Acknowledgement operation failed",
                                ex
                        )
                );
    }


    @PreDestroy
    public void stopSubscriber() {

        if (subscriber != null) {

            subscriber.stopAsync();

            log.info("Audit subscriber stopping");
        }
    }
}