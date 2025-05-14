package com.hibernate;

import java.util.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.exception.ConstraintViolationException;

public class EmployeeRegistration {
	public void InsertOperation() {
		try {
			Scanner sc = new Scanner(System.in);
			System.out.println("Enter the Employee ID (Format: EMP000): ");
			String eno = sc.nextLine().trim();
			if (!eno.matches("EMP\\d{3}")) {
				System.out.println("Invalid Employee ID format. Must be like EMP001, EMP123, etc.");
				return;
			}
			Configuration cfg = new Configuration();
			cfg.configure("/hibernate.cfg.xml");
			SessionFactory sf = cfg.buildSessionFactory();
			Session s = sf.openSession();

			Employee exists = (Employee) s.get(Employee.class, eno);
			if (exists != null) {
				System.out.println("Error:Employee with number" + " " + eno + " " + "already exists");
				return;
			}
			String firstname;
			while (true) {
				System.out.println("Enter the firstname");
				firstname = sc.nextLine();
				if (firstname.isEmpty()) {
					System.out.println("First Name cannot be empty.");

				} else
					break;
			}
			String lastname;
			while (true) {
				System.out.println("Enter the lastname");

				lastname = sc.nextLine();
				if (lastname.isEmpty()) {
					System.out.println("Last Name cannot be empty.");
				} else
					break;
			}
			String role;
			while (true) {
				System.out.println("Enter the role");
				role = sc.nextLine();
				if (role.isEmpty()) {
					System.out.println("Role cannot be empty.");

				} else
					break;
			}
			String password;
			while (true) {
				System.out.println("Enter the password");
				password = sc.nextLine();
				if (password.isEmpty()) {
					System.out.println("password cannot be empty.");
				} else
					break;
			}
			int age;
			while (true) {
				System.out.println("Enter the age");
				age = sc.nextInt();
				sc.nextLine();
				if (age < 18 || age > 65) {
					System.out.println("Invalid age. Age must be between 18 and 65.");
				} else
					break;
			}
			String phoneStr;
			while (true) {
				System.out.println("Enter the Phone number");
				phoneStr = sc.nextLine();
				if (!phoneStr.matches("\\d{10}")) {
					System.out.println("Phone number must be 10 digits.");
				} else
					break;
			}
			double phone = Double.parseDouble(phoneStr);

			String aadharStr;
			while (true) {
				System.out.println("Enter the Aadhar number");
				aadharStr = sc.next();
				if (!aadharStr.matches("\\d{12}")) {
					System.out.println("Aadhaar number must be 12 digits.");
				} else
					break;
			}
			long aadhar = Long.parseLong(aadharStr);
			sc.nextLine();

			String pan;
			while (true) {
				System.out.println("Enter the PAN number:");
				pan = sc.nextLine();
				if (!pan.matches("[A-Z]{5}[0-9]{4}[A-Z]")) {
					System.out.println("Invalid PAN format (e.g., ABCDE1234F).");
				} else
					break;
			}

			String designation;
			while (true) {
				System.out.println("Enter the designation:");
				designation = sc.nextLine();
				if (designation.isEmpty()) {
					System.out.println("Designation cannot be empty.");
				} else
					break;
			}
			String email;
			while (true) {
				System.out.println("Enter the email:");
				email = sc.nextLine();
				if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
					System.out.println("Invalid email format.");
				} else
					break;
			}

			String workemail;
			while (true) {
				System.out.println("Enter the work email:");
				workemail = sc.nextLine();
				if (!workemail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
					System.out.println("Invalid work email format.");
				} else
					break;
			}

			System.out.println("Enter the Bloodgroup");
			String bloodgroup = sc.nextLine();
			System.out.println("Enter the Date of Birth (YYYY-MM-DD):");
			String dob = sc.nextLine();
			System.out.println("Enter the Gender (Male/Female/Other): ");
			String gender = sc.nextLine();
			double salary;
	        while (true) {
	            System.out.print("Enter the salary: ");
	            String salaryStr = sc.nextLine();
	            try {
	                salary = Double.parseDouble(salaryStr);
	                if (salary < 0) {
	                    System.out.println("Salary must be positive.");
	                } else break;
	            } catch (NumberFormatException e) {
	                System.out.println("Invalid input. Enter a valid number.");
	            }
	        }
			System.out.println("Enter Address");
			String address = sc.nextLine();
			Transaction tx = s.beginTransaction();

			Employee emp = new Employee();
			emp.setEno(eno);
			emp.setFirstName(firstname);
			emp.setLastName(lastname);
			emp.setRole(role);
			emp.setPassword(password);
			emp.setAge(age);
			emp.setPhone(phone);
			emp.setAddress(address);
			emp.setAadhaar(aadhar);
			emp.setPan(pan);
			emp.setDesignation(designation);
			emp.setEmail(email);
			emp.setWorkEmail(workemail);
			emp.setBloodGroup(bloodgroup);
			emp.setDOB(dob);
			emp.setGender(gender);
			emp.setSalary(salary);
			s.save(emp);
			tx.commit();
			s.close();
		} catch (Exception e) {
			System.out.println("Error");
		}
	}
}

