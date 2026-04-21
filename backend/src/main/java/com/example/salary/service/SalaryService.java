package com.example.salary.service;

import com.example.salary.model.EmployeeSalary;
import com.example.salary.model.SalarySummary;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class SalaryService {
    private final ConcurrentHashMap<Long, EmployeeSalary> salaryStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @PostConstruct
    public void initDemoData() {
        create(new EmployeeSalary(null, "张三", "研发部", 12000D, 2000D, 300D));
        create(new EmployeeSalary(null, "李四", "市场部", 9000D, 1200D, 100D));
    }

    public List<EmployeeSalary> findAll(Optional<String> department) {
        List<EmployeeSalary> all = new ArrayList<>(salaryStore.values());
        if (!department.isPresent() || department.get().trim().isEmpty()) {
            return all.stream()
                    .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                    .collect(Collectors.toList());
        }
        String dep = department.get().trim();
        return all.stream()
                .filter(item -> dep.equals(item.getDepartment()))
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .collect(Collectors.toList());
    }

    public EmployeeSalary create(EmployeeSalary employeeSalary) {
        validate(employeeSalary);
        long id = idGenerator.incrementAndGet();
        employeeSalary.setId(id);
        salaryStore.put(id, employeeSalary);
        return employeeSalary;
    }

    public EmployeeSalary update(Long id, EmployeeSalary employeeSalary) {
        validate(employeeSalary);
        if (!salaryStore.containsKey(id)) {
            return null;
        }
        employeeSalary.setId(id);
        salaryStore.put(id, employeeSalary);
        return employeeSalary;
    }

    public boolean delete(Long id) {
        return salaryStore.remove(id) != null;
    }

    public SalarySummary summary() {
        List<EmployeeSalary> all = new ArrayList<>(salaryStore.values());
        int count = all.size();
        double total = all.stream().mapToDouble(EmployeeSalary::getActualSalary).sum();
        double average = count == 0 ? 0D : total / count;
        return new SalarySummary(count, total, average);
    }

    private void validate(EmployeeSalary employeeSalary) {
        if (employeeSalary.getName() == null || employeeSalary.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (employeeSalary.getDepartment() == null || employeeSalary.getDepartment().trim().isEmpty()) {
            throw new IllegalArgumentException("部门不能为空");
        }
        if (employeeSalary.getBaseSalary() == null || employeeSalary.getBaseSalary() < 0) {
            throw new IllegalArgumentException("基本工资必须大于等于0");
        }
        if (employeeSalary.getBonus() == null || employeeSalary.getBonus() < 0) {
            throw new IllegalArgumentException("奖金必须大于等于0");
        }
        if (employeeSalary.getDeduction() == null || employeeSalary.getDeduction() < 0) {
            throw new IllegalArgumentException("扣款必须大于等于0");
        }
    }
}
