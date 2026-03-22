package com.sunking.payg.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "devices",
        uniqueConstraints = @UniqueConstraint(name = "uq_devices_serial", columnNames = "serial_number")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "serial_number", nullable = false, length = 64)
    private String serialNumber;

    @Column(length = 120)
    private String model;

    @Column(name = "total_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_plan", nullable = false, length = 20)
    private PaymentPlanType paymentPlan;

    @Column(name = "installment_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal installmentAmount;

    @Column(name = "grace_days_after_due", nullable = false)
    private int graceDaysAfterDue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeviceStatus status;

}
