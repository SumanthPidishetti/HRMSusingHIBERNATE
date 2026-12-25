package com.hibernate;

import java.util.Scanner;

public class EmployeeDelete {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public EmployeeDelete() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public EmployeeDelete(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void deleteOperation() {
        System.out.print("Enter Employee ID to delete: ");
        String id = sc.nextLine().trim().toUpperCase();
        if (id.isEmpty()) {
            System.out.println("Employee ID cannot be empty.");
            return;
        }
        boolean deleted = dao.deleteById(id);
        if (deleted) {
            System.out.println("Employee " + id + " deleted successfully.");
        } else {
            System.out.println("No employee found with ID: " + id);
        }
    }
}
