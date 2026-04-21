package com.example.salary.model;

public class SalarySummary {
    private int employeeCount;
    private double totalSalary;
    private double averageSalary;

    public SalarySummary() {
    }

    public SalarySummary(int employeeCount, double totalSalary, double averageSalary) {
        this.employeeCount = employeeCount;
        this.totalSalary = totalSalary;
        this.averageSalary = averageSalary;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(int employeeCount) {
        this.employeeCount = employeeCount;
    }

    public double getTotalSalary() {
        return totalSalary;
    }

    public void setTotalSalary(double totalSalary) {
        this.totalSalary = totalSalary;
    }

    public double getAverageSalary() {
        return averageSalary;
    }

    public void setAverageSalary(double averageSalary) {
        this.averageSalary = averageSalary;
    }
}
