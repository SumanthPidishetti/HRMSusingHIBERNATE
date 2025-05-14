package com.hibernate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "EmployeeInfo")
public class Employee {
	@Id
	private String eno;

	public String getEno() {
		return eno;
	}

	public void setEno(String eno) {
		this.eno = eno;
	}

	private String FirstName;
	private String LastName;
	private String Role;
	private String Password;

	public String getPassword() {
		return Password;
	}

	public void setPassword(String password) {
		Password = password;
	}

	public String getRole() {
		return Role;
	}

	public void setRole(String role) {
		Role = role;
	}

	private int Age;
	private double Phone;
	private long Aadhaar;
	private String Pan;
	private String Designation;
	private String Email;
	private String WorkEmail;
	private String BloodGroup;
	private String DOB;
	private String Gender;
	private double salary;

	public long getAadhaar() {
		return Aadhaar;
	}

	public void setAadhaar(long aadhaar) {
		Aadhaar = aadhaar;
	}

	public String getFirstName() {
		return FirstName;
	}

	public void setFirstName(String firstName) {
		FirstName = firstName;
	}

	public String getLastName() {
		return LastName;
	}

	public void setLastName(String lastName) {
		LastName = lastName;
	}

	public double getPhone() {
		return Phone;
	}

	public void setPhone(double phone) {
		Phone = phone;
	}

	public String getPan() {
		return Pan;
	}

	public void setPan(String pan) {
		Pan = pan;
	}

	public String getDesignation() {
		return Designation;
	}

	public void setDesignation(String designation) {
		Designation = designation;
	}

	public String getEmail() {
		return Email;
	}

	public void setEmail(String email) {
		Email = email;
	}

	public String getWorkEmail() {
		return WorkEmail;
	}

	public void setWorkEmail(String workEmail) {
		WorkEmail = workEmail;
	}

	public String getBloodGroup() {
		return BloodGroup;
	}

	public void setBloodGroup(String bloodGroup) {
		BloodGroup = bloodGroup;
	}

	public String getDOB() {
		return DOB;
	}

	public void setDOB(String dOB) {
		DOB = dOB;
	}

	public String getGender() {
		return Gender;
	}

	public void setGender(String gender) {
		Gender = gender;
	}

	public int getAge() {
		return Age;
	}

	public void setAge(int age) {
		Age = age;
	}

	private String address;

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public double getSalary() {
		return salary;
	}

	public void setSalary(double salary) {
		this.salary = salary;
	}

	@Override
	public String toString() {
		return "Employee [eno=" + eno + ", FirstName=" + FirstName + ", LastName=" + LastName + ", Role=" + Role
				+ ", Password=" + Password + ", Age=" + Age + ", Phone=" + Phone + ", Aadhaar=" + Aadhaar + ", Pan="
				+ Pan + ", Designation=" + Designation + ", Email=" + Email + ", WorkEmail=" + WorkEmail
				+ ", BloodGroup=" + BloodGroup + ", DOB=" + DOB + ", Gender=" + Gender + ", salary=" + salary
				+ ", address=" + address + "]";
	}

}
