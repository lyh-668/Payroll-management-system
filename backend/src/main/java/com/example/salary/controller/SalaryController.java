package com.example.salary.controller;

import com.example.salary.model.EmployeeSalary;
import com.example.salary.model.SalarySummary;
import com.example.salary.service.SalaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/salaries")
@CrossOrigin(origins = "*")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @GetMapping
    public List<EmployeeSalary> list(@RequestParam(required = false) String department) {
        return salaryService.findAll(Optional.ofNullable(department));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody EmployeeSalary employeeSalary) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(salaryService.create(employeeSalary));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody EmployeeSalary employeeSalary) {
        try {
            EmployeeSalary updated = salaryService.update(id, employeeSalary);
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("记录不存在"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!salaryService.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("记录不存在"));
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public SalarySummary summary() {
        return salaryService.summary();
    }

    private Map<String, String> error(String message) {
        Map<String, String> result = new HashMap<>();
        result.put("message", message);
        return result;
    }
}
