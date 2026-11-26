package model;

import enums.UserType;

public class Admin extends User {
    private String department;

    public Admin(String userId, String name, String email, String department) {
        super(userId, name, email, UserType.ADMIN);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public void displayProfile() {
        System.out.println("----------------------------------------------");
        System.out.println("Admin ID: " + userId);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Role: " + userType);
        System.out.println("Department: " + department);
        System.out.println("----------------------------------------------");
    }
}
