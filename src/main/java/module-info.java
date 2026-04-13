module com.example.javafx_project1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires org.hibernate.orm.core;
    requires java.persistence;




    requires java.naming;
    requires java.sql;
    requires java.xml.bind;  // Dodaj tę linię


      // Dodaj tę linię
         // I tę jeśli jej nie ma
    //requires org.hibernate.orm.core;
    opens com.example.javafx_project1.entity to org.hibernate.orm.core;

    opens com.example.javafx_project1 to javafx.fxml;
    exports com.example.javafx_project1;
    exports com.example.javafx_project1.controller;
    opens com.example.javafx_project1.controller to javafx.fxml;
    exports com.example.javafx_project1.model;
    opens com.example.javafx_project1.model to javafx.fxml;






}