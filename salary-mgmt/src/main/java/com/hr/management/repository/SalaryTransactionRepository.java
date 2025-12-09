package com.hr.management.repository;

import com.hr.management.entity.SalaryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SalaryTransactionRepository extends JpaRepository<SalaryTransaction, Long> {

    @Query("SELECT COALESCE(SUM(t.amountPaid), 0) FROM SalaryTransaction t")
    Double getTotalPaidAllTime();

    List<SalaryTransaction> findByPaymentMonth(String paymentMonth);

    boolean existsByPaymentMonth(String currentMonth);
}
