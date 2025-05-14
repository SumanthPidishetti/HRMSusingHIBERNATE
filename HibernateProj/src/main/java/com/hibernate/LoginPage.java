package com.hibernate;

import java.util.List;
import java.util.Scanner;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class LoginPage {

	public void login() {

		Scanner sc = new Scanner(System.in);
		Configuration cfg = new Configuration();
		cfg.configure("hibernate.cfg.xml");
		SessionFactory sf = cfg.buildSessionFactory();
		
		boolean register = true;


			while (register) {
				System.out.println("select your choice\n1.To login\n2.Exit");
				int choice = sc.nextInt();
				sc.nextLine();
				
				switch (choice) {
				case 1: {
				
				System.out.println("Welcome to login page...Enter your details");
				System.out.println("Enter the user id");
				String id = sc.nextLine();
				System.out.println("Enter the password");
				String password = sc.nextLine();

				
				Session s = sf.openSession();
				Transaction tx = s.beginTransaction();

				String hql = "from Employee e where e.eno = :id  AND e.Password = :password";
				Query q = s.createQuery(hql);
				q.setParameter("id", id);
				q.setParameter("password", password);

				List<Employee> list = q.list();
				if (list.isEmpty()) {
					System.out.println("NO employee found check the login details");
				} else {
					Employee emp = list.get(0);
					String role = emp.getRole();
					if (role.equalsIgnoreCase("HR")) {
						HROperations HRO = new HROperations();
						HRO.Hr();
					} else {
						EmployeeOperations EO = new EmployeeOperations();
						EO.EmployeeOperation(id);
					}
				}

			}
		
		case 2:{
			System.out.println("Exit");
			register=false;
			break;
		}
		}
	}}
}
