package com.example.javafx_project1.model;

public class Employee implements Comparable<Employee> {
    private Long id; // Dodane pole ID
    private String firstName;
    private String lastName;
    private EmployeeCondition condition;
    private int birthYear;
    private double salary;

    // Konstruktor
    public Employee(String firstName, String lastName, EmployeeCondition condition, int birthYear, double salary) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.condition = condition;
        this.birthYear = birthYear;
        this.salary = salary;
    }

    // Gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public EmployeeCondition getCondition() {
        return condition;
    }

    public void setCondition(EmployeeCondition condition) {
        this.condition = condition;
    }

    public int getBirthYear() {
        return birthYear;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    // Metoda printing
    public void printing() {
        System.out.println("Pracownik: " + firstName + " " + lastName + ", Stan: " + condition +
                ", Rok urodzenia: " + birthYear + ", Wynagrodzenie: " + salary);
    }

    // Porównanie po nazwisku
    @Override
    public int compareTo(Employee other) {
        return this.lastName.compareTo(other.lastName);
    }
}