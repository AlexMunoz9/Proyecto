
package com.example.demo.view;

import com.example.demo.model.AlertaAcademica;
import com.example.demo.service.SeguimientoService;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SeguimientoView {

    private final SeguimientoService seguimientoService;
    private final Long usuarioId;

    private ComboBox<String> asignaturaCombo;
    private TextField corte1Field;
    private TextField corte2Field;
    private TextField corte3Field;

    private Label acumuladoLabel;
    private Label promedioLabel;
    private Label necesariosLabel;
    private Label estadoLabel;
    private Label mensajeLabel;

    public SeguimientoView() {
        this(null);
    }

    public SeguimientoView(Long usuarioId) {
        this.usuarioId = usuarioId;
        seguimientoService = new SeguimientoService();
    }

    public Parent getView() {

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #F5F6FA;");

        Label titulo = new Label("Seguimiento Académico");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Label subtitulo = new Label(
                "Consulta tus calificaciones y rendimiento académico"
        );

        asignaturaCombo = new ComboBox<>();
        asignaturaCombo.getItems().addAll(
                "Programación",
                "Matemáticas",
                "Inglés"
        );

        asignaturaCombo.setPromptText("Seleccionar asignatura");
        asignaturaCombo.setMaxWidth(Double.MAX_VALUE);

        corte1Field = crearCampo("Nota del primer corte");
        corte2Field = crearCampo("Nota del segundo corte");
        corte3Field = crearCampo("Nota del tercer corte");

        GridPane notasGrid = new GridPane();
        notasGrid.setHgap(15);
        notasGrid.setVgap(12);

        notasGrid.add(new Label("Primer corte"), 0, 0);
        notasGrid.add(corte1Field, 1, 0);

        notasGrid.add(new Label("Segundo corte"), 0, 1);
        notasGrid.add(corte2Field, 1, 1);

        notasGrid.add(new Label("Tercer corte"), 0, 2);
        notasGrid.add(corte3Field, 1, 2);

        Button calcularButton = new Button("Calcular seguimiento");

        calcularButton.setStyle(
                "-fx-background-color: #2563EB;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 20;"
        );

        calcularButton.setOnAction(event -> calcularSeguimiento());

        acumuladoLabel = crearResultado("0 puntos");
        promedioLabel = crearResultado("0.00");
        necesariosLabel = crearResultado("0 puntos");
        estadoLabel = crearResultado("Sin calcular");

        VBox resultados = new VBox(15);

        resultados.getChildren().addAll(
                crearTarjeta("Puntos acumulados", acumuladoLabel),
                crearTarjeta("Promedio académico", promedioLabel),
                crearTarjeta("Puntos necesarios para aprobar", necesariosLabel),
                crearTarjeta("Estado académico", estadoLabel)
        );

        mensajeLabel = new Label();
        mensajeLabel.setWrapText(true);

        root.getChildren().addAll(
                titulo,
                subtitulo,
                new Label("Asignatura"),
                asignaturaCombo,
                new Label("Calificaciones por corte"),
                notasGrid,
                calcularButton,
                new Label("Resultados académicos"),
                resultados,
                mensajeLabel
        );

        return root;
    }

    private TextField crearCampo(String texto) {

        TextField campo = new TextField();
        campo.setPromptText(texto);
        campo.setMaxWidth(Double.MAX_VALUE);

        return campo;
    }

    private Label crearResultado(String texto) {

        Label label = new Label(texto);

        label.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        return label;
    }

    private VBox crearTarjeta(String titulo, Label resultado) {

        VBox tarjeta = new VBox(8);

        tarjeta.setPadding(new Insets(15));

        tarjeta.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E5E7EB;" +
                        "-fx-border-radius: 10;"
        );

        Label nombre = new Label(titulo);

        tarjeta.getChildren().addAll(nombre, resultado);

        return tarjeta;
    }

    private Integer obtenerNota(TextField campo) {

        String valor = campo.getText().trim();

        if (valor.isEmpty()) {
            return null;
        }

        int nota = Integer.parseInt(valor);

        if (nota < 0 || nota > 100) {
            throw new IllegalArgumentException(
                    "Las notas deben estar entre 0 y 100."
            );
        }

        return nota;
    }

    private void calcularSeguimiento() {

        try {

            if (asignaturaCombo.getValue() == null) {
                mensajeLabel.setText("Selecciona una asignatura.");
                return;
            }

            Integer corte1 = obtenerNota(corte1Field);
            Integer corte2 = obtenerNota(corte2Field);
            Integer corte3 = obtenerNota(corte3Field);

            if (corte1 == null && corte2 == null && corte3 == null) {
                mensajeLabel.setText(
                        "Ingresa al menos una calificación."
                );
                return;
            }

            int acumulado = seguimientoService.obtenerPuntosAcumulados(
                    corte1, corte2, corte3
            );

            double promedio = seguimientoService.obtenerPromedio(
                    corte1, corte2, corte3
            );

            AlertaAcademica alerta = seguimientoService.generarAlerta(
                    corte1, corte2, corte3
            );

            acumuladoLabel.setText(acumulado + " puntos");

            promedioLabel.setText(
                    String.format("%.2f", promedio)
            );

            necesariosLabel.setText(
                    alerta.getPuntosNecesarios() + " puntos"
            );

            estadoLabel.setText(alerta.getEstado());

            mensajeLabel.setText(alerta.getDescripcion());

        } catch (NumberFormatException e) {

            mensajeLabel.setText(
                    "Ingresa únicamente números enteros."
            );

        } catch (IllegalArgumentException e) {

            mensajeLabel.setText(e.getMessage());
        }
    }
}
