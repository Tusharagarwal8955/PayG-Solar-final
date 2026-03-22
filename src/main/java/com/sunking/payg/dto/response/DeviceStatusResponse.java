package com.sunking.payg.dto.response;

import com.sunking.payg.domain.DeviceStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DeviceStatusResponse(Long deviceId, String serialNumber, DeviceStatus deviceStatus,
                                   Long activeAssignmentId, BigDecimal remainingBalance, LocalDate nextDueDate,
                                   Instant lockedAt) {

}
