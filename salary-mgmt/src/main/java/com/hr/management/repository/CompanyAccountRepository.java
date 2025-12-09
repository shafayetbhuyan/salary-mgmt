package com.hr.management.repository;

import com.hr.management.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanyAccountRepository extends JpaRepository<CompanyAccount, Long> {
    Optional<CompanyAccount> findByAccountNumber(String accountNumber);
}
