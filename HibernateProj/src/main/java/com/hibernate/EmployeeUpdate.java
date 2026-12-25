package com.hibernate;

import java.util.Scanner;

public class EmployeeUpdate {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public EmployeeUpdate() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public EmployeeUpdate(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void UpdateOperation() {
        System.out.print("Enter Employee ID to update: ");
        String id = sc.nextLine().trim().toUpperCase();
        Employee emp = dao.findById(id);
        if (emp == null) {
            System.out.println("Employee with ID " + id + " does not exist.");
            return;
        }

        boolean updating = true;
        while (updating) {
            System.out.println("\nUpdating " + emp.getEno() + " (" + emp.getFirstName() + " " + emp.getLastName() + ")");
            System.out.println("1. First Name   2. Last Name   3. Age       4. Phone");
            System.out.println("5. Address      6. Email       7. Salary    8. Department");
            System.out.println("9. Designation 10. Status     11. Save & Exit");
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
                    System.out.print("New Salary: ");
                    try {
                        double salary = Double.parseDouble(sc.nextLine().trim());
                        if (salary >= 0) emp.setSalary(salary);
                        else System.out.println("Salary must be non-negative.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid salary.");
                    }
                    break;
                case "8":
                    System.out.print("New Department: ");
                    String dept = sc.nextLine().trim();
                    if (!dept.isEmpty()) emp.setDepartment(dept);
                    break;
                case "9":
                    System.out.print("New Designation: ");
                    String desig = sc.nextLine().trim();
                    if (!desig.isEmpty()) emp.setDesignation(desig);
                    break;
                case "10":
                    System.out.print("New Status (Active / On Leave / Inactive): ");
                    String status = sc.nextLine().trim();
                    if (!status.isEmpty()) emp.setStatus(status);
                    break;
                case "11":
                    updating = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }

        dao.update(emp, false);
        System.out.println("Employee " + id + " updated successfully.");
    }
}
