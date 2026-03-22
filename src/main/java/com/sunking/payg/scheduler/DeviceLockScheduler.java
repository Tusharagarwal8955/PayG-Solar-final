package com.sunking.payg.scheduler;

import com.sunking.payg.service.DeviceLockingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.ZoneId;

@Component
public class DeviceLockScheduler {

    private final DeviceLockingService deviceLockingService;
    private final ZoneId businessZone;

    public DeviceLockScheduler(DeviceLockingService deviceLockingService, @Value("${app.business.zone:UTC}") String businessZone) {

        this.deviceLockingService = deviceLockingService;
        this.businessZone = ZoneId.of(businessZone);
    }

    @Scheduled(cron = "${app.locking.cron}")
    public void lockOverdueDevices() {

        deviceLockingService.lockOverdueAssignments(businessZone);
    }

}
