package com.sunking.payg.repository;

import com.sunking.payg.domain.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            SELECT DISTINCT p FROM Payment p
            JOIN FETCH p.customer
            JOIN FETCH p.deviceAssignment a
            JOIN FETCH a.device
            WHERE p.idempotencyKey = :key
            """)
    Optional<Payment> findByIdempotencyKey(@Param("key") String idempotencyKey);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.customer
            JOIN FETCH p.deviceAssignment a
            JOIN FETCH a.device
            WHERE p.id = :id
            """)
    Optional<Payment> findByIdWithAssociations(@Param("id") Long id);

    /**
     * Sort comes from {@link Pageable} (e.g. {@code ?sort=paidAt,desc} or {@code ?sort=amount,asc}).
     */
    Page<Payment> findByCustomer_Id(Long customerId, Pageable pageable);
}




