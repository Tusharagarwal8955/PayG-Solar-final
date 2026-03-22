package com.sunking.payg.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Pulls in Spring Boot Rabbit auto-config only when {@code app.rabbitmq.enabled=true},
 * so local runs without a broker still start.
 */
@Configuration
@EnableRabbit
@ConditionalOnProperty(prefix = "app.rabbitmq", name = "enabled", havingValue = "true")
@ImportAutoConfiguration(RabbitAutoConfiguration.class)
public class RabbitMqConfig {

    @Bean
    public Queue paymentsEventsQueue(@Value("${app.rabbitmq.payments-queue}") String name) {

        return new Queue(name, true);
    }

}
