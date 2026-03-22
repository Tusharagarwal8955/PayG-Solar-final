package com.sunking.payg.service;

import com.sunking.payg.domain.*;
import com.sunking.payg.dto.ApiMapper;
import com.sunking.payg.dto.response.PaymentResponse;
import com.sunking.payg.messaging.PaymentEvent;
import com.sunking.payg.messaging.PaymentEventPublisher;
import com.sunking.payg.messaging.PaymentEventType;
import com.sunking.payg.repository.CustomerRepository;
import com.sunking.payg.repository.DeviceAssignmentRepository;
import com.sunking.payg.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class PaymentTransactionalHelper {

    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final DeviceAssignmentRepository deviceAssignmentRepository;
    private final PaymentEventPublisher paymentEventPublisher;

    public PaymentTransactionalHelper(PaymentRepository paymentRepository, CustomerRepository customerRepository, DeviceAssignmentRepository deviceAssignmentRepository, PaymentEventPublisher paymentEventPublisher) {

        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.deviceAssignmentRepository = deviceAssignmentRepository;
        this.paymentEventPublisher = paymentEventPublisher;
    }

    @Transactional
    public Payment createPending(Long customerId, Long assignmentId, BigDecimal amount, String idempotencyKey) {

        Customer customerRef = customerRepository.getReferenceById(customerId);
        DeviceAssignment assignmentRef = deviceAssignmentRepository.getReferenceById(assignmentId);

        Payment payment = Payment.builder().customer(customerRef).deviceAssignment(assignmentRef).amount(amount).paidAt(Instant.now()).status(PaymentRecordStatus.PENDING).idempotencyKey(idempotencyKey).build();
        return paymentRepository.save(payment);
    }

    @Transactional
    public PaymentResponse finalizeSuccess(Long paymentId, String gatewayReference, ZoneId businessZone) {

        Payment payment = paymentRepository.findByIdWithAssociations(paymentId).orElseThrow(() -> new IllegalStateException("Payment not found: " + paymentId));
        payment.setStatus(PaymentRecordStatus.SUCCESS);
        payment.setGatewayReference(gatewayReference);

        DeviceAssignment assignment = payment.getDeviceAssignment();
        Device device = assignment.getDevice();
        BigDecimal credit = payment.getAmount().min(assignment.getRemainingBalance());
        assignment.setAmountPaid(assignment.getAmountPaid().add(credit));
        assignment.setRemainingBalance(assignment.getRemainingBalance().subtract(credit));

        LocalDate payDate = payment.getPaidAt().atZone(businessZone).toLocalDate();
        assignment.setNextDueDate(nextDueAfterPayment(payDate, assignment.getPaymentPlan()));

        device.setStatus(DeviceStatus.ACTIVE);
        assignment.setLockedAt(null);

        if (assignment.getRemainingBalance().compareTo(BigDecimal.ZERO) <= 0) {

            assignment.setReleasedAt(Instant.now());
            device.setStatus(DeviceStatus.INACTIVE);
        }

        schedulePaymentEventAfterCommit(payment, PaymentEventType.PAYMENT_SUCCEEDED, gatewayReference, null);

        return ApiMapper.toPayment(payment);
    }

    @Transactional
    public PaymentResponse finalizeFailure(Long paymentId, String failureReason) {

        Payment payment = paymentRepository.findByIdWithAssociations(paymentId).orElseThrow(() -> new IllegalStateException("Payment not found: " + paymentId));
        payment.setStatus(PaymentRecordStatus.FAILED);
        payment.setFailureReason(failureReason);

        schedulePaymentEventAfterCommit(payment, PaymentEventType.PAYMENT_FAILED, null, failureReason);

        return ApiMapper.toPayment(payment);
    }

    /**
     * Publish only after DB commit so consumers never see stale reads.
     */
    private void schedulePaymentEventAfterCommit(Payment payment, PaymentEventType eventType, String gatewayReference, String failureReason) {

        final Long paymentId = payment.getId();
        final Long customerId = payment.getCustomer().getId();
        final Long assignmentId = payment.getDeviceAssignment().getId();
        final BigDecimal amount = payment.getAmount();
        final Instant occurredAt = payment.getPaidAt();
        final String idempotencyKey = payment.getIdempotencyKey();
        final PaymentEventType type = eventType;
        final String gatewayRef = gatewayReference;
        final String failReason = failureReason;

        Runnable publish = () -> paymentEventPublisher.publish(new PaymentEvent(type, paymentId, customerId, assignmentId, amount, occurredAt, idempotencyKey, gatewayRef, failReason));

        if (TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

                @Override
                public void afterCommit() {

                    publish.run();
                }
            });
        } else {

            publish.run();
        }
    }

    private static LocalDate nextDueAfterPayment(LocalDate paymentDate, PaymentPlanType plan) {

        if (plan == PaymentPlanType.DAILY) {

            return paymentDate.plusDays(1);
        }

        return paymentDate.plusWeeks(1);
    }

}
