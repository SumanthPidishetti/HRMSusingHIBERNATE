package com.hibernate;

import java.util.Scanner;

public class MainPage {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("====================================");
            System.out.println("Welcome to the HRMS System");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    EmployeeRegistration registration = new EmployeeRegistration();
                    registration.InsertOperation();
                    break;

                case "2":
                	LoginPage lp = new LoginPage();
                    lp.login(); // Reuse your existing LoginPage logic
                    break;

                case "3":
                    System.out.println("Thank you. Exiting...");
                    sc.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }
}
