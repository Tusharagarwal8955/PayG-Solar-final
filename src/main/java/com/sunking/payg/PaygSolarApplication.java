package com.sunking.payg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {RabbitAutoConfiguration.class})
@EnableScheduling
@EnableRetry
public class PaygSolarApplication {

    public static void main(String[] args) {

        SpringApplication.run(PaygSolarApplication.class, args);
    }

}
