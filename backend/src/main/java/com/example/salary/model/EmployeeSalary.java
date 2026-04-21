package com.example.salary.model;

public class EmployeeSalary {
    private Long id;
    private String name;
    private String department;
    private String yearMonth;
    private Double baseSalary;
    private Double bonus;
    private Double deduction;

    public EmployeeSalary() {
    }

    public EmployeeSalary(Long id, String name, String department, String yearMonth, Double baseSalary, Double bonus, Double deduction) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.yearMonth = yearMonth;
        this.baseSalary = baseSalary;
        this.bonus = bonus;
        this.deduction = deduction;
    }

    public Double getActualSalary() {
        double base = baseSalary != null ? baseSalary : 0D;
        double bonusVal = bonus != null ? bonus : 0D;
        double ded = deduction != null ? deduction : 0D;
        return base + bonusVal - ded;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(String yearMonth) {
        this.yearMonth = yearMonth;
    }

    public Double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(Double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public Double getBonus() {
        return bonus;
    }

    public void setBonus(Double bonus) {
        this.bonus = bonus;
    }

    public Double getDeduction() {
        return deduction;
    }

    public void setDeduction(Double deduction) {
        this.deduction = deduction;
    }
}
