package com.hr.management.dto;

import lombok.Data;

@Data
public class PaySalaryRequest {
    private Double lowestBasic;
    private Double companyInitialBalance;
}