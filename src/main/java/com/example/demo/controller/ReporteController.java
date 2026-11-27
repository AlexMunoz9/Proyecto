package com.example.demo.controller;

import com.example.demo.service.ReportService;
import com.example.demo.config.ExportarExcel;
import com.example.demo.config.ExportarPDF;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.FileChooser;

import java.io.File;

public class ReporteController {

    @FXML private ToggleGroup grupoReportes;
    @FXML private ToggleButton btnReporteCalificaciones;
    @FXML private ToggleButton btnReporteEjecutivo;
    @FXML private Button btnPDF;
    @FXML private Button btnExcel;

    private final ReportService reportService;
    private Long usuarioId;

    public ReporteController() {
        this.reportService = new ReportService();
    }

    // Recibir el usuario autenticado
    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
        actualizarEstadoBotonesExportar();
    }

    @FXML
    public void initialize() {

        if (btnPDF != null) {
            btnPDF.setDisable(true);
        }

        if (btnExcel != null) {
            btnExcel.setDisable(true);
        }

        if (grupoReportes != null) {

            grupoReportes.selectedToggleProperty().addListener(
                    (obs, oldToggle, newToggle) -> {

                        if (newToggle == null && oldToggle != null) {
                            oldToggle.setSelected(true);
                            return;
                        }

                        actualizarEstadoBotonesExportar();
                    }
            );
        }

        actualizarEstadoBotonesExportar();
    }

    // Habilitar botones de exportación
    private void actualizarEstadoBotonesExportar() {

        boolean haySeleccion =
                usuarioId != null
                        && grupoReportes != null
                        && grupoReportes.getSelectedToggle() != null;

        if (btnPDF != null) {
            btnPDF.setDisable(!haySeleccion);
        }

        if (btnExcel != null) {
            btnExcel.setDisable(!haySeleccion);
        }
    }

    // Obtener plantilla seleccionada
    private String obtenerNombreJrxml() {

        if (btnReporteCalificaciones != null
                && btnReporteCalificaciones.isSelected()) {

            return "ReporteCalificaciones";
        }

        if (btnReporteEjecutivo != null
                && btnReporteEjecutivo.isSelected()) {

            return "ReporteEjecutivoCalidad";
        }

        return null;
    }

    private String obtenerNombreArchivoSugerido(
            String nombreJrxml,
            String extension
    ) {
        return nombreJrxml + "." + extension;
    }

    @FXML
    private void exportarPDF() {
        generarReporte("pdf");
    }

    @FXML
    private void exportarExcel() {
        generarReporte("xlsx");
    }

    // Generar reporte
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

        fc.setInitialFileName(
                obtenerNombreArchivoSugerido(
                        nombreJrxml,
                        extension
                )
        );

        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Reporte",
                        "*." + extension
                )
        );

        File archivo = fc.showSaveDialog(
                btnPDF != null && btnPDF.getScene() != null
                        ? btnPDF.getScene().getWindow()
                        : null
        );

        if (archivo == null) {
            return;
        }

        try {

            // Exportar con el ID del estudiante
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