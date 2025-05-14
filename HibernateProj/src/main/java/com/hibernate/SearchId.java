package com.hibernate;

import java.util.*;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class SearchId {
	Configuration cfg;
	SessionFactory sf;
	public SearchId() {
		cfg = new Configuration();
		cfg.configure("hibernate.cfg.xml");
		sf = cfg.buildSessionFactory();
	}
	public void search() { 
		Scanner sc = new Scanner(System.in);
		System.out.println("Enter the id to see details");
		String id = sc.nextLine();
		search(id);
	}
	public void search(String id) {
		Session s = sf.openSession();
		Transaction tx = s.beginTransaction();

		String sql = " from Employee e  where e.eno = :id";
		Query q = s.createQuery(sql);
		q.setParameter("id", id);
		List<Employee> list = q.list();

		if (list.isEmpty()) {
			System.out.println("No employee found with ID: " + id);
		} else {
			for (Employee emp : list) {
				System.out.println(emp);
			}
		}
		tx.commit();
	}

}
