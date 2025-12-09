package com.hr.management.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalaryTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String employeeId;

    @Column(nullable = false)
    private String employeeName;

    @Column(nullable = false)
    private Integer gradeRank;

    @Column(nullable = false)
    private Double amountPaid;

    @Column(nullable = false)
    private LocalDateTime paidAt;

    @Column(nullable = false)
    private String paymentMonth; // e.g., "2025-11"
}
