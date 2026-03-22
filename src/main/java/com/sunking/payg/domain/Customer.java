package com.sunking.payg.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customers", uniqueConstraints = {@UniqueConstraint(name = "uq_customers_email", columnNames = "email"), @UniqueConstraint(name = "uq_customers_phone", columnNames = "phone")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 120)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 120)
    private String lastName;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(length = 64)
    private String phone;

}
