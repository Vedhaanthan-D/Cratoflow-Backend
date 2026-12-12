package org.example.cratoflowbackend.aspect;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.example.cratoflowbackend.annotation.LogExecution;

import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.core.publisher.SignalType;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("@annotation(logExecution)")
    public Object logExecution(
            ProceedingJoinPoint joinPoint,
            LogExecution logExecution) throws Throwable {

        String operation = logExecution.value().isBlank()
                ? joinPoint.getSignature().toShortString()
                : logExecution.value();

        long startTime = System.nanoTime();

        try {

            Object result = joinPoint.proceed();

            if (result instanceof Mono<?> mono) {

                return logMono(mono, operation);
            }

            if (result instanceof Flux<?> flux) {

                return logFlux(flux, operation);
            }

            logCompletion(
                    operation,
                    startTime,
                    SignalType.ON_COMPLETE
            );

            return result;

        } catch (Throwable error) {

            logError(operation, error);

            logCompletion(
                    operation,
                    startTime,
                    SignalType.ON_ERROR
            );

            throw error;
        }
    }


    private Mono<?> logMono(
            Mono<?> mono,
            String operation) {

        return Mono.defer(() -> {

            long startTime = System.nanoTime();

            log.info("[START] {}", operation);

            return mono
                    .doOnError(error ->
                            logError(operation, error)
                    )
                    .doFinally(signal ->
                            logCompletion(
                                    operation,
                                    startTime,
                                    signal
                            )
                    );
        });
    }


    private Flux<?> logFlux(
            Flux<?> flux,
            String operation) {

        return Flux.defer(() -> {

            long startTime = System.nanoTime();

            log.info("[START] {}", operation);

            return flux
                    .doOnError(error ->
                            logError(operation, error)
                    )
                    .doFinally(signal ->
                            logCompletion(
                                    operation,
                                    startTime,
                                    signal
                            )
                    );
        });
    }


    private void logError(
            String operation,
            Throwable error) {

        log.error(
                "[ERROR] {} | Exception: {}",
                operation,
                error.getClass().getSimpleName()
        );
    }


    private void logCompletion(
            String operation,
            long startTime,
            SignalType signal) {

        long duration = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );

        switch (signal) {

            case ON_COMPLETE -> log.info(
                    "[COMPLETED] {} | Duration: {} ms",
                    operation,
                    duration
            );

            case ON_ERROR -> log.warn(
                    "[FAILED] {} | Duration: {} ms",
                    operation,
                    duration
            );

            case CANCEL -> log.warn(
                    "[CANCELLED] {} | Duration: {} ms",
                    operation,
                    duration
            );

            default -> log.debug(
                    "[TERMINATED] {} | Signal: {} | Duration: {} ms",
                    operation,
                    signal,
                    duration
            );
        }
    }
}
