package com.hr.management.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "company_account")
@Getter @Setter @NoArgsConstructor
public class CompanyAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String accountNumber = "COMP001";

    private Double balance = 0.0;
}
