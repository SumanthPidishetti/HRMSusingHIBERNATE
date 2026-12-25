package com.hibernate;

import java.util.Scanner;

public class EmployeeRegistration {

    private final EmployeeDAO dao;
    private final Scanner sc;

    public EmployeeRegistration() {
        this(new EmployeeDAO(), new Scanner(System.in));
    }

    public EmployeeRegistration(EmployeeDAO dao, Scanner sc) {
        this.dao = dao;
        this.sc = sc;
    }

    public void InsertOperation() {
        System.out.print("Enter Employee ID (Format: EMP000): ");
        String eno = sc.nextLine().trim().toUpperCase();
        if (!eno.matches("EMP\\d{3}")) {
            System.out.println("Invalid Employee ID format. Must be like EMP001.");
            return;
        }
        if (dao.findById(eno) != null) {
            System.out.println("Error: Employee " + eno + " already exists.");
            return;
        }

        String firstname = promptNonEmpty("First Name: ");
        String lastname = promptNonEmpty("Last Name: ");
        String role = promptNonEmpty("Role (HR / Employee): ");
        String department = promptWithDefault("Department [Engineering]: ", "Engineering");
        String password = promptPassword();
        int age = promptAge();
        String phone = promptRegex("Phone (10 digits): ", "\\d{10}", "Phone must be exactly 10 digits.");
        long aadhaar = Long.parseLong(
                promptRegex("Aadhaar (12 digits): ", "\\d{12}", "Aadhaar must be exactly 12 digits."));
        String pan = promptRegex("PAN (e.g. ABCDE1234F): ", "[A-Z]{5}[0-9]{4}[A-Z]", "Invalid PAN format.");
        String designation = promptNonEmpty("Designation: ");
        String email = promptRegex("Personal Email: ", "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", "Invalid email format.");
        String workEmail = promptRegex("Work Email: ", "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", "Invalid work email format.");
        String bloodGroup = promptWithDefault("Blood Group [O+]: ", "O+");
        String dob = promptRegex("Date of Birth (YYYY-MM-DD): ", "\\d{4}-\\d{2}-\\d{2}", "Use YYYY-MM-DD format.");
        String gender = promptWithDefault("Gender (Male/Female/Other) [Male]: ", "Male");
        double salary = promptSalary();
        String address = promptNonEmpty("Address: ");

        Employee emp = new Employee();
        emp.setEno(eno);
        emp.setFirstName(firstname);
        emp.setLastName(lastname);
        emp.setRole(role);
        emp.setDepartment(department);
        emp.setStatus("Active");
        emp.setPassword(password);
        emp.setAge(age);
        emp.setPhone(phone);
        emp.setAadhaar(aadhaar);
        emp.setPan(pan);
        emp.setDesignation(designation);
        emp.setEmail(email);
        emp.setWorkEmail(workEmail);
        emp.setBloodGroup(bloodGroup);
        emp.setDOB(dob);
        emp.setGender(gender);
        emp.setSalary(salary);
        emp.setAddress(address);

        dao.create(emp);
        System.out.println("Employee " + eno + " registered successfully.");
    }

    private String promptNonEmpty(String label) {
        while (true) {
            System.out.print(label);
            String val = sc.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.println("This field cannot be empty.");
        }
    }

    private String promptWithDefault(String label, String fallback) {
        System.out.print(label);
        String val = sc.nextLine().trim();
        return val.isEmpty() ? fallback : val;
    }

    private String promptPassword() {
        while (true) {
            System.out.print("Password (min 6 chars): ");
            String val = sc.nextLine();
            if (val.length() >= 6) return val;
            System.out.println("Password must be at least 6 characters.");
        }
    }

    private int promptAge() {
        while (true) {
            System.out.print("Age (18-65): ");
            try {
                int age = Integer.parseInt(sc.nextLine().trim());
                if (age >= 18 && age <= 65) return age;
                System.out.println("Age must be between 18 and 65.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private double promptSalary() {
        while (true) {
            System.out.print("Salary: ");
            try {
                double salary = Double.parseDouble(sc.nextLine().trim());
                if (salary >= 0) return salary;
                System.out.println("Salary must be non-negative.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String promptRegex(String label, String pattern, String errorMsg) {
        while (true) {
            System.out.print(label);
            String val = sc.nextLine().trim();
            if (val.matches(pattern)) return val;
            System.out.println(errorMsg);
        }
    }
}
