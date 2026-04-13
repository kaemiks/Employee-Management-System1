package com.example.javafx_project1.model;

import java.util.*;

public class ClassContainer {
    private Map<String, ClassEmployee> classMap;

    // Konstruktor
    public ClassContainer() {
        this.classMap = new HashMap<>();
    }

    // Dodaj grupę
    public void addClass(String groupName, int maxEmployees) {
        if (!classMap.containsKey(groupName)) {
            classMap.put(groupName, new ClassEmployee(groupName, maxEmployees));
            System.out.println("Grupa " + groupName + " została dodana.");
        } else {
            System.out.println("Grupa o nazwie " + groupName + " już istnieje.");
        }
    }

    // Usuń grupę
    public void removeClass(String groupName) {
        classMap.remove(groupName);
    }

    // Znajdź puste grupy
    public List<String> findEmpty() {
        List<String> emptyGroups = new ArrayList<>();
        for (Map.Entry<String, ClassEmployee> entry : classMap.entrySet()) {
            if (entry.getValue().countByCondition(EmployeeCondition.OBECNY) == 0) {
                emptyGroups.add(entry.getKey());
            }
        }
        return emptyGroups;
    }

    // Podsumowanie grup
    public void summary() {
        for (Map.Entry<String, ClassEmployee> entry : classMap.entrySet()) {
            ClassEmployee group = entry.getValue();
            double fillPercentage = (double) group.countByCondition(EmployeeCondition.OBECNY) / group.sortByName().size() * 100;
            System.out.println("Grupa: " + entry.getKey() + " - Zapełnienie: " + fillPercentage + "%");
        }
    }

    // Getter dla classMap
    public Map<String, ClassEmployee> getClassMap() {
        return classMap;
    }
}
