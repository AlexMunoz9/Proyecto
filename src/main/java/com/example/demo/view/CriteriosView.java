package com.example.demo.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;

public class CriteriosView {

    private final Parent root;

    public CriteriosView() {
        this.root = cargarFxml();
    }

    private Parent cargarFxml() {
        URL fxmlUrl = getClass().getResource("/com/example/demo/criterios.fxml");
        if (fxmlUrl == null) {
            return vistaRespaldo("No se encontró /com/example/demo/criterios.fxml");
        }

        try {
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            return loader.load();
        } catch (IOException e) {
            return vistaRespaldo("Error al cargar criterios.fxml: " + e.getMessage());
        }
    }

    private Parent vistaRespaldo(String mensaje) {
        VBox box = new VBox(8);
        box.getStyleClass().add("dashboard-panel");
        Label titulo = new Label("Gestión de criterios");
        titulo.getStyleClass().add("panel-title");
        Label desc = new Label(mensaje);
        desc.getStyleClass().add("page-subtitle");
        box.getChildren().addAll(titulo, desc);
        return new StackPane(box);
    }

    public Parent getRoot() {
        return root;
    }
}