package com.example.demo.view;

import com.example.demo.service.SeguimientoService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class AlertasView {

    private final Long usuarioId;

    private final SeguimientoService seguimientoService =
            new SeguimientoService();

    private final VBox root = new VBox(20);

    private final VBox resultados = new VBox(15);

    private final ComboBox<String> semestreCombo =
            new ComboBox<>();

    private final ComboBox<String> estadoCombo =
            new ComboBox<>();

    private final Label totalLabel = new Label("0");

    private final Label precaucionLabel = new Label("0");

    private final Label riesgoLabel = new Label("0");

    private final Label aprobadasLabel = new Label("0");

    public AlertasView() {
        this(null);
    }

    public AlertasView(Long usuarioId) {

        this.usuarioId = usuarioId;

        construirVista();
    }

    public Parent getView() {
        return root;
    }

    public Parent getRoot() {
        return root;
    }

    // Construir la interfaz

    private void construirVista() {

        root.setPadding(new Insets(5));

        root.getStyleClass().add("academic-module");

        Label titulo = new Label(
                "Alertas académicas"
        );

        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label(
                "Identifica las asignaturas que requieren "
                        + "mayor atención y mejora tu rendimiento."
        );

        subtitulo.getStyleClass().add("page-subtitle");

        subtitulo.setWrapText(true);

        root.getChildren().addAll(
                titulo,
                subtitulo
        );

        if (usuarioId == null) {

            root.getChildren().add(
                    new Label("Inicia sesión para continuar.")
            );

            return;
        }

        configurarFiltros();

        HBox indicadores = new HBox(
                15,

                crearIndicador(
                        "Alertas activas",
                        totalLabel
                ),

                crearIndicador(
                        "Precaución",
                        precaucionLabel
                ),

                crearIndicador(
                        "Riesgo alto o imposible",
                        riesgoLabel
                ),

                crearIndicador(
                        "Metas alcanzadas",
                        aprobadasLabel
                )
        );

        root.getChildren().addAll(
                indicadores,
                crearPanelFiltros(),
                resultados
        );

        cargarAlertas();
    }

    // Configurar filtros

    private void configurarFiltros() {

        semestreCombo.getItems().add(
                "Todos los semestres"
        );

        for (int i = 1; i <= 10; i++) {

            semestreCombo.getItems().add(
                    "Semestre " + i
            );
        }

        semestreCombo.setValue(
                "Todos los semestres"
        );

        estadoCombo.getItems().addAll(
                "Todos los estados",
                "Solo alertas activas",
                "Meta alcanzada",
                "Situación favorable",
                "Precaución",
                "Riesgo alto",
                "Imposible aprobar"
        );

        estadoCombo.setValue(
                "Todos los estados"
        );

        semestreCombo.setMaxWidth(Double.MAX_VALUE);

        estadoCombo.setMaxWidth(Double.MAX_VALUE);

        semestreCombo.setOnAction(
                e -> cargarAlertas()
        );

        estadoCombo.setOnAction(
                e -> cargarAlertas()
        );
    }

    private VBox crearPanelFiltros() {

        Label titulo = new Label(
                "Filtros de alertas"
        );

        titulo.getStyleClass().add("panel-title");

        VBox semestre = new VBox(
                8,
                new Label("Semestre"),
                semestreCombo
        );

        VBox estado = new VBox(
                8,
                new Label("Estado académico"),
                estadoCombo
        );

        HBox.setHgrow(
                semestre,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                estado,
                Priority.ALWAYS
        );

        Button actualizar = new Button(
                "Actualizar alertas"
        );

        actualizar.getStyleClass().add(
                "primary-button"
        );

        actualizar.setOnAction(
                e -> cargarAlertas()
        );

        HBox filtros = new HBox(
                15,
                semestre,
                estado,
                actualizar
        );

        filtros.setAlignment(Pos.BOTTOM_LEFT);

        VBox panel = new VBox(
                15,
                titulo,
                filtros
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
    }

    private Integer obtenerSemestre() {

        String valor = semestreCombo.getValue();

        if (valor == null
                || valor.equals("Todos los semestres")) {

            return null;
        }

        return Integer.parseInt(
                valor.replace("Semestre ", "")
        );
    }

    // Cargar las alertas reales del usuario

    private void cargarAlertas() {

        resultados.getChildren().clear();

        try {

            List<SeguimientoService.ResumenAsignatura>
                    seguimientos =
                    seguimientoService.obtenerSeguimientos(
                            usuarioId,
                            obtenerSemestre(),
                            null
                    );

            actualizarIndicadores(seguimientos);

            String filtro = estadoCombo.getValue();

            var filtrados = seguimientos.stream()

                    .filter(r -> {

                        if (filtro == null
                                || filtro.equals(
                                "Todos los estados"
                        )) {

                            return true;
                        }

                        if (filtro.equals(
                                "Solo alertas activas"
                        )) {

                            return r.alerta().esAlerta();
                        }

                        return filtro.equals(
                                r.alerta().getEstado()
                        );
                    })

                    .sorted((a, b) ->
                            Integer.compare(
                                    prioridad(a.alerta().getEstado()),
                                    prioridad(b.alerta().getEstado())
                            )
                    )

                    .toList();

            if (filtrados.isEmpty()) {

                Label mensaje = new Label(
                        "No hay asignaturas que coincidan "
                                + "con los filtros seleccionados."
                );

                mensaje.setWrapText(true);

                resultados.getChildren().add(mensaje);

                return;
            }

            for (var resumen : filtrados) {

                resultados.getChildren().add(
                        crearTarjetaAlerta(resumen)
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            totalLabel.setText("—");
            precaucionLabel.setText("—");
            riesgoLabel.setText("—");
            aprobadasLabel.setText("—");

            resultados.getChildren().setAll(
                    new Label(
                            "No se pudieron cargar las alertas. "
                                    + "Revisa la terminal."
                    )
            );
        }
    }

    // Actualizar los indicadores

    private void actualizarIndicadores(
            List<SeguimientoService.ResumenAsignatura> lista) {

        long total = lista.stream()
                .filter(r -> r.alerta().esAlerta())
                .count();

        long precaucion = lista.stream()
                .filter(r ->
                        "Precaución".equals(
                                r.alerta().getEstado()
                        )
                )
                .count();

        long riesgo = lista.stream()
                .filter(r -> r.alerta().esRiesgoAlto())
                .count();

        long aprobadas = lista.stream()
                .filter(r -> r.alerta().metaAlcanzada())
                .count();

        totalLabel.setText(String.valueOf(total));

        precaucionLabel.setText(
                String.valueOf(precaucion)
        );

        riesgoLabel.setText(
                String.valueOf(riesgo)
        );

        aprobadasLabel.setText(
                String.valueOf(aprobadas)
        );
    }

    private VBox crearIndicador(
            String titulo,
            Label valor) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add(
                "indicator-title"
        );

        etiqueta.setWrapText(true);

        valor.getStyleClass().add(
                "indicator-value"
        );

        VBox tarjeta = new VBox(
                12,
                etiqueta,
                valor
        );

        tarjeta.getStyleClass().add("indicator-card");

        tarjeta.setMaxWidth(Double.MAX_VALUE);

        tarjeta.setMinWidth(0);

        HBox.setHgrow(
                tarjeta,
                Priority.ALWAYS
        );

        return tarjeta;
    }

    // Crear una tarjeta de alerta

    private VBox crearTarjetaAlerta(
            SeguimientoService.ResumenAsignatura resumen) {

        var alerta = resumen.alerta();

        Label nombre = new Label(
                resumen.nombre()
        );

        nombre.getStyleClass().add("panel-title");

        nombre.setWrapText(true);

        Label estado = new Label(
                alerta.getEstado()
        );

        estado.getStyleClass().addAll(
                "academic-status",
                claseEstado(alerta.getEstado())
        );

        Region espacio = new Region();

        HBox.setHgrow(
                espacio,
                Priority.ALWAYS
        );

        HBox encabezado = new HBox(
                15,
                nombre,
                espacio,
                estado
        );

        encabezado.setAlignment(Pos.CENTER_LEFT);

        HBox datos = new HBox(
                20,

                crearDato(
                        "Puntos acumulados",
                        formato(resumen.acumulado())
                                + " / 300"
                ),

                crearDato(
                        "Puntos necesarios",
                        formato(
                                alerta.getPuntosNecesarios()
                        )
                ),

                crearDato(
                        "Puntos disponibles",
                        formato(
                                alerta.getPuntosDisponibles()
                        )
                ),

                crearDato(
                        "Cortes con puntos disponibles",
                        String.valueOf(
                                alerta.getCortesPendientes()
                        )
                )
        );

        ProgressBar progreso = new ProgressBar(
                resumen.progreso() / 100.0
        );

        progreso.setMaxWidth(Double.MAX_VALUE);

        progreso.getStyleClass().add(
                "academic-progress"
        );

        Label porcentaje = new Label(
                formato(resumen.progreso())
                        + "% de la meta académica"
        );

        porcentaje.getStyleClass().add(
                "page-subtitle"
        );

        Label descripcion = new Label(
                alerta.getDescripcion()
        );

        descripcion.setWrapText(true);

        VBox tarjeta = new VBox(
                15,
                encabezado,
                new Separator(),
                datos,
                progreso,
                porcentaje,
                descripcion
        );

        tarjeta.getStyleClass().addAll(
                "dashboard-panel",
                "academic-alert-card"
        );

        tarjeta.setPadding(new Insets(20));

        return tarjeta;
    }

    private VBox crearDato(
            String titulo,
            String valor) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add(
                "page-subtitle"
        );

        etiqueta.setWrapText(true);

        Label numero = new Label(valor);

        numero.getStyleClass().add(
                "academic-value"
        );

        VBox dato = new VBox(
                8,
                etiqueta,
                numero
        );

        dato.setMaxWidth(Double.MAX_VALUE);

        dato.setMinWidth(0);

        HBox.setHgrow(
                dato,
                Priority.ALWAYS
        );

        return dato;
    }

    // Ordenar las alertas por gravedad

    private int prioridad(String estado) {

        return switch (estado) {

            case "Imposible aprobar" -> 0;

            case "Riesgo alto" -> 1;

            case "Precaución" -> 2;

            case "Situación favorable" -> 3;

            case "Meta alcanzada" -> 4;

            default -> 5;
        };
    }

    private String claseEstado(String estado) {

        return switch (estado) {

            case "Meta alcanzada",
                 "Situación favorable" ->
                    "academic-success";

            case "Precaución" ->
                    "academic-warning";

            default ->
                    "academic-danger";
        };
    }

    private String formato(double valor) {

        return String.format("%.2f", valor);
    }
}