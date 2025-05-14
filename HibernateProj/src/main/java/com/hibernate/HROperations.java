package com.hibernate;

import java.util.*;

public class HROperations {

	public void Hr() {
		Scanner sc = new Scanner(System.in);
		boolean HR = true;
		while (HR) {
			System.out.println(
					"Welocome to HR Portal\nSelect your choice\n1.Update employee\n2.Delete employee\n3.Show all Employees\n4.Search Employee by id\n5.Exit the portal");
			int choice = sc.nextInt();

			switch (choice) {
			
			case 1: {
				EmployeeUpdate EU = new EmployeeUpdate();
				EU.UpdateOperation();
				break;
			}
			case 2: {
				EmployeeDelete ED = new EmployeeDelete();
				ED.deleteOperation();
				break;
			}
			case 3: {
				EmployeeList EL = new EmployeeList();
				EL.AllEmployees();
				break;
			}
			case 4: {
				SearchId SI = new SearchId();
				SI.search();
				break;
			}
			case 5: {
				HR = false;
				break;
			}
			default:
				break;
			}
		}
	}
}
