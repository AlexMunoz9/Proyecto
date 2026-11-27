package com.example.demo.view;

import com.example.demo.service.ReportService;
import com.example.demo.config.ExportarExcel;
import com.example.demo.config.ExportarPDF;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;

public class ReporteView {

    private final Long usuarioId;

    private final ReportService reportService = new ReportService();

    private final VBox root = new VBox(20);

    private final ToggleGroup grupoReportes = new ToggleGroup();

    private final ToggleButton btnReporteCalificaciones =
            new ToggleButton("Reporte de calificaciones");

    private final ToggleButton btnReporteEjecutivo =
            new ToggleButton("Reporte ejecutivo de calidad");

    private final Button btnPDF = new Button("Exportar PDF");
    private final Button btnExcel = new Button("Exportar Excel");

    private final Label estadoSeleccionLabel =
            new Label("Selecciona un tipo de reporte para habilitar la exportación.");

    public ReporteView() {
        this(null);
    }

    public ReporteView(Long usuarioId) {
        this.usuarioId = usuarioId;
        construirVista();
    }

    public Parent getView() {
        return root;
    }

    public Parent getRoot() {
        return root;
    }

    // Construcción de la interfaz
    private void construirVista() {

        root.setPadding(new Insets(5));
        root.getStyleClass().add("academic-module");

        Label titulo = new Label("Generación de reportes");
        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label(
                "Elige el reporte que deseas generar y exporta "
                        + "los resultados en formato PDF o Excel."
        );

        subtitulo.getStyleClass().add("page-subtitle");
        subtitulo.setWrapText(true);

        root.getChildren().addAll(titulo, subtitulo);

        if (usuarioId == null) {
            Label aviso = new Label(
                    "Inicia sesión para generar reportes."
            );

            aviso.setWrapText(true);
            root.getChildren().add(aviso);
            return;
        }

        configurarControles();

        root.getChildren().addAll(
                crearPanelTipoReporte(),
                crearPanelExportacion()
        );

        actualizarEstadoBotones();
    }

    // Configuración de botones
    private void configurarControles() {

        btnReporteCalificaciones.setToggleGroup(grupoReportes);
        btnReporteEjecutivo.setToggleGroup(grupoReportes);

        btnReporteCalificaciones.setFocusTraversable(false);
        btnReporteEjecutivo.setFocusTraversable(false);

        btnReporteCalificaciones.setMaxWidth(Double.MAX_VALUE);
        btnReporteEjecutivo.setMaxWidth(Double.MAX_VALUE);

        btnReporteCalificaciones.setPrefHeight(42);
        btnReporteEjecutivo.setPrefHeight(42);

        btnReporteCalificaciones.getStyleClass().add("menu-button");
        btnReporteEjecutivo.getStyleClass().add("menu-button");

        grupoReportes.selectedToggleProperty().addListener(
                (obs, oldToggle, newToggle) -> {

                    if (newToggle == null && oldToggle != null) {
                        oldToggle.setSelected(true);
                        return;
                    }

                    actualizarEstadoBotones();
                }
        );

        btnPDF.setMaxWidth(Double.MAX_VALUE);
        btnExcel.setMaxWidth(Double.MAX_VALUE);

        btnPDF.setPrefHeight(42);
        btnExcel.setPrefHeight(42);

        btnPDF.getStyleClass().add("primary-button");
        btnExcel.getStyleClass().add("primary-button");

        btnPDF.setOnAction(e -> generarReporte("pdf"));
        btnExcel.setOnAction(e -> generarReporte("xlsx"));
    }

    // Panel de selección del reporte
    private VBox crearPanelTipoReporte() {

        Label titulo = new Label("1. Tipo de reporte");
        titulo.getStyleClass().add("panel-title");

        Label descripcion = new Label(
                "Selecciona cuál de los reportes disponibles deseas consultar."
        );

        descripcion.getStyleClass().add("page-subtitle");
        descripcion.setWrapText(true);

        HBox botonesReporte = new HBox(
                15,
                btnReporteCalificaciones,
                btnReporteEjecutivo
        );

        botonesReporte.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(btnReporteCalificaciones, Priority.ALWAYS);
        HBox.setHgrow(btnReporteEjecutivo, Priority.ALWAYS);

        estadoSeleccionLabel.getStyleClass().add("page-subtitle");
        estadoSeleccionLabel.setWrapText(true);

        VBox panel = new VBox(
                15,
                titulo,
                descripcion,
                botonesReporte,
                estadoSeleccionLabel
        );

        panel.getStyleClass().add("dashboard-panel");
        panel.setPadding(new Insets(20));

        return panel;
    }

    // Panel de exportación
    private VBox crearPanelExportacion() {

        Label titulo = new Label("2. Formato de exportación");
        titulo.getStyleClass().add("panel-title");

        Label descripcion = new Label(
                "Los botones de exportación se habilitan al elegir un reporte."
        );

        descripcion.getStyleClass().add("page-subtitle");
        descripcion.setWrapText(true);

        HBox botonesFormato = new HBox(15, btnPDF, btnExcel);

        botonesFormato.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(btnPDF, Priority.ALWAYS);
        HBox.setHgrow(btnExcel, Priority.ALWAYS);

        VBox panel = new VBox(
                15,
                titulo,
                descripcion,
                botonesFormato
        );

        panel.getStyleClass().add("dashboard-panel");
        panel.setPadding(new Insets(20));

        return panel;
    }

    // Actualizar estado de los botones
    private void actualizarEstadoBotones() {

        String plantilla = obtenerNombreJrxml();

        boolean haySeleccion =
                plantilla != null && usuarioId != null;

        btnPDF.setDisable(!haySeleccion);
        btnExcel.setDisable(!haySeleccion);

        if (!haySeleccion) {

            estadoSeleccionLabel.setText(
                    "Selecciona un tipo de reporte para habilitar la exportación."
            );

        } else if (btnReporteCalificaciones.isSelected()) {

            estadoSeleccionLabel.setText(
                    "Reporte seleccionado: Reporte de calificaciones."
            );

        } else {

            estadoSeleccionLabel.setText(
                    "Reporte seleccionado: Reporte ejecutivo de calidad."
            );
        }
    }

    // Seleccionar plantilla JasperReports
    private String obtenerNombreJrxml() {

        if (btnReporteCalificaciones.isSelected()) {
            return "ReporteCalificaciones";
        }

        if (btnReporteEjecutivo.isSelected()) {
            return "ReporteEjecutivoCalidad";
        }

        return null;
    }

    // Generar y exportar reporte
    private void generarReporte(String extension) {

        if (usuarioId == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Debes iniciar sesión para generar reportes."
            );

            return;
        }

        String nombreJrxml = obtenerNombreJrxml();

        if (nombreJrxml == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Primero selecciona qué reporte deseas generar."
            );

            return;
        }

        FileChooser fc = new FileChooser();

        fc.setTitle("Guardar reporte");
        fc.setInitialFileName(nombreJrxml + "." + extension);

        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Reporte (*." + extension + ")",
                        "*." + extension
                )
        );

        File archivo = fc.showSaveDialog(
                root.getScene() != null
                        ? root.getScene().getWindow()
                        : null
        );

        if (archivo == null) {
            return;
        }

        try {

            // Enviar el ID del estudiante al servicio
            if ("pdf".equalsIgnoreCase(extension)) {

                reportService.exportar(
                        new ExportarPDF(),
                        archivo,
                        extension,
                        nombreJrxml,
                        usuarioId
                );

            } else {

                reportService.exportar(
                        new ExportarExcel(),
                        archivo,
                        extension,
                        nombreJrxml,
                        usuarioId
                );
            }

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Reporte exportado correctamente."
            );

        } catch (Exception e) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al generar el reporte: " + e.getMessage()
            );
        }
    }

    // Mostrar mensajes
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String mensaje
    ) {

        Alert alert = new Alert(tipo);

        alert.setTitle("Reportes");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        alert.showAndWait();
    }
}