package com.hibernate;

import java.util.Scanner;

public class MainPage {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        EmployeeDAO dao = new EmployeeDAO();

        Runtime.getRuntime().addShutdownHook(new Thread(HibernateUtil::shutdown));

        try {
            while (true) {
                System.out.println("\n====================================");
                System.out.println("  Welcome to the HRMS System");
                System.out.println("====================================");
                System.out.println("1. Register Employee");
                System.out.println("2. Login");
                System.out.println("3. Start Web API Server (port 8081)");
                System.out.println("4. Exit");
                System.out.print("Choose an option: ");
                String choice = sc.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            new EmployeeRegistration(dao, sc).InsertOperation();
                            break;
                        case "2":
                            new LoginPage(dao, sc).login();
                            break;
                        case "3":
                            System.out.println("Starting HRMS Web Server on http://localhost:8081 ...");
                            HrmsServer.start(8081);
                            System.out.println("Press Enter to stop the server.");
                            sc.nextLine();
                            HrmsServer.stop();
                            break;
                        case "4":
                            System.out.println("Thank you. Exiting...");
                            return;
                        default:
                            System.out.println("Invalid choice. Please enter 1, 2, 3, or 4.");
                    }
                } catch (Exception e) {
                    System.out.println("Operation failed: " + e.getMessage());
                }
            }
        } finally {
            HibernateUtil.shutdown();
            sc.close();
        }
    }
}
