package com.sunking.payg.integration.gateway;

public record MobileMoneyChargeResult(boolean success, String providerReference, String failureReason) {

}
