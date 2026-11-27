module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;

    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;
    requires net.sf.jasperreports.core;


    opens com.example.demo to javafx.fxml, org.hibernate.orm.core;

    exports com.example.demo;
    exports com.example.demo.app;
    opens com.example.demo.app to javafx.fxml, org.hibernate.orm.core;
    exports com.example.demo.model;
    opens com.example.demo.model to javafx.fxml, org.hibernate.orm.core;
    exports com.example.demo.dao;
    opens com.example.demo.dao to javafx.fxml, org.hibernate.orm.core;
    exports com.example.demo.view;
    opens com.example.demo.view to javafx.fxml, org.hibernate.orm.core;
    exports com.example.demo.util;
    opens com.example.demo.util to javafx.fxml, org.hibernate.orm.core;
}
