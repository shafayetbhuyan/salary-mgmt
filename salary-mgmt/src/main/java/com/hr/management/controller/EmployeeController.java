package com.hr.management.controller;

import com.hr.management.entity.Employee;
import com.hr.management.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired private EmployeeRepository repo;

    @GetMapping
    public List<Employee> getAll() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Employee emp) {
        if (repo.existsByEmployeeId(emp.getEmployeeId())) {
            return ResponseEntity.badRequest().body("Employee ID already exists");
        }
        return ResponseEntity.ok(repo.save(emp));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(@PathVariable Long id, @Valid @RequestBody Employee emp) {
        return repo.findById(id)
                .map(existing -> {
                    emp.setId(id);
                    if (!existing.getEmployeeId().equals(emp.getEmployeeId()) && repo.existsByEmployeeId(emp.getEmployeeId())) {
                        throw new IllegalArgumentException("Employee ID already exists");
                    }
                    return ResponseEntity.ok(repo.save(emp));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return repo.findById(id)
                .map(emp -> {
                    repo.delete(emp);
                    return ResponseEntity.ok().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
