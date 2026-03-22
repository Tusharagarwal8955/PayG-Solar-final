package com.sunking.payg.messaging;

public interface PaymentEventPublisher {

    void publish(PaymentEvent event);
}
