package com.example.javafx_project1.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employee_groups")
public class ClassEmployeeEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "group_name", unique = true, nullable = false)
    private String groupName;

    @Column(name = "max_employees", nullable = false)
    private int maxEmployees;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<EmployeeEntity> employees = new ArrayList<>();

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RateEntity> rates = new ArrayList<>();

    // Konstruktory
    public ClassEmployeeEntity() {}

    public ClassEmployeeEntity(String groupName, int maxEmployees) {
        this.groupName = groupName;
        this.maxEmployees = maxEmployees;
    }

    // Metody pomocnicze
    public void addEmployee(EmployeeEntity employee) {
        employees.add(employee);
        employee.setGroup(this);
    }

    public void removeEmployee(EmployeeEntity employee) {
        employees.remove(employee);
        employee.setGroup(null);
    }

    public void addRate(RateEntity rate) {
        rates.add(rate);
        rate.setGroup(this);
    }

    // Gettery i settery
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public int getMaxEmployees() {
        return maxEmployees;
    }

    public void setMaxEmployees(int maxEmployees) {
        this.maxEmployees = maxEmployees;
    }

    public List<EmployeeEntity> getEmployees() {
        return employees;
    }

    public void setEmployees(List<EmployeeEntity> employees) {
        this.employees = employees;
    }

    public List<RateEntity> getRates() {
        return rates;
    }

    public void setRates(List<RateEntity> rates) {
        this.rates = rates;
    }
}