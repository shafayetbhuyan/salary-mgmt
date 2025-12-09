package com.hr.management.dto;

import lombok.Data;

@Data
public class SalarySheetDTO {
    private String employeeId;
    private String name;
    private Integer gradeRank;
    private Double basic;
    private Double houseRent;
    private Double medical;
    private Double totalSalary;
}