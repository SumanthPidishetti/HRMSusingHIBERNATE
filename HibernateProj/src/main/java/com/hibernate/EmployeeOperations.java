package com.hibernate;

import java.util.Scanner;

public class EmployeeOperations {

	public void EmployeeOperation(String id) {
		boolean operation = true;
		while (operation) {
			Scanner sc = new Scanner(System.in);
			System.out.println("choose an operation\n1.Update details\n2.View details\n3.Exit the portal");
			int choice = sc.nextInt();
			switch (choice) {
			case 1: {
				EmployeeOwnupdate EOU = new EmployeeOwnupdate();
				EOU.UpdateOperation1(id);
				break;
			}

			case 2: {
				SearchId SI = new SearchId();
				SI.search(id);
				break;
			}
			case 3: {
				operation = false;
				break;
			}

			default:
				break;
			}
		}
	}
}
