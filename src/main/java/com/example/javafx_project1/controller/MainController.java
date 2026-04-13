package com.example.javafx_project1.controller;

import javafx.scene.layout.GridPane;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

import com.example.javafx_project1.dao.*;
import com.example.javafx_project1.entity.*;
import com.example.javafx_project1.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.net.URL;
import java.util.*;

public class MainController implements Initializable {

    @FXML private TableView<GroupData> groupTableView;
    @FXML private TableColumn<GroupData, String> groupNameColumn;
    @FXML private TableColumn<GroupData, Double> fillPercentageColumn;
    @FXML private TableColumn<GroupData, Integer> rateCountColumn;
    @FXML private TableColumn<GroupData, Double> avgRateColumn;

    @FXML private TableView<Employee> employeeTableView;
    @FXML private TableColumn<Employee, String> firstNameColumn;
    @FXML private TableColumn<Employee, String> lastNameColumn;
    @FXML private TableColumn<Employee, EmployeeCondition> conditionColumn;
    @FXML private TableColumn<Employee, Integer> birthYearColumn;
    @FXML private TableColumn<Employee, Double> salaryColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<EmployeeCondition> statusComboBox;
    @FXML private Label groupRatingLabel;

    // DAO objects
    private EmployeeDAO employeeDAO;
    private ClassEmployeeDAO classEmployeeDAO;
    private RateDAO rateDAO;

    private ObservableList<GroupData> groupList;
    private ObservableList<Employee> employeeList;
    private GroupData selectedGroup;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Initialize DAOs
        employeeDAO = new EmployeeDAO();
        classEmployeeDAO = new ClassEmployeeDAO();
        rateDAO = new RateDAO();

        // Initialize table columns
        groupNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        fillPercentageColumn.setCellValueFactory(new PropertyValueFactory<>("fillPercentage"));
        rateCountColumn.setCellValueFactory(new PropertyValueFactory<>("rateCount"));
        avgRateColumn.setCellValueFactory(new PropertyValueFactory<>("averageRate"));

        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        conditionColumn.setCellValueFactory(new PropertyValueFactory<>("condition"));
        birthYearColumn.setCellValueFactory(new PropertyValueFactory<>("birthYear"));
        salaryColumn.setCellValueFactory(new PropertyValueFactory<>("salary"));

        // Initialize observable lists
        groupList = FXCollections.observableArrayList();
        employeeList = FXCollections.observableArrayList();

        groupTableView.setItems(groupList);
        employeeTableView.setItems(employeeList);

        // Initialize status combo box
        statusComboBox.setItems(FXCollections.observableArrayList(EmployeeCondition.values()));

        // Add selection listener for group table
        groupTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedGroup = newSelection;
                updateEmployeeTable(newSelection.getId());
                updateGroupRatingLabel(newSelection.getId());
            }
        });

        // Initialize sample data if database is empty
        initializeSampleDataIfNeeded();

        // Refresh tables
        refreshGroupTable();
    }

    private void initializeSampleDataIfNeeded() {
        List<ClassEmployeeEntity> groups = classEmployeeDAO.findAll();
        if (groups.isEmpty()) {
            // Add sample groups
            ClassEmployeeEntity devGroup = new ClassEmployeeEntity("Development", 10);
            ClassEmployeeEntity marketingGroup = new ClassEmployeeEntity("Marketing", 5);
            ClassEmployeeEntity hrGroup = new ClassEmployeeEntity("HR", 3);

            classEmployeeDAO.save(devGroup);
            classEmployeeDAO.save(marketingGroup);
            classEmployeeDAO.save(hrGroup);

            // Add sample employees
            EmployeeEntity emp1 = new EmployeeEntity("Jan", "Kowalski", EmployeeCondition.OBECNY, 1985, 5000);
            emp1.setGroup(devGroup);
            employeeDAO.save(emp1);

            EmployeeEntity emp2 = new EmployeeEntity("Anna", "Nowak", EmployeeCondition.DELEGACJA, 1990, 4500);
            emp2.setGroup(devGroup);
            employeeDAO.save(emp2);

            EmployeeEntity emp3 = new EmployeeEntity("Piotr", "Wiśniewski", EmployeeCondition.CHORY, 1988, 5200);
            emp3.setGroup(devGroup);
            employeeDAO.save(emp3);

            EmployeeEntity emp4 = new EmployeeEntity("Marta", "Lewandowska", EmployeeCondition.OBECNY, 1992, 4000);
            emp4.setGroup(marketingGroup);
            employeeDAO.save(emp4);

            EmployeeEntity emp5 = new EmployeeEntity("Tomasz", "Kowalczyk", EmployeeCondition.PRZERWA_KAWOWA, 1987, 4200);
            emp5.setGroup(marketingGroup);
            employeeDAO.save(emp5);

            // Add sample rates
            RateEntity rate1 = new RateEntity(5, devGroup, LocalDate.now().minusDays(30), "Excellent team performance");
            RateEntity rate2 = new RateEntity(4, devGroup, LocalDate.now().minusDays(15), "Good progress on project");
            RateEntity rate3 = new RateEntity(3, marketingGroup, LocalDate.now().minusDays(10), "Average performance");

            rateDAO.save(rate1);
            rateDAO.save(rate2);
            rateDAO.save(rate3);
        }
    }

    private void refreshGroupTable() {
        groupList.clear();
        List<Object[]> groupsData = classEmployeeDAO.getGroupsWithRateSummary();

        for (Object[] data : groupsData) {
            String groupName = (String) data[0];
            Long rateCount = (Long) data[1];
            Double avgRate = (Double) data[2];

            ClassEmployeeEntity groupEntity = classEmployeeDAO.findByName(groupName);
            if (groupEntity != null) {
                List<EmployeeEntity> employees = employeeDAO.findByGroupId(groupEntity.getId());
                int totalEmployees = employees.size();
                long presentEmployees = employees.stream()
                        .filter(e -> e.getCondition() == EmployeeCondition.OBECNY)
                        .count();
                double fillPercentage = totalEmployees > 0 ? (double) presentEmployees / totalEmployees * 100 : 0;

                GroupData groupData = new GroupData(
                        groupEntity.getId(),
                        groupName,
                        fillPercentage,
                        rateCount != null ? rateCount.intValue() : 0,
                        avgRate != null ? avgRate : 0.0
                );
                groupList.add(groupData);
            }
        }
    }

    private void updateEmployeeTable(Long groupId) {
        employeeList.clear();
        List<EmployeeEntity> entities = employeeDAO.findByGroupId(groupId);
        for (EmployeeEntity entity : entities) {
            Employee employee = new Employee(
                    entity.getFirstName(),
                    entity.getLastName(),
                    entity.getCondition(),
                    entity.getBirthYear(),
                    entity.getSalary()
            );
            employee.setId(entity.getId());
            employeeList.add(employee);
        }
    }

    private void updateGroupRatingLabel(Long groupId) {
        Long count = rateDAO.getCountForGroup(groupId);
        Double avg = rateDAO.getAverageRateForGroup(groupId);

        String text = String.format("Oceny: %d, Średnia: %.2f",
                count != null ? count : 0,
                avg != null ? avg : 0.0);
        groupRatingLabel.setText(text);
    }

    @FXML
    private void handleAddGroup() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Group");
        dialog.setHeaderText("Enter group details");
        dialog.setContentText("Group name:");

        Optional<String> groupNameResult = dialog.showAndWait();
        if (groupNameResult.isPresent() && !groupNameResult.get().isEmpty()) {
            String groupName = groupNameResult.get();

            TextInputDialog maxDialog = new TextInputDialog("10");
            maxDialog.setTitle("Maximum Employees");
            maxDialog.setHeaderText("Enter maximum number of employees");
            maxDialog.setContentText("Max employees:");

            Optional<String> maxResult = maxDialog.showAndWait();
            if (maxResult.isPresent()) {
                try {
                    int maxEmployees = Integer.parseInt(maxResult.get());
                    ClassEmployeeEntity newGroup = new ClassEmployeeEntity(groupName, maxEmployees);
                    classEmployeeDAO.save(newGroup);
                    refreshGroupTable();
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid number format", "Please enter a valid number for maximum employees.");
                }
            }
        }
    }

    @FXML
    private void handleModifyGroup() {
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        if (selectedGroup == null) {
            showAlert("Error", "No Selection", "Please select a group to modify.");
            return;
        }

        TextInputDialog maxDialog = new TextInputDialog("10");
        maxDialog.setTitle("Modify Group");
        maxDialog.setHeaderText("Update maximum number of employees");
        maxDialog.setContentText("Max employees:");

        Optional<String> maxResult = maxDialog.showAndWait();
        if (maxResult.isPresent()) {
            try {
                int maxEmployees = Integer.parseInt(maxResult.get());
                ClassEmployeeEntity group = classEmployeeDAO.findById(selectedGroup.getId());
                if (group != null) {
                    group.setMaxEmployees(maxEmployees);
                    classEmployeeDAO.update(group);
                    refreshGroupTable();
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Invalid number format", "Please enter a valid number for maximum employees.");
            }
        }
    }

    @FXML
    private void handleDeleteGroup() {
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        if (selectedGroup == null) {
            showAlert("Error", "No Selection", "Please select a group to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Group");
        alert.setHeaderText("Delete " + selectedGroup.getName());
        alert.setContentText("Are you sure you want to delete this group and all its employees?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            ClassEmployeeEntity group = classEmployeeDAO.findById(selectedGroup.getId());
            if (group != null) {
                classEmployeeDAO.delete(group);
                refreshGroupTable();
                employeeList.clear();
            }
        }
    }

    @FXML
    private void handleSortGroups() {
        groupList.sort((g1, g2) -> Double.compare(g2.getFillPercentage(), g1.getFillPercentage()));
    }

    @FXML
    private void handleAddEmployee() {
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        if (selectedGroup == null) {
            showAlert("Error", "No Selection", "Please select a group to add an employee to.");
            return;
        }

        Dialog<Employee> dialog = createEmployeeDialog("Add Employee", null);
        Optional<Employee> result = dialog.showAndWait();

        result.ifPresent(employee -> {
            ClassEmployeeEntity group = classEmployeeDAO.findById(selectedGroup.getId());
            if (group != null) {
                List<EmployeeEntity> currentEmployees = employeeDAO.findByGroupId(group.getId());
                if (currentEmployees.size() < group.getMaxEmployees()) {
                    EmployeeEntity newEmployee = new EmployeeEntity(
                            employee.getFirstName(),
                            employee.getLastName(),
                            employee.getCondition(),
                            employee.getBirthYear(),
                            employee.getSalary()
                    );
                    newEmployee.setGroup(group);
                    employeeDAO.save(newEmployee);
                    updateEmployeeTable(selectedGroup.getId());
                    refreshGroupTable();
                } else {
                    showAlert("Error", "Group Full", "This group has reached its maximum capacity.");
                }
            }
        });
    }

    @FXML
    private void handleModifyEmployee() {
        Employee selectedEmployee = employeeTableView.getSelectionModel().getSelectedItem();
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();

        if (selectedEmployee == null || selectedGroup == null) {
            showAlert("Error", "No Selection", "Please select an employee to modify.");
            return;
        }

        Dialog<Employee> dialog = createEmployeeDialog("Modify Employee", selectedEmployee);
        Optional<Employee> result = dialog.showAndWait();

        result.ifPresent(updatedEmployee -> {
            EmployeeEntity entity = employeeDAO.findById(selectedEmployee.getId());
            if (entity != null) {
                entity.setFirstName(updatedEmployee.getFirstName());
                entity.setLastName(updatedEmployee.getLastName());
                entity.setBirthYear(updatedEmployee.getBirthYear());
                entity.setSalary(updatedEmployee.getSalary());
                entity.setCondition(updatedEmployee.getCondition());
                employeeDAO.update(entity);
                updateEmployeeTable(selectedGroup.getId());
                refreshGroupTable();
            }
        });
    }

    @FXML
    private void handleDeleteEmployee() {
        Employee selectedEmployee = employeeTableView.getSelectionModel().getSelectedItem();
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();

        if (selectedEmployee == null || selectedGroup == null) {
            showAlert("Error", "No Selection", "Please select an employee to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Employee");
        alert.setHeaderText("Delete " + selectedEmployee.getFirstName() + " " + selectedEmployee.getLastName());
        alert.setContentText("Are you sure you want to delete this employee?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            EmployeeEntity entity = employeeDAO.findById(selectedEmployee.getId());
            if (entity != null) {
                employeeDAO.delete(entity);
                updateEmployeeTable(selectedGroup.getId());
                refreshGroupTable();
            }
        }
    }

    @FXML
    private void handleSortByName() {
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        if (selectedGroup != null) {
            employeeList.clear();
            List<EmployeeEntity> entities = employeeDAO.findByGroupIdSortedByName(selectedGroup.getId());
            for (EmployeeEntity entity : entities) {
                Employee employee = new Employee(
                        entity.getFirstName(),
                        entity.getLastName(),
                        entity.getCondition(),
                        entity.getBirthYear(),
                        entity.getSalary()
                );
                employee.setId(entity.getId());
                employeeList.add(employee);
            }
        }
    }

    @FXML
    private void handleSortBySalary() {
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        if (selectedGroup != null) {
            employeeList.clear();
            List<EmployeeEntity> entities = employeeDAO.findByGroupIdSortedBySalary(selectedGroup.getId());
            for (EmployeeEntity entity : entities) {
                Employee employee = new Employee(
                        entity.getFirstName(),
                        entity.getLastName(),
                        entity.getCondition(),
                        entity.getBirthYear(),
                        entity.getSalary()
                );
                employee.setId(entity.getId());
                employeeList.add(employee);
            }
        }
    }

    @FXML
    private void handleUpdateStatus() {
        Employee selectedEmployee = employeeTableView.getSelectionModel().getSelectedItem();
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        EmployeeCondition selectedStatus = statusComboBox.getValue();

        if (selectedEmployee == null || selectedGroup == null || selectedStatus == null) {
            showAlert("Error", "Missing Selection", "Please select an employee and a status.");
            return;
        }

        EmployeeEntity entity = employeeDAO.findById(selectedEmployee.getId());
        if (entity != null) {
            entity.setCondition(selectedStatus);
            employeeDAO.update(entity);
            updateEmployeeTable(selectedGroup.getId());
            refreshGroupTable();
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase();
        if (searchText.isEmpty()) {
            GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
            if (selectedGroup != null) {
                updateEmployeeTable(selectedGroup.getId());
            }
            return;
        }

        employeeList.clear();
        List<EmployeeEntity> results = employeeDAO.searchByName(searchText);
        for (EmployeeEntity entity : results) {
            Employee employee = new Employee(
                    entity.getFirstName(),
                    entity.getLastName(),
                    entity.getCondition(),
                    entity.getBirthYear(),
                    entity.getSalary()
            );
            employee.setId(entity.getId());
            employeeList.add(employee);
        }
    }

    @FXML
    private void handleAddRate() {
        GroupData selectedGroup = groupTableView.getSelectionModel().getSelectedItem();
        if (selectedGroup == null) {
            showAlert("Error", "No Selection", "Please select a group to rate.");
            return;
        }

        Dialog<RateEntity> dialog = new Dialog<>();
        dialog.setTitle("Add Rate");
        dialog.setHeaderText("Rate the group: " + selectedGroup.getName());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        Spinner<Integer> rateSpinner = new Spinner<>(0, 6, 3);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextArea commentArea = new TextArea();
        commentArea.setPrefRowCount(3);

        grid.add(new Label("Rate (0-6):"), 0, 0);
        grid.add(rateSpinner, 1, 0);
        grid.add(new Label("Date:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Comment:"), 0, 2);
        grid.add(commentArea, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                ClassEmployeeEntity group = classEmployeeDAO.findById(selectedGroup.getId());
                return new RateEntity(
                        rateSpinner.getValue(),
                        group,
                        datePicker.getValue(),
                        commentArea.getText()
                );
            }
            return null;
        });

        Optional<RateEntity> result = dialog.showAndWait();
        result.ifPresent(rate -> {
            rateDAO.save(rate);
            refreshGroupTable();
            updateGroupRatingLabel(selectedGroup.getId());
        });
    }

    @FXML
    private void handleExportToCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save CSV File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = fileChooser.showSaveDialog(groupTableView.getScene().getWindow());
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("Group,First Name,Last Name,Condition,Birth Year,Salary\n");

                List<Object[]> data = classEmployeeDAO.getDataForCSVExport();
                for (Object[] row : data) {
                    writer.write(String.format("%s,%s,%s,%s,%d,%.2f\n",
                            row[0], row[1], row[2], row[3], row[4], row[5]));
                }

                showAlert("Success", "Export Complete", "Data exported successfully to " + file.getName());
            } catch (IOException e) {
                showAlert("Error", "Export Failed", "Failed to export data: " + e.getMessage());
            }
        }
    }

    private Dialog<Employee> createEmployeeDialog(String title, Employee employee) {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText("Enter employee details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        TextField birthYearField = new TextField();
        birthYearField.setPromptText("Birth Year");
        TextField salaryField = new TextField();
        salaryField.setPromptText("Salary");
        ComboBox<EmployeeCondition> conditionComboBox = new ComboBox<>();
        conditionComboBox.setItems(FXCollections.observableArrayList(EmployeeCondition.values()));
        conditionComboBox.setValue(EmployeeCondition.OBECNY);

        if (employee != null) {
            firstNameField.setText(employee.getFirstName());
            lastNameField.setText(employee.getLastName());
            birthYearField.setText(String.valueOf(employee.getBirthYear()));
            salaryField.setText(String.valueOf(employee.getSalary()));
            conditionComboBox.setValue(employee.getCondition());
        }

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Birth Year:"), 0, 2);
        grid.add(birthYearField, 1, 2);
        grid.add(new Label("Salary:"), 0, 3);
        grid.add(salaryField, 1, 3);
        grid.add(new Label("Status:"), 0, 4);
        grid.add(conditionComboBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String firstName = firstNameField.getText();
                    String lastName = lastNameField.getText();
                    int birthYear = Integer.parseInt(birthYearField.getText());
                    double salary = Double.parseDouble(salaryField.getText());
                    EmployeeCondition condition = conditionComboBox.getValue();

                    return new Employee(firstName, lastName, condition, birthYear, salary);
                } catch (NumberFormatException e) {
                    showAlert("Error", "Invalid Input", "Please enter valid numbers for birth year and salary.");
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Helper class to represent group data in the table
    public static class GroupData {
        private Long id;
        private String name;
        private double fillPercentage;
        private int rateCount;
        private double averageRate;

        public GroupData(Long id, String name, double fillPercentage, int rateCount, double averageRate) {
            this.id = id;
            this.name = name;
            this.fillPercentage = fillPercentage;
            this.rateCount = rateCount;
            this.averageRate = averageRate;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getFillPercentage() {
            return fillPercentage;
        }

        public int getRateCount() {
            return rateCount;
        }

        public double getAverageRate() {
            return averageRate;
        }
    }
}