package com.hibernate;

import java.util.*;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class EmployeeUpdate {

	public void UpdateOperation() {

		Scanner sc = new Scanner(System.in);
		Configuration cfg = new Configuration().configure("hibernate.cfg.xml");
		SessionFactory sf = cfg.buildSessionFactory();
		Session s = sf.openSession();
		Transaction tx = s.beginTransaction();

		System.out.println("Enter the ID of the employee to update his details");
		String id = sc.nextLine();
		String checkHql = "from Employee where eno = :id";
		Query checkQuery = s.createQuery(checkHql);
		checkQuery.setParameter("id", id);
		List results = checkQuery.list();

		if (results.isEmpty()) {
		    System.out.println("Employee with ID " + id + " does not exist.");
		    tx.rollback();
		    s.close();
		    sf.close();
		    return;
		}

		boolean update = true;
		while (update) {
			System.out.println("What do you want to update?");
			System.out.println(
					"1. Firstname\n2. Lastname\n3. Age\n4. PhoneNumber\n5. Address\n6. Email\n7. Salary\n8. Exit");
			System.out.print("Enter your choice: ");
			String choiceStr = sc.nextLine();
			int choice;

			try {
				choice = Integer.parseInt(choiceStr);
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Please enter a number.");
				continue;
			}

			String fieldToUpdate = null;
			Object newValue = null;

			switch (choice) {
			case 1:
				fieldToUpdate = "FirstName";
				System.out.print("Enter new FirstName: ");
				newValue = sc.nextLine();
				if (((String) newValue).isEmpty()) {
					System.out.println("First Name cannot be empty.");
					continue;
				}
				break;

			case 2:
				fieldToUpdate = "LastName";
				System.out.print("Enter new LastName: ");
				newValue = sc.nextLine();
				if (((String) newValue).isEmpty()) {
					System.out.println("Last Name cannot be empty.");
					continue;
				}
				break;

			case 3:
				fieldToUpdate = "age";
				System.out.print("Enter new Age: ");
				String ageStr = sc.nextLine();
				try {
					int age = Integer.parseInt(ageStr);
					if (age < 18 || age > 65) {
						System.out.println("Invalid age. Age must be between 18 and 65.");
						continue;
					}
					newValue = age;
				} catch (NumberFormatException e) {
					System.out.println("Invalid age. Must be a number.");
					continue;
				}
				break;

			case 4:
				fieldToUpdate = "Phone";
				System.out.print("Enter new Phone Number: ");
				newValue = sc.nextLine();
				if (((String) newValue).isEmpty() || !((String) newValue).matches("\\d{10}")) {
					System.out.println("Phone number must be exactly 10 digits.");
					continue;
				}
				break;

			case 5:
				fieldToUpdate = "address";
				System.out.print("Enter new Address: ");
				newValue = sc.nextLine();
				break;

			case 6:
				fieldToUpdate = "Email";
				System.out.print("Enter new Email: ");
				newValue = sc.nextLine();
				if (((String) newValue).isEmpty()) {
					System.out.println("Email cannot be empty.");
					continue;
				}
				String emailPattern = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
				if (!((String) newValue).matches(emailPattern)) {
					System.out.println("Invalid email format.");
					continue;
				}
				break;

			case 7:
				fieldToUpdate = "salary";
				System.out.print("Enter new Salary: ");
				String salaryStr = sc.nextLine();
				try {
					double salary = Double.parseDouble(salaryStr);
					if (salary < 0) {
						System.out.println("Salary must be a positive number.");
						continue;
					}
					newValue = salary;
				} catch (NumberFormatException e) {
					System.out.println("Invalid salary. Must be a number.");
					continue;
				}
				break;

			case 8:
				update = false;
				break;

			default:
				System.out.println("Invalid choice. Try again.");
				continue;
			}

			if (!update)
				break;

			String hql = "update Employee set " + fieldToUpdate + " = :newValue where eno = :id";
			Query query = s.createQuery(hql);
			query.setParameter("newValue", newValue);
			query.setParameter("id", id);
			int result = query.executeUpdate();
			System.out.println(result + " record(s) updated.");
		}

		tx.commit();
		s.close();
		sf.close();
	}
}
