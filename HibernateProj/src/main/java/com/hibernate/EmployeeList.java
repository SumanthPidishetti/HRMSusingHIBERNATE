package com.hibernate;

import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class EmployeeList {

	public void AllEmployees() {
		Configuration cfg = new Configuration();
		cfg.configure("hibernate.cfg.xml");
		SessionFactory sf = cfg.buildSessionFactory();
		Session s = sf.openSession();
		Query query = s.createQuery("from Employee");
		List<Employee> empList = query.list();
		for (Employee emp : empList)
			System.out.println(emp);
		s.close();

	}

}
