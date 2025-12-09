package com.hr.management.service;

import com.hr.management.dto.*;
import com.hr.management.entity.*;
import com.hr.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SalaryService {

    @Autowired
    private GradeRepository gradeRepo;
    @Autowired
    private EmployeeRepository empRepo;
    @Autowired
    private BankAccountRepository bankRepo;
    @Autowired
    private CompanyAccountRepository companyRepo;
    @Autowired
    private SalaryTransactionRepository salaryTxRepo;

    @Transactional
    public List<SalarySheetDTO> calculateSalaries(Double lowestBasic) {

        for (int rank = 6; rank >= 1; rank--) {
            final Double basic = lowestBasic + (6 - rank) * 5000;
            final int finalRank = rank;

            gradeRepo.findByRank(rank).ifPresentOrElse(
                    g -> g.setBasicSalary(basic),
                    () -> gradeRepo.save(Grade.builder()
                            .rank(finalRank)
                            .basicSalary(basic)
                            .build())
            );
        }

        List<SalarySheetDTO> sheet = new ArrayList<>();
        List<Employee> employees = empRepo.findAll();

        for (Employee emp : employees) {
            Grade grade = gradeRepo.findByRank(emp.getGradeRank())
                    .orElseThrow(() -> new RuntimeException("Grade not found for rank: " + emp.getGradeRank()));

            Double basic = grade.getBasicSalary();
            Double houseRent = basic * 0.20;
            Double medical = basic * 0.15;
            Double total = basic + houseRent + medical;

            SalarySheetDTO dto = new SalarySheetDTO();
            dto.setEmployeeId(emp.getEmployeeId());
            dto.setName(emp.getName());
            dto.setGradeRank(emp.getGradeRank());
            dto.setBasic(basic);
            dto.setHouseRent(houseRent);
            dto.setMedical(medical);
            dto.setTotalSalary(total);
            sheet.add(dto);
        }
        return sheet;
    }

    @Transactional
    public String paySalaries(Double lowestBasic, Double initialBalance) {
        CompanyAccount company = companyRepo.findByAccountNumber("COMP001")
                .orElseGet(() -> {
                    CompanyAccount acc = new CompanyAccount();
                    acc.setAccountNumber("COMP001");
                    acc.setBalance(0.0);
                    return companyRepo.save(acc);
                });
        company.setBalance(initialBalance);
        companyRepo.save(company);

        List<SalarySheetDTO> sheet = calculateSalaries(lowestBasic);
        double totalPaid = 0;
        String currentMonth = java.time.YearMonth.now().toString(); // "2025-11"

        boolean alreadyPaid = salaryTxRepo.existsByPaymentMonth(currentMonth);
        if (alreadyPaid) {
            return "Salary for month " + currentMonth + " has already been paid.";
        }

        for (SalarySheetDTO dto : sheet) {
            if (company.getBalance() < dto.getTotalSalary()) {
                return "Insufficient funds after paying " + sheet.indexOf(dto) + " employees. Paid: " + totalPaid + ". Need: " + dto.getTotalSalary() + " more.";
            }

            Employee emp = empRepo.findByEmployeeId(dto.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found: " + dto.getEmployeeId()));

            BankAccount bank = emp.getBankAccount();
            if (bank == null) {
                throw new RuntimeException("Employee " + emp.getName() + " has no bank account");
            }

            // Transfer
            bank.setBalance(bank.getBalance() + dto.getTotalSalary());
            company.setBalance(company.getBalance() - dto.getTotalSalary());
            totalPaid += dto.getTotalSalary();

            bankRepo.save(bank);

            // Record transaction
            SalaryTransaction tx = SalaryTransaction.builder()
                    .employeeId(emp.getEmployeeId())
                    .employeeName(emp.getName())
                    .gradeRank(emp.getGradeRank())
                    .amountPaid(dto.getTotalSalary())
                    .paidAt(java.time.LocalDateTime.now())
                    .paymentMonth(currentMonth)
                    .build();
            salaryTxRepo.save(tx);
        }

        companyRepo.save(company);
        return "Salary paid successfully for " + sheet.size() + " employees. Total: " + totalPaid + ", Remaining: " + company.getBalance();
    }

    @Transactional
    public String addFunds(Double amount) {
        CompanyAccount company = companyRepo.findByAccountNumber("COMP001").orElseThrow();
        company.setBalance(company.getBalance() + amount);
        companyRepo.save(company);
        return "Funds added. New balance: " + company.getBalance();
    }

    public CompanyAccount getCompanyAccount() {
        return companyRepo.findByAccountNumber("COMP001").orElse(null);
    }

    public SummaryResponse getSummary() {
        CompanyAccount company = companyRepo.findByAccountNumber("COMP001").orElse(null);
        Double totalPaid = salaryTxRepo.getTotalPaidAllTime();
        Long txCount = salaryTxRepo.count();

        String lastMonth = salaryTxRepo.findAll().stream()
                .map(SalaryTransaction::getPaymentMonth)
                .max(String::compareTo)
                .orElse("N/A");

        SummaryResponse resp = new SummaryResponse();
        resp.setTotalPaidAllTime(totalPaid != null ? totalPaid : 0.0);
        resp.setCompanyRemainingBalance(company != null ? company.getBalance() : 0.0);
        resp.setTotalEmployeesPaid(txCount.intValue());
        resp.setLastPaymentMonth(lastMonth);
        return resp;
    }

}
