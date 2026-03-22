package com.sunking.payg.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbitmq", name = "enabled", havingValue = "true")
public class RabbitPaymentEventPublisher implements PaymentEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String paymentsQueue;

    public RabbitPaymentEventPublisher(RabbitTemplate rabbitTemplate, @Value("${app.rabbitmq.payments-queue}") String paymentsQueue) {

        this.rabbitTemplate = rabbitTemplate;
        this.paymentsQueue = paymentsQueue;
    }

    @Override
    public void publish(PaymentEvent event) {

        rabbitTemplate.convertAndSend("", paymentsQueue, event);
    }

}
