package com.hibernate;

import java.util.Scanner;

public class HROperations {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public HROperations() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public HROperations(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void Hr() {
        boolean active = true;
        while (active) {
            System.out.println("\n--- HR Portal ---");
            System.out.println("1. Register New Employee");
            System.out.println("2. Update Employee");
            System.out.println("3. Delete Employee");
            System.out.println("4. Show All Employees");
            System.out.println("5. Search Employee by ID");
            System.out.println("6. Logout");
            System.out.print("Select an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    new EmployeeRegistration(dao, sc).InsertOperation();
                    break;
                case "2":
                    new EmployeeUpdate(dao, sc).UpdateOperation();
                    break;
                case "3":
                    new EmployeeDelete(dao, sc).deleteOperation();
                    break;
                case "4":
                    new EmployeeList(dao).AllEmployees();
                    break;
                case "5":
                    new SearchId(dao, sc).search();
                    break;
                case "6":
                    active = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1-6.");
            }
        }
    }
}
