package com.example.demo.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DashboardView {

    private final BorderPane root = new BorderPane();
    private final StackPane content = new StackPane();

    private VBox sidebar;
    private Label pageTitle;
    private Label pageSubtitle;

    public DashboardView() {
        construirInterfaz();
        mostrarInicio();
    }

    public BorderPane getRoot() {
        return root;
    }

    private void construirInterfaz() {
        root.getStyleClass().add("app-root");

        sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(235);
        sidebar.setMinWidth(235);

        Label logo = new Label("◆  QualityTrack");
        logo.getStyleClass().add("logo");

        Label version = new Label("Sistema de Gestión de Calidad");
        version.getStyleClass().add("sidebar-subtitle");

        sidebar.getChildren().addAll(
                logo,
                version,
                new Separator()
        );

        agregarMenu("Inicio", this::mostrarInicio);
        agregarMenu("Criterios", this::mostrarCriterios);
        agregarMenu("Evaluaciones", () ->
                mostrarSeccion("Evaluaciones"));
        agregarMenu("Acciones correctivas", () ->
                mostrarSeccion("Acciones correctivas"));
        agregarMenu("Reportes", () ->
                mostrarSeccion("Reportes"));

        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);

        Label footer = new Label("QualityTrack  |  v1.0");
        footer.getStyleClass().add("sidebar-subtitle");

        sidebar.getChildren().addAll(espacio, footer);

        VBox mainArea = new VBox(20);
        mainArea.getStyleClass().add("main-area");

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titles = new VBox(5);
        pageTitle = new Label();
        pageTitle.getStyleClass().add("page-title");

        pageSubtitle = new Label();
        pageSubtitle.getStyleClass().add("page-subtitle");

        titles.getChildren().addAll(
                pageTitle, pageSubtitle
        );

        Region headerSpace = new Region();
        HBox.setHgrow(headerSpace, Priority.ALWAYS);

        Label usuario = new Label("Administrador");
        usuario.getStyleClass().add("user-label");

        header.getChildren().addAll(
                titles, headerSpace, usuario
        );

        VBox.setVgrow(content, Priority.ALWAYS);
        mainArea.getChildren().addAll(header, content);

        root.setLeft(sidebar);
        root.setCenter(mainArea);
    }

    private void agregarMenu(String nombre, Runnable accion) {
        Button boton = new Button(nombre);
        boton.getStyleClass().add("menu-button");
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);
        boton.setOnAction(e -> accion.run());

        sidebar.getChildren().add(boton);
    }

    private void mostrarInicio() {
        pageTitle.setText("Panel de control");
        pageSubtitle.setText(
                "Resumen general del sistema de calidad"
        );

        VBox dashboard = new VBox(20);

        HBox indicadores = new HBox(15);

        indicadores.getChildren().addAll(
                crearIndicador("Evaluaciones", "24",
                        "Registros realizados"),
                crearIndicador("Calidad promedio", "91%",
                        "Resultado general"),
                crearIndicador("Acciones abiertas", "7",
                        "Pendientes"),
                crearIndicador("Acciones cerradas", "15",
                        "Finalizadas")
        );

        HBox graficas = new HBox(20);

        VBox panelCalidad = crearPanel(
                "Distribución de calidad",
                crearGraficaCircular()
        );

        VBox panelTendencia = crearPanel(
                "Tendencia de evaluaciones",
                crearGraficaLineal()
        );

        HBox.setHgrow(panelCalidad, Priority.ALWAYS);
        HBox.setHgrow(panelTendencia, Priority.ALWAYS);

        graficas.getChildren().addAll(
                panelCalidad, panelTendencia
        );

        HBox panelesInferiores = new HBox(20);

        VBox acciones = crearPanel(
                "Acciones correctivas por estado",
                crearGraficaBarras()
        );

        VBox actividad = crearPanel(
                "Actividad reciente",
                crearActividad()
        );

        HBox.setHgrow(acciones, Priority.ALWAYS);
        HBox.setHgrow(actividad, Priority.ALWAYS);

        panelesInferiores.getChildren().addAll(
                acciones, actividad
        );

        dashboard.getChildren().addAll(
                indicadores,
                graficas,
                panelesInferiores
        );

        ScrollPane scroll = new ScrollPane(dashboard);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("dashboard-scroll");

        content.getChildren().setAll(scroll);
    }

    private VBox crearIndicador(
            String titulo, String valor, String descripcion) {

        VBox tarjeta = new VBox(12);
        tarjeta.getStyleClass().add("indicator-card");

        Label tituloLabel = new Label(titulo);
        tituloLabel.getStyleClass().add("indicator-title");

        Label valorLabel = new Label(valor);
        valorLabel.getStyleClass().add("indicator-value");

        Label descripcionLabel = new Label(descripcion);
        descripcionLabel.getStyleClass().add(
                "indicator-description"
        );

        tarjeta.getChildren().addAll(
                tituloLabel, valorLabel, descripcionLabel
        );

        HBox.setHgrow(tarjeta, Priority.ALWAYS);
        tarjeta.setMaxWidth(Double.MAX_VALUE);

        return tarjeta;
    }

    private VBox crearPanel(String titulo, Node contenido) {
        VBox panel = new VBox(15);
        panel.getStyleClass().add("dashboard-panel");

        Label encabezado = new Label(titulo);
        encabezado.getStyleClass().add("panel-title");

        panel.getChildren().addAll(
                encabezado, contenido
        );

        panel.setMaxWidth(Double.MAX_VALUE);
        return panel;
    }

    private PieChart crearGraficaCircular() {
        PieChart grafica = new PieChart();

        grafica.getData().addAll(
                new PieChart.Data("Excelente", 45),
                new PieChart.Data("Bueno", 30),
                new PieChart.Data("Regular", 15),
                new PieChart.Data("Deficiente", 10)
        );

        grafica.setLegendVisible(true);
        grafica.setLabelsVisible(false);
        grafica.setPrefHeight(270);

        return grafica;
    }

    private LineChart<String, Number> crearGraficaLineal() {
        CategoryAxis ejeX = new CategoryAxis();
        NumberAxis ejeY = new NumberAxis(0, 100, 20);

        LineChart<String, Number> grafica =
                new LineChart<>(ejeX, ejeY);

        grafica.setLegendVisible(false);
        grafica.setAnimated(false);
        grafica.setPrefHeight(270);

        XYChart.Series<String, Number> serie =
                new XYChart.Series<>();

        serie.getData().addAll(
                new XYChart.Data<>("Ene", 68),
                new XYChart.Data<>("Feb", 72),
                new XYChart.Data<>("Mar", 75),
                new XYChart.Data<>("Abr", 78),
                new XYChart.Data<>("May", 87),
                new XYChart.Data<>("Jun", 92)
        );

        grafica.getData().add(serie);
        return grafica;
    }

    private BarChart<String, Number> crearGraficaBarras() {
        CategoryAxis ejeX = new CategoryAxis();
        NumberAxis ejeY = new NumberAxis();

        BarChart<String, Number> grafica =
                new BarChart<>(ejeX, ejeY);

        grafica.setLegendVisible(false);
        grafica.setAnimated(false);
        grafica.setPrefHeight(250);

        XYChart.Series<String, Number> serie =
                new XYChart.Series<>();

        serie.getData().addAll(
                new XYChart.Data<>("Abiertas", 7),
                new XYChart.Data<>("En proceso", 5),
                new XYChart.Data<>("Cerradas", 15)
        );

        grafica.getData().add(serie);
        return grafica;
    }

    private VBox crearActividad() {
        VBox lista = new VBox(15);

        lista.getChildren().addAll(
                crearActividadItem(
                        "Evaluación registrada",
                        "Proyecto de calidad"),
                crearActividadItem(
                        "Acción correctiva",
                        "Revisión pendiente"),
                crearActividadItem(
                        "Criterio actualizado",
                        "Cumplimiento de requisitos")
        );

        return lista;
    }

    private VBox crearActividadItem(
            String titulo, String detalle) {

        VBox item = new VBox(5);
        item.getStyleClass().add("activity-item");

        Label nombre = new Label(titulo);
        nombre.getStyleClass().add("activity-title");

        Label descripcion = new Label(detalle);
        descripcion.getStyleClass().add(
                "activity-description"
        );

        item.getChildren().addAll(
                nombre, descripcion
        );

        return item;
    }

    private void mostrarSeccion(String nombre) {
        pageTitle.setText(nombre);
        pageSubtitle.setText("Módulo de QualityTrack");

        VBox panel = new VBox(15);
        panel.getStyleClass().add("dashboard-panel");

        Label titulo = new Label(nombre);
        titulo.getStyleClass().add("panel-title");

        Label mensaje = new Label(
                "La interfaz de este módulo se conectará " +
                        "con las funciones existentes del proyecto."
        );

        mensaje.setWrapText(true);

        panel.getChildren().addAll(
                titulo, mensaje
        );

        content.getChildren().setAll(panel);
    }

    private void mostrarCriterios(){
        pageTitle.setText("Gestión de criterios");
        pageSubtitle.setText(
                "Administración de criterios y pesos porcentuales"
        );

        CriteriosView criteriosView = new CriteriosView();
        Node vista = criteriosView.getRoot();

        if (vista instanceof BorderPane bp) {
            bp.setPadding(javafx.geometry.Insets.EMPTY);
        }

        content.getChildren().setAll(vista);
    }
}
