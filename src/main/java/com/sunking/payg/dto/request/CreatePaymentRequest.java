package com.sunking.payg.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreatePaymentRequest(@NotNull Long customerId, @NotNull @DecimalMin("0.01") BigDecimal amount,
                                   @NotBlank @Size(max = 128) String idempotencyKey) {

}
