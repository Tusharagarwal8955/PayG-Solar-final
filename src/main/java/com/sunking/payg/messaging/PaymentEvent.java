package com.sunking.payg.messaging;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Message published to RabbitMQ after the payment row is committed (see {@code PaymentTransactionalHelper}).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentEvent(PaymentEventType eventType, Long paymentId, Long customerId, Long deviceAssignmentId,
                           BigDecimal amount, Instant occurredAt, String idempotencyKey, String gatewayReference,
                           String failureReason) {

}
