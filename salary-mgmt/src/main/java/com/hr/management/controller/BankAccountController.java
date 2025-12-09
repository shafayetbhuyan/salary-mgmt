package com.hr.management.controller;

import com.hr.management.entity.BankAccount;
import com.hr.management.entity.Employee;
import com.hr.management.repository.BankAccountRepository;
import com.hr.management.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank-accounts")
public class BankAccountController {

    @Autowired
    private BankAccountRepository bankRepo;
    @Autowired
    private EmployeeRepository empRepo;

    @GetMapping
    public List<BankAccount> getAll() {
        return bankRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BankAccount> getById(@PathVariable Long id) {
        return bankRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping("/{employeeId}/bank")
    public ResponseEntity<?> create( @Valid @RequestBody BankAccount bankAccount, @PathVariable Long employeeId  ) {
        if (bankAccount.getEmployee() == null || bankAccount.getEmployee().getId() == null) {
            return ResponseEntity.badRequest().body("Employee ID is required");
        }

        if (!employeeId.equals(bankAccount.getEmployee().getId())) {
            return ResponseEntity.badRequest().body("Invalid Employee ID");
        }

        if (bankRepo.findAll().stream()
                .anyMatch(ba -> ba.getAccountNumber().equals(bankAccount.getAccountNumber()))) {
            return ResponseEntity.badRequest().body("Account number already exists");
        }

        Employee employee = empRepo.findById(employeeId)
                .orElse(null);
        if (employee == null) {
            return ResponseEntity.badRequest().body("Employee not found");
        }

        if (employee.getBankAccount() != null) {
            return ResponseEntity.badRequest().body("Employee already has a bank account");
        }

        bankAccount.setEmployee(employee);
        BankAccount saved = bankRepo.save(bankAccount);

        employee.setBankAccount(saved);
        empRepo.save(employee);

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody BankAccount updated) {
        return bankRepo.findById(id).map(existing -> {
            if (!existing.getAccountNumber().equals(updated.getAccountNumber()) &&
                    bankRepo.findAll().stream().anyMatch(ba -> ba.getAccountNumber().equals(updated.getAccountNumber()))) {
                throw new IllegalArgumentException("Account number already in use");
            }

            updated.setId(id);
            updated.setEmployee(existing.getEmployee());
            return ResponseEntity.ok(bankRepo.save(updated));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return bankRepo.findById(id).map(account -> {
            Employee emp = account.getEmployee();
            if (emp != null) {
                emp.setBankAccount(null);
                empRepo.save(emp);
            }
            bankRepo.delete(account);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
