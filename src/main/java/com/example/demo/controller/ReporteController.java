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

    public ReporteController() {
        this.reportService = new ReportService();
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
            grupoReportes.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
                // Evita que al hacer clic sobre el mismo botón activo quede sin selección
                if (newToggle == null && oldToggle != null) {
                    oldToggle.setSelected(true);
                    return;
                }
                actualizarEstadoBotonesExportar();
            });
        }

        actualizarEstadoBotonesExportar();
    }

    private void actualizarEstadoBotonesExportar() {
        boolean haySeleccion = grupoReportes != null && grupoReportes.getSelectedToggle() != null;
        if (btnPDF != null) {
            btnPDF.setDisable(!haySeleccion);
        }
        if (btnExcel != null) {
            btnExcel.setDisable(!haySeleccion);
        }
    }

    private String obtenerNombreJrxml() {
        if (btnReporteCalificaciones != null && btnReporteCalificaciones.isSelected()) {
            return "ReporteCalificaciones";
        }
        if (btnReporteEjecutivo != null && btnReporteEjecutivo.isSelected()) {
            return "ReporteEjecutivoCalidad";
        }
        return null;
    }

    private String obtenerNombreArchivoSugerido(String nombreJrxml, String extension) {
        return nombreJrxml + "." + extension;
    }

    @FXML
    private void exportarPDF() {
        generarReporte("PDF");
    }

    @FXML
    private void exportarExcel() {
        generarReporte("xlsx");
    }

    private void generarReporte(String extension) {
        String nombreJrxml = obtenerNombreJrxml();
        if (nombreJrxml == null) {
            new Alert(Alert.AlertType.WARNING, "Primero selecciona qué reporte deseas generar.")
                    .showAndWait();
            return;
        }

        FileChooser fc = new FileChooser();
        fc.setInitialFileName(obtenerNombreArchivoSugerido(nombreJrxml, extension));
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Reporte", "*." + extension)
        );
        File archivo = fc.showSaveDialog(null);
        if (archivo == null) {
            return;
        }
        try {
            if (extension.equals("PDF")) {
                reportService.exportar(new ExportarPDF(), archivo, extension, nombreJrxml);
            } else {
                reportService.exportar(new ExportarExcel(), archivo, extension, nombreJrxml);
            }
            new Alert(Alert.AlertType.INFORMATION, "Reporte exported successfully").showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}