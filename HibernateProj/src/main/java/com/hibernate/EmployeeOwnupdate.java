package com.hibernate;

import java.util.Scanner;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class EmployeeOwnupdate {
    public void UpdateOperation1(String id) {
        Scanner sc = new Scanner(System.in);
        Configuration cfg = new Configuration();
        cfg.configure("hibernate.cfg.xml");
        SessionFactory sf = cfg.buildSessionFactory();

        boolean employeeupdate = true;

        while (employeeupdate) {
            System.out.println(
                "What do you want to update?\n1.Firstname\n2.Lastname\n3.Age\n4.PhoneNumber\n5.Address\n6.Email\n7.Password\n8.Exit");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            String fieldToUpdate = "";
            Object newValue = null;

            switch (choice) {
                case 1:
                    fieldToUpdate = "FirstName";
                    System.out.print("Enter new FirstName: ");
                    newValue = sc.nextLine();
                    break;
                case 2:
                    fieldToUpdate = "LastName";
                    System.out.print("Enter the new LastName: ");
                    newValue = sc.nextLine();
                    break;
                case 3:
                    fieldToUpdate = "Age";
                    System.out.print("Enter the new Age: ");
                    newValue = sc.nextLine();
                    break;
                case 4:
                    fieldToUpdate = "Phone";
                    System.out.print("Enter the new PhoneNumber: ");
                    newValue = sc.nextLine();
                    break;
                case 5:
                    fieldToUpdate = "address";
                    System.out.print("Enter new Address: ");
                    newValue = sc.nextLine();
                    break;
                case 6:
                    fieldToUpdate = "Email";
                    System.out.print("Enter the new Email: ");
                    newValue = sc.nextLine();
                    break;
                case 7:
                    fieldToUpdate = "Password";
                    System.out.print("Enter the new Password: ");
                    newValue = sc.nextLine();
                    break;
                case 8:
                    employeeupdate = false;
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
                    continue;
            }

            if (choice >= 1 && choice <= 7) {
                Session session = sf.openSession();
                Transaction tx = session.beginTransaction();
                try {
                    String hql = "update Employee set " + fieldToUpdate + " = :newValue where eno = :id";
                    Query query = session.createQuery(hql);
                    query.setParameter("newValue", newValue);
                    query.setParameter("id", id);
                    int result = query.executeUpdate();
                    tx.commit();
                    System.out.println(result + " record(s) updated.");
                } catch (Exception e) {
                    tx.rollback();
                    e.printStackTrace();
                } finally {
                    session.close();
                }
            }
        }

        sc.close();
        sf.close();
    }
}
