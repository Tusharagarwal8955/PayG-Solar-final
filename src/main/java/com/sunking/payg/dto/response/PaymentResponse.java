package com.sunking.payg.dto.response;

import com.sunking.payg.domain.PaymentRecordStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(Long id, Long customerId, Long deviceAssignmentId, BigDecimal amount, Instant paidAt,
                              PaymentRecordStatus status, String gatewayReference, String failureReason) {

}
