
package com.example.demo.view;

import com.example.demo.model.AlertaAcademica;
import com.example.demo.service.SeguimientoService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AlertasView {

    private final SeguimientoService seguimientoService;
    private final Long usuarioId;

    private ComboBox<String> asignaturaCombo;
    private TextField corte1Field;
    private TextField corte2Field;
    private TextField corte3Field;

    private Label estadoLabel;
    private Label puntosLabel;
    private Label pendientesLabel;
    private Label descripcionLabel;

    public AlertasView() {
        this(null);
    }

    public AlertasView(Long usuarioId) {
        this.usuarioId = usuarioId;
        seguimientoService = new SeguimientoService();
    }

    public Parent getView() {

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #F5F6FA;");

        Label titulo = new Label("Alertas Académicas");

        titulo.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitulo = new Label(
                "Monitoreo de riesgos y rendimiento académico"
        );

        asignaturaCombo = new ComboBox<>();

        asignaturaCombo.getItems().addAll(
                "Programación",
                "Matemáticas",
                "Inglés"
        );

        asignaturaCombo.setPromptText("Seleccionar asignatura");
        asignaturaCombo.setMaxWidth(Double.MAX_VALUE);

        corte1Field = crearCampo("Primer corte");
        corte2Field = crearCampo("Segundo corte");
        corte3Field = crearCampo("Tercer corte");

        VBox notasBox = new VBox(12);

        notasBox.getChildren().addAll(
                crearFila("Primer corte", corte1Field),
                crearFila("Segundo corte", corte2Field),
                crearFila("Tercer corte", corte3Field)
        );

        Button consultarButton = new Button("Consultar alertas");

        consultarButton.setStyle(
                "-fx-background-color: #2563EB;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 20;"
        );

        consultarButton.setOnAction(
                event -> consultarAlertas()
        );

        estadoLabel = crearResultado("Sin consultar");
        puntosLabel = crearResultado("0 puntos");
        pendientesLabel = crearResultado("0 cortes");

        descripcionLabel = new Label(
                "Selecciona una asignatura para consultar su estado."
        );

        descripcionLabel.setWrapText(true);

        VBox alertaCard = new VBox(15);

        alertaCard.setPadding(new Insets(20));

        alertaCard.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E5E7EB;" +
                        "-fx-border-radius: 12;"
        );

        alertaCard.getChildren().addAll(
                new Label("Estado académico"),
                estadoLabel,
                crearSeparador(),
                crearFila("Puntos necesarios", puntosLabel),
                crearFila("Cortes pendientes", pendientesLabel),
                crearSeparador(),
                new Label("Descripción"),
                descripcionLabel
        );

        root.getChildren().addAll(
                titulo,
                subtitulo,
                new Label("Asignatura"),
                asignaturaCombo,
                new Label("Calificaciones"),
                notasBox,
                consultarButton,
                new Label("Resultado de la alerta"),
                alertaCard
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
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
        );

        return label;
    }

    private HBox crearFila(String titulo, Node contenido) {

        HBox fila = new HBox(15);
        fila.setAlignment(Pos.CENTER_LEFT);

        Label nombre = new Label(titulo);
        nombre.setMinWidth(130);

        fila.getChildren().addAll(nombre, contenido);

        return fila;
    }

    private Region crearSeparador() {

        Region linea = new Region();

        linea.setPrefHeight(1);
        linea.setStyle("-fx-background-color: #E5E7EB;");

        return linea;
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

    private void consultarAlertas() {

        try {

            if (asignaturaCombo.getValue() == null) {
                descripcionLabel.setText(
                        "Selecciona una asignatura."
                );
                return;
            }

            Integer corte1 = obtenerNota(corte1Field);
            Integer corte2 = obtenerNota(corte2Field);
            Integer corte3 = obtenerNota(corte3Field);

            if (corte1 == null && corte2 == null && corte3 == null) {
                descripcionLabel.setText(
                        "Ingresa al menos una calificación."
                );
                return;
            }

            AlertaAcademica alerta =
                    seguimientoService.generarAlerta(
                            corte1,
                            corte2,
                            corte3
                    );

            estadoLabel.setText(alerta.getEstado());

            puntosLabel.setText(
                    alerta.getPuntosNecesarios() + " puntos"
            );

            pendientesLabel.setText(
                    alerta.getCortesPendientes() + " cortes"
            );

            descripcionLabel.setText(
                    alerta.getDescripcion()
            );

            if (alerta.getEstado().equals("Situación favorable")
                    || alerta.getEstado().equals("Meta alcanzada")) {

                estadoLabel.setStyle(
                        "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: #16A34A;"
                );

            } else if (alerta.getEstado().equals("Precaución")) {

                estadoLabel.setStyle(
                        "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: #D97706;"
                );

            } else {

                estadoLabel.setStyle(
                        "-fx-font-size: 20px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: #DC2626;"
                );
            }

        } catch (NumberFormatException e) {

            descripcionLabel.setText(
                    "Ingresa únicamente números enteros."
            );

        } catch (IllegalArgumentException e) {

            descripcionLabel.setText(e.getMessage());
        }
    }
}
