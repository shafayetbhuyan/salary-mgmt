package com.hr.management.controller;

import com.hr.management.entity.Grade;
import com.hr.management.repository.GradeRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    @Autowired private GradeRepository gradeRepo;

    @GetMapping
    public List<Grade> getAll() {
        return gradeRepo.findAll();
    }

    @GetMapping("/rank/{rank}")
    public ResponseEntity<Grade> getByRank(@PathVariable Integer rank) {
        if (rank < 1 || rank > 6) {
            return ResponseEntity.badRequest().body(null);
        }
        return gradeRepo.findByRank(rank)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Grade grade) {
        if (grade.getRank() == null || grade.getRank() < 1 || grade.getRank() > 6) {
            return ResponseEntity.badRequest().body("Rank must be between 1 and 6");
        }
        if (gradeRepo.findByRank(grade.getRank()).isPresent()) {
            return ResponseEntity.badRequest().body("Grade with rank " + grade.getRank() + " already exists");
        }
        return ResponseEntity.ok(gradeRepo.save(grade));
    }

    @PutMapping("/rank/{rank}")
    public ResponseEntity<?> updateBasic(@PathVariable Integer rank, @RequestBody Double basicSalary) {
        if (rank < 1 || rank > 6 || basicSalary == null || basicSalary < 0) {
            return ResponseEntity.badRequest().body("Invalid rank or salary");
        }
        return gradeRepo.findByRank(rank).map(grade -> {
            grade.setBasicSalary(basicSalary);
            return ResponseEntity.ok(gradeRepo.save(grade));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/rank/{rank}")
    public ResponseEntity<?> delete(@PathVariable Integer rank) {
        return ResponseEntity.badRequest().body("Cannot delete grades. They are system-defined.");
    }
}
