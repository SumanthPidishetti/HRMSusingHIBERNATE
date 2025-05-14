package com.hibernate;

import java.util.*;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class EmployeeDelete {

	@SuppressWarnings("deprecation")
	public void deleteOperation() {
		try {
			Scanner sc = new Scanner(System.in);
			System.out.println("Enter the id you want to delete");
			String id = sc.nextLine();
			Configuration cfg = new Configuration();
			cfg.configure("hibernate.cfg.xml");
			SessionFactory sf = cfg.buildSessionFactory();
			Session s = sf.openSession();
			Transaction tx = s.beginTransaction();

			Employee emp = (Employee) s.get(Employee.class, id);
			s.delete(emp);
			tx.commit();
			s.close();
		} catch (Exception e) {
			System.out.println("The given id is not valid");
		}
	}
}
