package com.sunking.payg.integration.gateway;

import java.math.BigDecimal;

public record MobileMoneyChargeRequest(BigDecimal amount, String customerPhone, String idempotencyKey) {

}
