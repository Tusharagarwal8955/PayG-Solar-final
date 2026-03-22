package com.sunking.payg.domain;

/**
 * Runtime state of a physical device from the PAYG policy perspective.
 */
public enum DeviceStatus {

    /**
     * Not assigned / paid off / decommissioned — device should not deliver service.
     */
    INACTIVE,

    /**
     * Assigned and customer is within payment terms (or just unlocked after pay).
     */
    ACTIVE,

    /**
     * Missed payment beyond grace — device must be blocked at firmware / ops level.
     */
    LOCKED
}
