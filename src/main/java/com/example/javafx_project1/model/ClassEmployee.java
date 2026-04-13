package com.example.javafx_project1.model;

import java.util.*;

public class ClassEmployee {
    private String groupName;
    private List<Employee> employees;
    private int maxEmployees;

    // Konstruktor
    public ClassEmployee(String groupName, int maxEmployees) {
        this.groupName = groupName;
        this.maxEmployees = maxEmployees;
        this.employees = new ArrayList<>();
    }

    // Dodaj pracownika
    public void addEmployee(Employee employee) {
        if (employees.size() < maxEmployees) {
            if (!employees.contains(employee)) {
                employees.add(employee);
                System.out.println("Pracownik " + employee.getFirstName() + " " + employee.getLastName() + " dodany do grupy.");
            } else {
                System.out.println("Pracownik " + employee.getFirstName() + " " + employee.getLastName() + " już istnieje w grupie.");
            }
        } else {
            System.out.println("Przekroczono maksymalną ilość pracowników w grupie.");
        }
    }

    // Dodaj wynagrodzenie do pracownika
    public void addSalary(Employee employee, double amount) {
        if (employees.contains(employee)) {
            employee.setSalary(employee.getSalary() + amount);
        }
    }

    // Usuń pracownika
    public void removeEmployee(Employee employee) {
        employees.remove(employee);
    }

    // Zmień stan pracownika
    public void changeCondition(Employee employee, EmployeeCondition condition) {
        if (employees.contains(employee)) {
            employee.setCondition(condition);
        }
    }

    // Szukaj pracownika po nazwisku
    public Employee search(String lastName) {
        for (Employee e : employees) {
            if (e.getLastName().equals(lastName)) {
                return e;
            }
        }
        return null;
    }

    // Szukaj pracownika po fragmencie imienia lub nazwiska
    public List<Employee> searchPartial(String partial) {
        List<Employee> result = new ArrayList<>();
        for (Employee e : employees) {
            if (e.getFirstName().contains(partial) || e.getLastName().contains(partial)) {
                result.add(e);
            }
        }
        return result;
    }

    // Liczba pracowników w danym stanie
    public long countByCondition(EmployeeCondition condition) {
        return employees.stream().filter(e -> e.getCondition() == condition).count();
    }

    // Podsumowanie wszystkich pracowników
    public void summary() {
        for (Employee e : employees) {
            e.printing();
        }
    }

    // Sortowanie po nazwisku
    public List<Employee> sortByName() {
        List<Employee> sortedList = new ArrayList<>(employees);
        Collections.sort(sortedList);
        return sortedList;
    }

    // Sortowanie po wynagrodzeniu malejąco
    public List<Employee> sortBySalary() {
        List<Employee> sortedList = new ArrayList<>(employees);
        sortedList.sort((e1, e2) -> Double.compare(e2.getSalary(), e1.getSalary()));
        return sortedList;
    }

    // Maksymalny wynagrodzenie
    public Employee max() {
        return Collections.max(employees, Comparator.comparingDouble(Employee::getSalary));
    }
}
