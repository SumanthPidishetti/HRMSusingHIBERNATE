package com.hibernate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "EmployeeInfo")
public class Employee {

    @Id
    @Column(name = "eno", length = 16, nullable = false)
    private String eno;

    @Column(name = "FirstName", length = 80, nullable = false)
    private String firstName;

    @Column(name = "LastName", length = 80, nullable = false)
    private String lastName;

    @Column(name = "Role", length = 40, nullable = false)
    private String role;

    @Column(name = "Department", length = 80)
    private String department = "General";

    @Column(name = "Status", length = 30)
    private String status = "Active";

    @Column(name = "Password", length = 255, nullable = false)
    private String password;

    @Column(name = "Age", nullable = false)
    private int age;

    @Column(name = "Phone", length = 15, nullable = false)
    private String phone;

    @Column(name = "Aadhaar", nullable = false)
    private long aadhaar;

    @Column(name = "Pan", length = 10, nullable = false)
    private String pan;

    @Column(name = "Designation", length = 100, nullable = false)
    private String designation;

    @Column(name = "Email", length = 150, nullable = false)
    private String email;

    @Column(name = "WorkEmail", length = 150, nullable = false)
    private String workEmail;

    @Column(name = "BloodGroup", length = 10)
    private String bloodGroup;

    @Column(name = "DOB", length = 20)
    private String dob;

    @Column(name = "Gender", length = 20)
    private String gender;

    @Column(name = "salary", nullable = false)
    private double salary;

    @Column(name = "address", length = 500)
    private String address;

    public String getEno() {
        return eno;
    }

    public void setEno(String eno) {
        this.eno = eno;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public long getAadhaar() {
        return aadhaar;
    }

    public void setAadhaar(long aadhaar) {
        this.aadhaar = aadhaar;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWorkEmail() {
        return workEmail;
    }

    public void setWorkEmail(String workEmail) {
        this.workEmail = workEmail;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getDOB() {
        return dob;
    }

    public void setDOB(String dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Employee [eno=" + eno
                + ", name=" + firstName + " " + lastName
                + ", role=" + role
                + ", department=" + department
                + ", status=" + status
                + ", designation=" + designation
                + ", age=" + age
                + ", phone=" + phone
                + ", email=" + email
                + ", workEmail=" + workEmail
                + ", bloodGroup=" + bloodGroup
                + ", DOB=" + dob
                + ", gender=" + gender
                + ", salary=" + salary
                + ", address=" + address + "]";
    }
}
