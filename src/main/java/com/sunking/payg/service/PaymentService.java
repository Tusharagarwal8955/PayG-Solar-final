package com.sunking.payg.service;

import com.sunking.payg.domain.DeviceAssignment;
import com.sunking.payg.domain.Payment;
import com.sunking.payg.dto.ApiMapper;
import com.sunking.payg.dto.request.CreatePaymentRequest;
import com.sunking.payg.dto.response.PageResponse;
import com.sunking.payg.dto.response.PaymentResponse;
import com.sunking.payg.exception.BusinessRuleException;
import com.sunking.payg.exception.ResourceNotFoundException;
import com.sunking.payg.integration.gateway.MobileMoneyChargeRequest;
import com.sunking.payg.integration.gateway.MobileMoneyChargeResult;
import com.sunking.payg.integration.gateway.MobileMoneyGateway;
import com.sunking.payg.repository.CustomerRepository;
import com.sunking.payg.repository.DeviceAssignmentRepository;
import com.sunking.payg.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import java.time.ZoneId;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final DeviceAssignmentRepository deviceAssignmentRepository;
    private final MobileMoneyGateway mobileMoneyGateway;
    private final PaymentTransactionalHelper paymentTransactionalHelper;
    private final ZoneId businessZone;

    public PaymentService(PaymentRepository paymentRepository, CustomerRepository customerRepository, DeviceAssignmentRepository deviceAssignmentRepository, MobileMoneyGateway mobileMoneyGateway, PaymentTransactionalHelper paymentTransactionalHelper, @Value("${app.business.zone:UTC}") String businessZone) {

        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
        this.deviceAssignmentRepository = deviceAssignmentRepository;
        this.mobileMoneyGateway = mobileMoneyGateway;
        this.paymentTransactionalHelper = paymentTransactionalHelper;
        this.businessZone = ZoneId.of(businessZone);
    }

    public PaymentResponse recordPayment(CreatePaymentRequest request) {

        return paymentRepository.findByIdempotencyKey(request.idempotencyKey()).map(ApiMapper::toPayment).orElseGet(() -> processNewPayment(request));
    }

    private PaymentResponse processNewPayment(CreatePaymentRequest request) {

        var customer = customerRepository.findById(request.customerId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        DeviceAssignment assignment = deviceAssignmentRepository.findByCustomer_IdAndReleasedAtIsNull(request.customerId()).orElseThrow(() -> new BusinessRuleException("Customer has no active device assignment"));

        Payment pending = paymentTransactionalHelper.createPending(customer.getId(), assignment.getId(), request.amount(), request.idempotencyKey());

        try {

            MobileMoneyChargeResult result = mobileMoneyGateway.charge(new MobileMoneyChargeRequest(request.amount(), customer.getPhone() != null ? customer.getPhone() : "", request.idempotencyKey()));

            if (result.success()) {

                return paymentTransactionalHelper.finalizeSuccess(pending.getId(), result.providerReference(), businessZone);
            }

            return paymentTransactionalHelper.finalizeFailure(pending.getId(), result.failureReason() != null ? result.failureReason() : "Gateway declined");
        } catch (RestClientException ex) {

            paymentTransactionalHelper.finalizeFailure(pending.getId(), ex.getMessage());
            throw new BusinessRuleException("Mobile money charge failed after retries: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> listForCustomer(Long customerId, Pageable pageable) {

        if (!customerRepository.existsById(customerId)) {

            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        Page<Payment> page = paymentRepository.findByCustomer_Id(customerId, pageable);
        return ApiMapper.toPage(page, ApiMapper::toPayment);
    }

}
