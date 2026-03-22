package com.sunking.payg.domain;

/**
 * Lifecycle of a payment row after we talk to the (mock) mobile-money gateway.
 */
public enum PaymentRecordStatus {

    PENDING,
    SUCCESS,
    FAILED
}
