package com.sunking.payg.integration.gateway;

public interface MobileMoneyGateway {

    MobileMoneyChargeResult charge(MobileMoneyChargeRequest request);
}
