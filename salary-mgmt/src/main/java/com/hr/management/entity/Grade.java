package com.hr.management.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grades")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name= "ranking", nullable = false, unique = true)
    private Integer rank; // 1 = highest, 6 = lowest

    private Double basicSalary;
}
