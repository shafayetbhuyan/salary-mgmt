package com.hr.management.dto;

import lombok.Data;

@Data
public class SummaryResponse {
    private Double totalPaidAllTime;
    private Double companyRemainingBalance;
    private Integer totalEmployeesPaid;
    private String lastPaymentMonth;
}
