package com.hibernate;

import java.util.Scanner;

public class EmployeeOperations {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public EmployeeOperations() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public EmployeeOperations(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void EmployeeOperation(String id) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Employee Portal ---");
            System.out.println("1. Update My Details");
            System.out.println("2. View My Details");
            System.out.println("3. Logout");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    new EmployeeOwnupdate(dao, sc).UpdateOperation1(id);
                    break;
                case "2":
                    new SearchId(dao, sc).search(id);
                    break;
                case "3":
                    active = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1-3.");
            }
        }
    }
}
