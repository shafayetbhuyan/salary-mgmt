package com.hr.management.repository;

import com.hr.management.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmployeeId(String employeeId);
    Optional<Employee> findByEmployeeId(String employeeId);
}
