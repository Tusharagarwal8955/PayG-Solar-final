package com.sunking.payg.dto.request;

import jakarta.validation.constraints.NotNull;

public record AssignDeviceRequest(@NotNull Long customerId) {

}
