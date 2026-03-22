package com.sunking.payg.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Example consumer: in production this might trigger SMS, analytics, or downstream sync.
 */
@Component
@ConditionalOnProperty(prefix = "app.rabbitmq", name = "enabled", havingValue = "true")
public class PaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventListener.class);

    @RabbitListener(queues = "${app.rabbitmq.payments-queue}")
    public void onPaymentEvent(PaymentEvent event) {

        log.info("Payment event consumed: type={} paymentId={} customerId={} assignmentId={} amount={} idempotencyKey={}", event.eventType(), event.paymentId(), event.customerId(), event.deviceAssignmentId(), event.amount(), event.idempotencyKey());
    }

}
