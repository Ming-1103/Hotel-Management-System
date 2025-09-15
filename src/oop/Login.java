package oop;

import java.util.Scanner;

public abstract class Login {
    protected String username;
    protected String password;
    protected String role;
    protected Scanner scanner;

    public Login(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.scanner = new Scanner(System.in);
    }

    public abstract boolean login(String inputUsername, String inputPassword);
    public abstract void logout();
    public abstract void displayMainMenu();

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "Username: " + username + " (Role: " + role + ")";
    }
}