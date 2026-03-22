package com.sunking.payg.service;

import com.sunking.payg.domain.Device;
import com.sunking.payg.domain.DeviceAssignment;
import com.sunking.payg.domain.DeviceStatus;
import com.sunking.payg.repository.DeviceAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Service
public class DeviceLockingService {

    private final DeviceAssignmentRepository deviceAssignmentRepository;

    public DeviceLockingService(DeviceAssignmentRepository deviceAssignmentRepository) {

        this.deviceAssignmentRepository = deviceAssignmentRepository;
    }

    /**
     * Lock devices when the customer is past {@code nextDueDate} by more than {@code graceDaysAfterDue} days.
     */
    @Transactional
    public void lockOverdueAssignments(ZoneId businessZone) {

        LocalDate today = LocalDate.now(businessZone);
        for (DeviceAssignment assignment : deviceAssignmentRepository.findOpenAssignmentsWithDeviceAndCustomer()) {

            Device device = assignment.getDevice();
            if (device.getStatus() == DeviceStatus.LOCKED) {

                continue;
            }
            if (assignment.getRemainingBalance().signum() <= 0) {

                continue;
            }
            if (!today.isAfter(assignment.getNextDueDate())) {

                continue;
            }
            long daysPastDue = ChronoUnit.DAYS.between(assignment.getNextDueDate(), today);
            if (daysPastDue <= assignment.getGraceDaysAfterDue()) {

                continue;
            }
            device.setStatus(DeviceStatus.LOCKED);
            assignment.setLockedAt(Instant.now());
        }
    }

}
