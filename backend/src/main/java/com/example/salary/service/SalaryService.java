package com.example.salary.service;

import com.example.salary.model.EmployeeSalary;
import com.example.salary.model.SalarySummary;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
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
    private final DateTimeFormatter yearMonthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");

    @PostConstruct
    public void initDemoData() {
        String currentMonth = YearMonth.now().format(yearMonthFormatter);
        create(new EmployeeSalary(null, "张三", "研发部", currentMonth, 12000D, 2000D, 300D));
        create(new EmployeeSalary(null, "李四", "市场部", currentMonth, 9000D, 1200D, 100D));
    }

    public List<EmployeeSalary> findAll(Optional<String> department, Optional<String> yearMonth) {
        List<EmployeeSalary> all = new ArrayList<>(salaryStore.values());
        List<EmployeeSalary> filtered = all.stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .collect(Collectors.toList());
        
        if (department.isPresent() && !department.get().trim().isEmpty()) {
            String dep = department.get().trim();
            filtered = filtered.stream()
                    .filter(item -> dep.equals(item.getDepartment()))
                    .collect(Collectors.toList());
        }
        
        if (yearMonth.isPresent() && !yearMonth.get().trim().isEmpty()) {
            String ym = yearMonth.get().trim();
            filtered = filtered.stream()
                    .filter(item -> ym.equals(item.getYearMonth()))
                    .collect(Collectors.toList());
        }
        
        return filtered;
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

    public SalarySummary summary(Optional<String> yearMonth) {
        List<EmployeeSalary> all = new ArrayList<>(salaryStore.values());
        List<EmployeeSalary> filtered = all;
        
        if (yearMonth.isPresent() && !yearMonth.get().trim().isEmpty()) {
            String ym = yearMonth.get().trim();
            filtered = all.stream()
                    .filter(item -> ym.equals(item.getYearMonth()))
                    .collect(Collectors.toList());
        }
        
        int count = filtered.size();
        double total = filtered.stream().mapToDouble(EmployeeSalary::getActualSalary).sum();
        double average = count == 0 ? 0D : total / count;
        return new SalarySummary(count, total, average);
    }

    public List<String> getAvailableYearMonths() {
        List<EmployeeSalary> all = new ArrayList<>(salaryStore.values());
        return all.stream()
                .map(EmployeeSalary::getYearMonth)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<EmployeeSalary> copyPreviousMonth(String targetYearMonth) {
        String previousYearMonth = getPreviousYearMonth(targetYearMonth);
        if (previousYearMonth == null) {
            throw new IllegalArgumentException("无效的年月格式");
        }

        List<EmployeeSalary> previousMonthData = findAll(Optional.empty(), Optional.of(previousYearMonth));
        if (previousMonthData.isEmpty()) {
            throw new IllegalArgumentException("上月数据不存在");
        }

        List<EmployeeSalary> currentMonthData = findAll(Optional.empty(), Optional.of(targetYearMonth));
        if (!currentMonthData.isEmpty()) {
            throw new IllegalArgumentException("当月数据已存在");
        }

        List<EmployeeSalary> copiedData = new ArrayList<>();
        for (EmployeeSalary emp : previousMonthData) {
            EmployeeSalary copied = new EmployeeSalary(
                null,
                emp.getName(),
                emp.getDepartment(),
                targetYearMonth,
                emp.getBaseSalary(),
                emp.getBonus(),
                emp.getDeduction()
            );
            copiedData.add(create(copied));
        }

        return copiedData;
    }

    private String getPreviousYearMonth(String yearMonth) {
        try {
            YearMonth ym = YearMonth.parse(yearMonth, yearMonthFormatter);
            return ym.minusMonths(1).format(yearMonthFormatter);
        } catch (Exception e) {
            return null;
        }
    }

    private void validate(EmployeeSalary employeeSalary) {
        if (employeeSalary.getName() == null || employeeSalary.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (employeeSalary.getDepartment() == null || employeeSalary.getDepartment().trim().isEmpty()) {
            throw new IllegalArgumentException("部门不能为空");
        }
        if (employeeSalary.getYearMonth() == null || employeeSalary.getYearMonth().trim().isEmpty()) {
            throw new IllegalArgumentException("年月不能为空");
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
