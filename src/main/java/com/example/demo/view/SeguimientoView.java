package com.example.demo.view;

import com.example.demo.dao.DashboardDao;
import com.example.demo.service.SeguimientoService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SeguimientoView {

    private final Long usuarioId;

    private final SeguimientoService seguimientoService =
            new SeguimientoService();

    private final VBox root = new VBox(20);

    private final VBox resultados = new VBox(20);

    private final ComboBox<String> semestreCombo =
            new ComboBox<>();

    private final ComboBox<DashboardDao.OpcionAsignatura>
            asignaturaCombo = new ComboBox<>();

    private boolean cargando = false;

    public SeguimientoView() {
        this(null);
    }

    public SeguimientoView(Long usuarioId) {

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
                "Seguimiento académico"
        );

        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label(
                "Consulta tus calificaciones, "
                        + "rendimiento y progreso académico."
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

        root.getChildren().addAll(
                crearPanelFiltros(),
                resultados
        );

        cargarAsignaturas();
    }

    // Configurar los filtros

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

        semestreCombo.setMaxWidth(Double.MAX_VALUE);

        asignaturaCombo.setMaxWidth(Double.MAX_VALUE);

        asignaturaCombo.setPromptText(
                "Seleccionar asignatura"
        );

        semestreCombo.setOnAction(e -> {

            if (!cargando) {
                cargarAsignaturas();
            }
        });

        asignaturaCombo.setOnAction(e -> {

            if (!cargando) {
                cargarSeguimiento();
            }
        });
    }

    private VBox crearPanelFiltros() {

        Label titulo = new Label("Filtros académicos");

        titulo.getStyleClass().add("panel-title");

        VBox campoSemestre = new VBox(
                8,
                new Label("Semestre"),
                semestreCombo
        );

        VBox campoAsignatura = new VBox(
                8,
                new Label("Asignatura"),
                asignaturaCombo
        );

        HBox.setHgrow(
                campoSemestre,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                campoAsignatura,
                Priority.ALWAYS
        );

        Button actualizar = new Button("Actualizar");

        actualizar.getStyleClass().add("primary-button");

        actualizar.setOnAction(
                e -> cargarAsignaturas()
        );

        HBox filtros = new HBox(
                15,
                campoSemestre,
                campoAsignatura,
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

    // Cargar las asignaturas reales

    private void cargarAsignaturas() {

        cargando = true;

        try {

            Long anterior =
                    asignaturaCombo.getValue() == null
                            ? null
                            : asignaturaCombo.getValue().id();

            var asignaturas =
                    seguimientoService.listarAsignaturas(
                            usuarioId,
                            obtenerSemestre()
                    );

            asignaturaCombo.getItems().setAll(
                    asignaturas
            );

            var seleccion = asignaturas.stream()
                    .filter(a -> a.id().equals(anterior))
                    .findFirst()
                    .orElse(
                            asignaturas.isEmpty()
                                    ? null
                                    : asignaturas.getFirst()
                    );

            asignaturaCombo.setValue(seleccion);

        } catch (Exception e) {

            mostrarError(e);

            return;

        } finally {

            cargando = false;
        }

        cargarSeguimiento();
    }

    // Consultar el seguimiento académico

    private void cargarSeguimiento() {

        resultados.getChildren().clear();

        var asignatura = asignaturaCombo.getValue();

        if (asignatura == null) {

            resultados.getChildren().add(
                    new Label(
                            "No hay asignaturas disponibles "
                                    + "para el semestre seleccionado."
                    )
            );

            return;
        }

        try {

            var resumen =
                    seguimientoService.obtenerSeguimiento(
                            usuarioId,
                            asignatura.id()
                    );

            Label nombre = new Label(
                    resumen.nombre()
            );

            nombre.getStyleClass().add("panel-title");

            nombre.setWrapText(true);

            HBox indicadores = new HBox(
                    15,

                    crearIndicador(
                            "Puntos acumulados",
                            formato(resumen.acumulado())
                                    + " / 300"
                    ),

                    crearIndicador(
                            "Rendimiento",
                            resumen.rendimiento() == null
                                    ? "Sin evaluar"
                                    : formato(
                                    resumen.rendimiento()
                            ) + "%"
                    ),

                    crearIndicador(
                            "Puntos para aprobar",
                            formato(
                                    resumen.alerta()
                                            .getPuntosNecesarios()
                            )
                    ),

                    crearIndicador(
                            "Puntos disponibles",
                            formato(resumen.disponibles())
                    )
            );

            resultados.getChildren().addAll(
                    nombre,
                    indicadores,
                    crearPanelProgreso(resumen),
                    crearPanelCortes(resumen),
                    crearPanelEstado(resumen)
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Crear tarjetas de indicadores

    private VBox crearIndicador(
            String titulo,
            String valor) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add("indicator-title");

        etiqueta.setWrapText(true);

        Label numero = new Label(valor);

        numero.getStyleClass().add("indicator-value");

        numero.setWrapText(true);

        VBox tarjeta = new VBox(
                12,
                etiqueta,
                numero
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

    // Mostrar el progreso hacia los 210 puntos

    private VBox crearPanelProgreso(
            SeguimientoService.ResumenAsignatura resumen) {

        Label titulo = new Label(
                "Progreso hacia la aprobación"
        );

        titulo.getStyleClass().add("panel-title");

        ProgressBar progreso = new ProgressBar(
                resumen.progreso() / 100.0
        );

        progreso.setMaxWidth(Double.MAX_VALUE);

        progreso.setPrefHeight(18);

        progreso.getStyleClass().add(
                "academic-progress"
        );

        Label porcentaje = new Label(
                formato(resumen.progreso())
                        + "% de la meta alcanzada"
        );

        porcentaje.getStyleClass().add("page-subtitle");

        Label detalle = new Label(
                formato(resumen.acumulado())
                        + " de 210 puntos necesarios."
        );

        VBox panel = new VBox(
                15,
                titulo,
                progreso,
                porcentaje,
                detalle
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
    }

    // Mostrar las calificaciones por corte

    private VBox crearPanelCortes(
            SeguimientoService.ResumenAsignatura resumen) {

        Label titulo = new Label(
                "Calificaciones por corte"
        );

        titulo.getStyleClass().add("panel-title");

        HBox tarjetas = new HBox(15);

        for (var corte : resumen.cortes()) {

            tarjetas.getChildren().add(
                    crearTarjetaCorte(corte)
            );
        }

        VBox panel = new VBox(
                15,
                titulo,
                tarjetas
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
    }

    private VBox crearTarjetaCorte(
            SeguimientoService.ResumenCorte corte) {

        Label titulo = new Label(
                "Corte " + corte.numero()
        );

        titulo.getStyleClass().add("panel-title");

        Label puntos = new Label(
                corte.calificadas() == 0 && !corte.cerrado()
                        ? "Sin calificar"
                        : formato(corte.obtenidos())
                        + " / 100"
        );

        puntos.getStyleClass().add("indicator-value");

        ProgressBar barra = new ProgressBar(
                Math.min(1, corte.obtenidos() / 100.0)
        );

        barra.setMaxWidth(Double.MAX_VALUE);

        barra.getStyleClass().add(
                "academic-progress"
        );

        Label evaluados = new Label(
                "Puntos evaluados: "
                        + formato(corte.evaluados())
        );

        Label disponibles = new Label(
                "Disponibles: "
                        + formato(corte.disponibles())
        );

        Label actividades = new Label(
                "Actividades calificadas: "
                        + corte.calificadas()
                        + " / "
                        + corte.actividades()
        );

        actividades.setWrapText(true);

        Label estado = new Label(
                corte.cerrado()
                        ? "Corte cerrado"
                        : "Corte abierto"
        );

        estado.getStyleClass().add(
                corte.cerrado()
                        ? "academic-closed"
                        : "academic-open"
        );

        VBox tarjeta = new VBox(
                12,
                titulo,
                puntos,
                barra,
                evaluados,
                disponibles,
                actividades,
                estado
        );

        tarjeta.getStyleClass().add("progress-card");

        tarjeta.setPadding(new Insets(15));

        tarjeta.setMinWidth(0);

        tarjeta.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
                tarjeta,
                Priority.ALWAYS
        );

        return tarjeta;
    }

    // Mostrar el estado académico

    private VBox crearPanelEstado(
            SeguimientoService.ResumenAsignatura resumen) {

        var alerta = resumen.alerta();

        Label titulo = new Label("Estado académico");

        titulo.getStyleClass().add("panel-title");

        Label estado = new Label(alerta.getEstado());

        estado.getStyleClass().addAll(
                "academic-status",
                claseEstado(alerta.getEstado())
        );

        Label descripcion = new Label(
                alerta.getDescripcion()
        );

        descripcion.setWrapText(true);

        VBox panel = new VBox(
                12,
                titulo,
                estado,
                descripcion
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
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

    private void mostrarError(Exception e) {

        e.printStackTrace();

        resultados.getChildren().setAll(
                new Label(
                        "No se pudo cargar el seguimiento. "
                                + "Revisa la terminal."
                )
        );
    }
}