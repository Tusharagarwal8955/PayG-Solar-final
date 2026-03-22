package com.sunking.payg.integration.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class RestMobileMoneyGateway implements MobileMoneyGateway {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public RestMobileMoneyGateway(RestTemplate restTemplate, @Value("${app.gateway.base-url}") String baseUrl) {

        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Override
    @Retryable(retryFor = {RestClientException.class}, maxAttempts = 3, backoff = @Backoff(delay = 400, multiplier = 2))
    public MobileMoneyChargeResult charge(MobileMoneyChargeRequest request) {

        ResponseEntity<MobileMoneyGatewayResponseDto> response = restTemplate.postForEntity(baseUrl + "/charge", request, MobileMoneyGatewayResponseDto.class);
        MobileMoneyGatewayResponseDto body = response.getBody();
        if (body == null) {

            return new MobileMoneyChargeResult(false, null, "Empty gateway response");
        }
        if ("SUCCESS".equalsIgnoreCase(body.status())) {

            return new MobileMoneyChargeResult(true, body.reference(), null);
        }
        String reason = body.message() != null ? body.message() : "Gateway returned non-success status";

        return new MobileMoneyChargeResult(false, body.reference(), reason);
    }

    public record MobileMoneyGatewayResponseDto(String status, String reference, String message) {

    }

}
