
module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;

    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;

    opens com.example.demo to javafx.fxml, org.hibernate.orm.core;

    exports com.example.demo;
}
