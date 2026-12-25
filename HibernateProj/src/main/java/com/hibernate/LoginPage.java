package com.hibernate;

import java.util.Scanner;

public class LoginPage {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public LoginPage() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public LoginPage(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void login() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Login Menu ---");
            System.out.println("1. Sign In");
            System.out.println("2. Back to Main Menu");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter Employee ID (e.g. EMP001): ");
                    String id = sc.nextLine().trim().toUpperCase();
                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();

                    Employee emp = dao.authenticate(id, password);
                    if (emp == null) {
                        System.out.println("Invalid employee ID or password.");
                    } else if ("HR".equalsIgnoreCase(emp.getRole())) {
                        System.out.println("Welcome, " + emp.getFirstName() + " (HR Portal)");
                        new HROperations(dao, sc).Hr();
                    } else {
                        System.out.println("Welcome, " + emp.getFirstName() + " (Employee Portal)");
                        new EmployeeOperations(dao, sc).EmployeeOperation(id);
                    }
                    break;
                case "2":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        }
    }
}
