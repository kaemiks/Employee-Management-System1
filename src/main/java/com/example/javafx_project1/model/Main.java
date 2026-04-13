package com.example.javafx_project1.model;

public class Main {
    public static void main(String[] args) {
        // Tworzenie klasy kontener
        ClassContainer container = new ClassContainer();

        // Dodawanie grup
        container.addClass("Grupa A", 5);
        container.addClass("Grupa B", 3);

        // Tworzenie pracowników
        Employee emp1 = new Employee("Jan", "Kowalski", EmployeeCondition.OBECNY, 1990, 5000);
        Employee emp2 = new Employee("Anna", "Nowak", EmployeeCondition.DELEGACJA, 1985, 6000);

        // Dodawanie pracowników do grupy
        container.getClassMap().get("Grupa A").addEmployee(emp1);
        container.getClassMap().get("Grupa A").addEmployee(emp2);

        // Wypisywanie podsumowania
        container.getClassMap().get("Grupa A").summary();

        // Sortowanie i wypisywanie wyników
        System.out.println("\nPracownicy posortowani po nazwisku:");
        for (Employee e : container.getClassMap().get("Grupa A").sortByName()) {
            e.printing();
        }

        // Zmiana warunków pracy
        container.getClassMap().get("Grupa A").changeCondition(emp1, EmployeeCondition.CHORY);

        // Dodanie wynagrodzenia
        container.getClassMap().get("Grupa A").addSalary(emp1, 1000);

        // Wypisanie pracowników po zmianach
        System.out.println("\nPracownicy po zmianach:");
        container.getClassMap().get("Grupa A").summary();
    }
}
