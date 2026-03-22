package com.sunking.payg.dto.response;

import com.sunking.payg.domain.DeviceStatus;
import com.sunking.payg.domain.PaymentPlanType;

import java.math.BigDecimal;
import java.time.Instant;

public record DeviceResponse(Long id, String serialNumber, String model, BigDecimal totalCost,
                             PaymentPlanType paymentPlan, BigDecimal installmentAmount, int graceDaysAfterDue,
                             DeviceStatus status, Instant createdAt) {

}
