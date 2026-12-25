package com.hibernate;

import java.util.Scanner;

public class EmployeeOwnupdate {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public EmployeeOwnupdate() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public EmployeeOwnupdate(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void UpdateOperation1(String id) {
        Employee emp = dao.findById(id);
        if (emp == null) {
            System.out.println("Employee not found: " + id);
            return;
        }

        boolean passwordChanged = false;
        boolean updating = true;

        while (updating) {
            System.out.println("\n--- Update My Profile (" + id + ") ---");
            System.out.println("1. First Name  2. Last Name  3. Age       4. Phone");
            System.out.println("5. Address     6. Email      7. Password  8. Save & Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("New First Name: ");
                    String fn = sc.nextLine().trim();
                    if (!fn.isEmpty()) emp.setFirstName(fn);
                    break;
                case "2":
                    System.out.print("New Last Name: ");
                    String ln = sc.nextLine().trim();
                    if (!ln.isEmpty()) emp.setLastName(ln);
                    break;
                case "3":
                    System.out.print("New Age (18-65): ");
                    try {
                        int age = Integer.parseInt(sc.nextLine().trim());
                        if (age >= 18 && age <= 65) emp.setAge(age);
                        else System.out.println("Age must be between 18 and 65.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid age.");
                    }
                    break;
                case "4":
                    System.out.print("New Phone (10 digits): ");
                    String phone = sc.nextLine().trim();
                    if (phone.matches("\\d{10}")) emp.setPhone(phone);
                    else System.out.println("Phone must be exactly 10 digits.");
                    break;
                case "5":
                    System.out.print("New Address: ");
                    emp.setAddress(sc.nextLine().trim());
                    break;
                case "6":
                    System.out.print("New Email: ");
                    String email = sc.nextLine().trim();
                    if (email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) emp.setEmail(email);
                    else System.out.println("Invalid email format.");
                    break;
                case "7":
                    System.out.print("New Password (min 6 chars): ");
                    String pw = sc.nextLine();
                    if (pw.length() >= 6) {
                        emp.setPassword(pw);
                        passwordChanged = true;
                    } else {
                        System.out.println("Password must be at least 6 characters.");
                    }
                    break;
                case "8":
                    updating = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }

        dao.update(emp, passwordChanged);
        System.out.println("Your profile has been updated.");
    }
}
