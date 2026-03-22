package com.sunking.payg.mock;

import com.sunking.payg.integration.gateway.MobileMoneyChargeRequest;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates a mobile-money PSP. Hidden from Swagger so it does not clutter the main API surface.
 */
@Hidden
@RestController
@RequestMapping("/mock/mobile-money")
public class MockMobileMoneyController {

    @PostMapping("/charge")
    public ResponseEntity<MockChargeResponse> charge(@RequestBody MobileMoneyChargeRequest body, @RequestHeader(value = "X-Mock-Fail", required = false) String forceFail) {

        if ("true".equalsIgnoreCase(forceFail)) {

            return ResponseEntity.status(503).body(new MockChargeResponse("FAILED", null, "Provider unavailable"));
        }
        if (ThreadLocalRandom.current().nextInt(100) < 8) {

            return ResponseEntity.status(503).build();
        }

        String ref = "MM-" + UUID.randomUUID();
        return ResponseEntity.ok(new MockChargeResponse("SUCCESS", ref, null));
    }

    public record MockChargeResponse(String status, String reference, String message) {

    }

}
