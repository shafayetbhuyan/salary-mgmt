package com.hr.management.controller;

import com.hr.management.dto.*;
import com.hr.management.entity.CompanyAccount;
import com.hr.management.entity.SalaryTransaction;
import com.hr.management.repository.CompanyAccountRepository;
import com.hr.management.repository.SalaryTransactionRepository;
import com.hr.management.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {

    @Autowired
    private SalaryService service;
    @Autowired
    CompanyAccountRepository companyRepo;
    @Autowired
    SalaryTransactionRepository salaryTxRepo;

    @PostMapping("/calculate")
    public List<SalarySheetDTO> calculate(@RequestBody PaySalaryRequest req) {
        return service.calculateSalaries(req.getLowestBasic());
    }

    @PostMapping("/pay")
    public ResponseEntity<String> pay(@RequestBody PaySalaryRequest req) {
        String result = service.paySalaries(req.getLowestBasic(), req.getCompanyInitialBalance());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/add-funds")
    public ResponseEntity<String> addFunds(@RequestBody AddFundsRequest req) {
        return ResponseEntity.ok(service.addFunds(req.getAmount()));
    }

    @GetMapping("/summary")
    public ResponseEntity<SummaryResponse> summary() {
        SummaryResponse summary = service.getSummary();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/summary/month")
    public ResponseEntity<?> summaryByMonth(@RequestParam String month) { // e.g., 2025-11
        List<SalaryTransaction> txs = salaryTxRepo.findByPaymentMonth(month);
        Double total = txs.stream().mapToDouble(SalaryTransaction::getAmountPaid).sum();

        java.util.Map<String, Object> resp = new java.util.HashMap<>();
        resp.put("paymentMonth", month);
        resp.put("totalPaid", total);
        resp.put("employeesPaid", txs.size());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/sheet")
    public List<SalarySheetDTO> sheet(@RequestParam Double lowestBasic) {
        return service.calculateSalaries(lowestBasic);
    }

    @GetMapping("/transaction")
    public List<SalaryTransaction> sheet() {
        return salaryTxRepo.findAll();
    }

}
