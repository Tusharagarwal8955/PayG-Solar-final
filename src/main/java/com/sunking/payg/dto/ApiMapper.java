package com.sunking.payg.dto;

import com.sunking.payg.domain.Customer;
import com.sunking.payg.domain.Device;
import com.sunking.payg.domain.Payment;
import com.sunking.payg.dto.response.CustomerResponse;
import com.sunking.payg.dto.response.DeviceResponse;
import com.sunking.payg.dto.response.PageResponse;
import com.sunking.payg.dto.response.PaymentResponse;
import org.springframework.data.domain.Page;

public final class ApiMapper {

    private ApiMapper() {
    }

    public static CustomerResponse toCustomer(Customer c) {

        return new CustomerResponse(c.getId(), c.getFirstName(), c.getLastName(), c.getEmail(), c.getPhone(), c.getCreatedAt());
    }

    public static DeviceResponse toDevice(Device d) {

        return new DeviceResponse(d.getId(), d.getSerialNumber(), d.getModel(), d.getTotalCost(), d.getPaymentPlan(), d.getInstallmentAmount(), d.getGraceDaysAfterDue(), d.getStatus(), d.getCreatedAt());
    }

    public static PaymentResponse toPayment(Payment p) {

        return new PaymentResponse(p.getId(), p.getCustomer().getId(), p.getDeviceAssignment().getId(), p.getAmount(), p.getPaidAt(), p.getStatus(), p.getGatewayReference(), p.getFailureReason());
    }

    public static <T, R> PageResponse<R> toPage(Page<T> page, java.util.function.Function<T, R> mapper) {

        return new PageResponse<>(page.map(mapper).getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast());
    }

}
