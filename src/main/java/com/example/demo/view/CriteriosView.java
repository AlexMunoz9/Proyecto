package com.example.demo.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;

// Vista encargada de cargar y exponer la interfaz FXML de criterios
public class CriteriosView {

    // Contenedor raíz de la vista cargada (o la vista de respaldo si falla)
    private final Parent root;

    // Inicializa la vista cargando el archivo FXML al crear el objeto
    public CriteriosView() {
        this.root = cargarFxml();
    }

    // Busca y carga criterios.fxml; si hay algún problema, devuelve una vista alternativa
    private Parent cargarFxml() {
        // Obtiene la ruta del recurso FXML dentro del classpath
        URL fxmlUrl = getClass().getResource("/com/example/demo/criterios.fxml");
        // Si el archivo no existe en esa ruta, muestra un mensaje de aviso en pantalla
        if (fxmlUrl == null) {
            return vistaRespaldo("No se encontró /com/example/demo/criterios.fxml");
        }

        try {
            // Crea el cargador de FXML y construye el árbol de nodos de la interfaz
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            return loader.load();
        } catch (IOException e) {
            // Si ocurre un error de lectura o sintaxis en el FXML, muestra el detalle
            return vistaRespaldo("Error al cargar criterios.fxml: " + e.getMessage());
        }
    }

    // Construye una tarjeta simple con el error para no dejar la pantalla vacía
    private Parent vistaRespaldo(String mensaje) {
        // Crea un contenedor vertical con 8px de separación
        VBox box = new VBox(8);
        // Aplica el estilo de tarjeta del dashboard
        box.getStyleClass().add("dashboard-panel");

        // Crea el título y le asigna su clase CSS
        Label titulo = new Label("Gestión de criterios");
        titulo.getStyleClass().add("panel-title");

        // Crea la descripción del error y le asigna su clase CSS
        Label desc = new Label(mensaje);
        desc.getStyleClass().add("page-subtitle");

        // Agrega el título y la descripción al VBox y lo centra en un StackPane
        box.getChildren().addAll(titulo, desc);
        return new StackPane(box);
    }

    // Devuelve el nodo raíz para insertarlo en el contenedor principal (como DashboardView)
    public Parent getRoot() {
        return root;
    }
}