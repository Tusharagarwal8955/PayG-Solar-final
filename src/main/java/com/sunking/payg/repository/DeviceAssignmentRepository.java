package com.sunking.payg.repository;

import com.sunking.payg.domain.DeviceAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DeviceAssignmentRepository extends JpaRepository<DeviceAssignment, Long> {

    Optional<DeviceAssignment> findByDevice_IdAndReleasedAtIsNull(Long deviceId);

    Optional<DeviceAssignment> findByCustomer_IdAndReleasedAtIsNull(Long customerId);

    /**
     * Open contracts still carrying a balance — candidates for lock evaluation.
     * JOIN FETCH avoids N+1 when we read device + customer in the scheduler.
     */
    @Query("""
            SELECT DISTINCT a FROM DeviceAssignment a
            JOIN FETCH a.device
            JOIN FETCH a.customer
            WHERE a.releasedAt IS NULL
              AND a.remainingBalance > 0
            """)
    List<DeviceAssignment> findOpenAssignmentsWithDeviceAndCustomer();
}
