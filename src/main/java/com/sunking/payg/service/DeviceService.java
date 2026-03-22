package com.sunking.payg.service;

import com.sunking.payg.domain.*;
import com.sunking.payg.dto.ApiMapper;
import com.sunking.payg.dto.request.AssignDeviceRequest;
import com.sunking.payg.dto.request.RegisterDeviceRequest;
import com.sunking.payg.dto.response.DeviceResponse;
import com.sunking.payg.dto.response.DeviceStatusResponse;
import com.sunking.payg.exception.BusinessRuleException;
import com.sunking.payg.exception.ResourceNotFoundException;
import com.sunking.payg.repository.CustomerRepository;
import com.sunking.payg.repository.DeviceAssignmentRepository;
import com.sunking.payg.repository.DeviceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final CustomerRepository customerRepository;
    private final DeviceAssignmentRepository deviceAssignmentRepository;
    private final ZoneId businessZone;

    public DeviceService(DeviceRepository deviceRepository, CustomerRepository customerRepository, DeviceAssignmentRepository deviceAssignmentRepository, @Value("${app.business.zone:UTC}") String businessZone) {

        this.deviceRepository = deviceRepository;
        this.customerRepository = customerRepository;
        this.deviceAssignmentRepository = deviceAssignmentRepository;
        this.businessZone = ZoneId.of(businessZone);
    }

    @Transactional
    public DeviceResponse register(RegisterDeviceRequest request) {

        int grace = Objects.requireNonNullElse(request.graceDaysAfterDue(), 3);
        if (grace < 0) {

            throw new BusinessRuleException("graceDaysAfterDue must be >= 0");
        }

        Device device = Device.builder().serialNumber(request.serialNumber()).model(request.model()).totalCost(request.totalCost()).paymentPlan(request.paymentPlan()).installmentAmount(request.installmentAmount()).graceDaysAfterDue(grace).status(DeviceStatus.INACTIVE).build();
        return ApiMapper.toDevice(deviceRepository.save(device));
    }

    @Transactional
    public DeviceResponse assign(Long deviceId, AssignDeviceRequest request) {

        Device device = deviceRepository.findById(deviceId).orElseThrow(() -> new ResourceNotFoundException("Device not found: " + deviceId));
        deviceAssignmentRepository.findByDevice_IdAndReleasedAtIsNull(deviceId).ifPresent(a -> {
            throw new BusinessRuleException("Device already has an active assignment");
        });

        Customer customer = customerRepository.findById(request.customerId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

        LocalDate today = LocalDate.now(businessZone);
        LocalDate firstDue = requestFirstDueDate(today, device.getPaymentPlan());

        DeviceAssignment assignment = DeviceAssignment.builder().customer(customer).device(device).assignedAt(Instant.now()).totalCost(device.getTotalCost()).installmentAmount(device.getInstallmentAmount()).paymentPlan(device.getPaymentPlan()).graceDaysAfterDue(device.getGraceDaysAfterDue()).amountPaid(BigDecimal.ZERO).remainingBalance(device.getTotalCost()).nextDueDate(firstDue).build();
        deviceAssignmentRepository.save(assignment);
        device.setStatus(DeviceStatus.ACTIVE);
        return ApiMapper.toDevice(device);
    }

    @Transactional(readOnly = true)
    public DeviceStatusResponse getStatus(Long deviceId) {

        Device device = deviceRepository.findById(deviceId).orElseThrow(() -> new ResourceNotFoundException("Device not found: " + deviceId));
        return deviceAssignmentRepository.findByDevice_IdAndReleasedAtIsNull(deviceId).map(a -> new DeviceStatusResponse(device.getId(), device.getSerialNumber(), device.getStatus(), a.getId(), a.getRemainingBalance(), a.getNextDueDate(), a.getLockedAt())).orElseGet(() -> new DeviceStatusResponse(device.getId(), device.getSerialNumber(), device.getStatus(), null, null, null, null));
    }

    private static LocalDate requestFirstDueDate(LocalDate assignDate, PaymentPlanType plan) {

        if (plan == PaymentPlanType.DAILY) {

            return assignDate.plusDays(1);
        }

        return assignDate.plusWeeks(1);
    }

}
