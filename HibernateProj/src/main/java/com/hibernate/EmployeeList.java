package com.hibernate;

import java.util.List;

public class EmployeeList {

    private final EmployeeDAO dao;

    public EmployeeList() {
        this(new EmployeeDAO());
    }

    public EmployeeList(EmployeeDAO dao) {
        this.dao = dao;
    }

    public void AllEmployees() {
        List<Employee> list = dao.findAll();
        if (list.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("\nTotal Employees: " + list.size());
        for (Employee emp : list) {
            System.out.println(emp);
        }
    }
}
