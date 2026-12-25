package com.hibernate;

import java.util.Scanner;

public class SearchId {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public SearchId() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public SearchId(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void search() {
        System.out.print("Enter Employee ID to search: ");
        String id = sc.nextLine().trim().toUpperCase();
        search(id);
    }

    public void search(String id) {
        Employee emp = dao.findById(id);
        if (emp == null) {
            System.out.println("No employee found with ID: " + id);
        } else {
            System.out.println(emp);
        }
    }
}
