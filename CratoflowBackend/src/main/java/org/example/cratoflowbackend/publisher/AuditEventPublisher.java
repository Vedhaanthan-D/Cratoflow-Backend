package org.example.cratoflowbackend.publisher;

import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.cratoflowbackend.dto.event.AuditEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventPublisher {

    private final PubSubTemplate pubSubTemplate;

    private final JsonMapper jsonMapper;

    @Value("${app.pubsub.topic}")
    private String topic;

    public Mono<String> publish(AuditEvent event) {

        return Mono.fromCallable(() ->
                        jsonMapper.writeValueAsString(event)
                )

                .flatMap(payload ->
                        Mono.fromFuture(() ->
                                pubSubTemplate.publish(topic, payload)
                        )
                )

                .doOnNext(messageId ->
                        log.info(
                                "Audit event published | EventId: {} | ObjectId: {} | Action: {} | MessageId: {}",
                                event.getEventId(),
                                event.getObjectId(),
                                event.getAction(),
                                messageId
                        )
                )

                .doOnError(ex ->
                        log.error(
                                "Audit event publishing failed | EventId: {}",
                                event.getEventId(),
                                ex
                        )
                );
    }
}
