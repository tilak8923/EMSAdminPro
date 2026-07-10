package com.example.model;

public class Employee {
    private int empId;
    private String empName;
    private int deptId;
    private double salary;
    private String joinDate;

    public Employee(int empId, String empName, int deptId, double salary, String joinDate) {
        this.empId = empId;
        this.empName = empName;
        this.deptId = deptId;
        this.salary = salary;
        this.joinDate = joinDate;
    }
    public int getEmpId() { return empId; }
    public String getEmpName() { return empName; }
    public int getDeptId() { return deptId; }
    public double getSalary() { return salary; }
    public String getJoinDate() { return joinDate; }

    public void setEmpId(int empId) { this.empId = empId; }
    public void setEmpName(String empName) { this.empName = empName; }
    public void setDeptId(int deptId) { this.deptId = deptId; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }

    @Override
    public String toString() {
        return empId + " | " + empName + " | Dept ID: " + deptId + " | Salary: " + salary + " | Joined: " + joinDate;
    }
}