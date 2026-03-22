package com.sunking.payg.dto.request;

import com.sunking.payg.domain.PaymentPlanType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegisterDeviceRequest(@NotBlank @Size(max = 64) String serialNumber, @Size(max = 120) String model,
                                    @NotNull @DecimalMin("0.01") BigDecimal totalCost,
                                    @NotNull PaymentPlanType paymentPlan,
                                    @NotNull @DecimalMin("0.01") BigDecimal installmentAmount,
                                    Integer graceDaysAfterDue) {

}
