package com.hibernate;

import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * Transaction-safe Data Access Object for Employee records.
 */
public class EmployeeDAO {

    public Employee findById(String eno) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (Employee) session.get(Employee.class, eno);
        } finally {
            session.close();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Employee> findAll() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query query = session.createQuery("from Employee e order by e.eno asc");
            return query.list();
        } finally {
            session.close();
        }
    }

    public Employee authenticate(String eno, String rawPassword) {
        Employee emp = findById(eno);
        if (emp == null || rawPassword == null) {
            return null;
        }
        String stored = emp.getPassword();
        if (stored == null || stored.isEmpty()) {
            return null;
        }
        if (PasswordUtil.verifyPassword(rawPassword, stored)) {
            return emp;
        }
        return null;
    }

    public void create(Employee employee) {
        if (employee == null || isBlank(employee.getEno())) {
            throw new IllegalArgumentException("Employee ID is required.");
        }
        if (findById(employee.getEno()) != null) {
            throw new IllegalStateException("Employee with ID " + employee.getEno() + " already exists.");
        }
        if (isBlank(employee.getPassword())) {
            throw new IllegalArgumentException("Password is required.");
        }
        employee.setPassword(PasswordUtil.hashPassword(employee.getPassword()));
        if (isBlank(employee.getDepartment())) {
            employee.setDepartment("General");
        }
        if (isBlank(employee.getStatus())) {
            employee.setStatus("Active");
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(employee);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }

    public Employee update(Employee updated, boolean hashNewPassword) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Employee existing = (Employee) session.get(Employee.class, updated.getEno());
            if (existing == null) {
                tx.rollback();
                return null;
            }
            if (!isBlank(updated.getFirstName())) existing.setFirstName(updated.getFirstName());
            if (!isBlank(updated.getLastName())) existing.setLastName(updated.getLastName());
            if (!isBlank(updated.getRole())) existing.setRole(updated.getRole());
            if (!isBlank(updated.getDepartment())) existing.setDepartment(updated.getDepartment());
            if (!isBlank(updated.getStatus())) existing.setStatus(updated.getStatus());
            if (updated.getAge() >= 18 && updated.getAge() <= 65) existing.setAge(updated.getAge());
            if (!isBlank(updated.getPhone())) existing.setPhone(updated.getPhone());
            if (updated.getAadhaar() > 0) existing.setAadhaar(updated.getAadhaar());
            if (!isBlank(updated.getPan())) existing.setPan(updated.getPan());
            if (!isBlank(updated.getDesignation())) existing.setDesignation(updated.getDesignation());
            if (!isBlank(updated.getEmail())) existing.setEmail(updated.getEmail());
            if (!isBlank(updated.getWorkEmail())) existing.setWorkEmail(updated.getWorkEmail());
            if (!isBlank(updated.getBloodGroup())) existing.setBloodGroup(updated.getBloodGroup());
            if (!isBlank(updated.getDOB())) existing.setDOB(updated.getDOB());
            if (!isBlank(updated.getGender())) existing.setGender(updated.getGender());
            if (updated.getSalary() >= 0) existing.setSalary(updated.getSalary());
            if (updated.getAddress() != null) existing.setAddress(updated.getAddress());
            if (hashNewPassword && !isBlank(updated.getPassword())) {
                existing.setPassword(PasswordUtil.hashPassword(updated.getPassword()));
            }
            session.update(existing);
            tx.commit();
            return existing;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }

    public boolean deleteById(String eno) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Employee emp = (Employee) session.get(Employee.class, eno);
            if (emp == null) {
                tx.rollback();
                return false;
            }
            session.delete(emp);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
