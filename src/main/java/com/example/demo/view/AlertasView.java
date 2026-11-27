package com.example.demo.view;

import com.example.demo.service.SeguimientoService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Comparator;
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

    private final Label imposiblesLabel = new Label("0");

    private final Label aprobadasLabel = new Label("0");

    private final Label favorablesLabel = new Label("0");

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
                        + "mayor atención, los puntos que has perdido "
                        + "y las oportunidades para mejorar."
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
                crearIndicadores(),
                crearPanelFiltros(),
                resultados
        );

        cargarAlertas();
    }

    // Crear indicadores generales

    private GridPane crearIndicadores() {

        GridPane indicadores = crearCuadricula(3);

        indicadores.add(
                crearIndicador(
                        "Alertas activas",
                        totalLabel,
                        null
                ),
                0, 0
        );

        indicadores.add(
                crearIndicador(
                        "Precaución",
                        precaucionLabel,
                        "academic-warning"
                ),
                1, 0
        );

        indicadores.add(
                crearIndicador(
                        "Riesgo alto",
                        riesgoLabel,
                        "academic-danger"
                ),
                2, 0
        );

        indicadores.add(
                crearIndicador(
                        "Imposible aprobar",
                        imposiblesLabel,
                        "academic-danger"
                ),
                0, 1
        );

        indicadores.add(
                crearIndicador(
                        "Situación favorable",
                        favorablesLabel,
                        "academic-success"
                ),
                1, 1
        );

        indicadores.add(
                crearIndicador(
                        "Metas alcanzadas",
                        aprobadasLabel,
                        "academic-success"
                ),
                2, 1
        );

        return indicadores;
    }

    // Crear cuadrícula

    private GridPane crearCuadricula(int columnas) {

        GridPane grid = new GridPane();

        grid.setHgap(15);
        grid.setVgap(15);

        for (int i = 0; i < columnas; i++) {

            ColumnConstraints columna =
                    new ColumnConstraints();

            columna.setPercentWidth(
                    100.0 / columnas
            );

            columna.setHgrow(Priority.ALWAYS);

            columna.setMinWidth(0);

            grid.getColumnConstraints().add(columna);
        }

        return grid;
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
                "Imposible aprobar",
                "Con actividades no entregadas",
                "Con entregas tardías",
                "Con actividades vencidas"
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

    // Crear panel de filtros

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

        semestre.setMaxWidth(Double.MAX_VALUE);

        estado.setMaxWidth(Double.MAX_VALUE);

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

    // Obtener semestre seleccionado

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

                    .filter(r ->
                            coincideFiltro(r, filtro)
                    )

                    .sorted(
                            Comparator
                                    .comparingInt(
                                            (SeguimientoService.ResumenAsignatura r) ->
                                                    prioridad(
                                                            r.alerta().getEstado()
                                                    )
                                    )
                                    .thenComparing(
                                            Comparator.comparingDouble(
                                                    (SeguimientoService.ResumenAsignatura r) ->
                                                            porcentajeNecesario(r)
                                            ).reversed()
                                    )
                                    .thenComparing(
                                            SeguimientoService.ResumenAsignatura::nombre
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

            Label cantidad = new Label(
                    "Asignaturas encontradas: "
                            + filtrados.size()
            );

            cantidad.getStyleClass().add(
                    "page-subtitle"
            );

            resultados.getChildren().add(cantidad);

            for (var resumen : filtrados) {

                resultados.getChildren().add(
                        crearTarjetaAlerta(resumen)
                );
            }

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Verificar filtros seleccionados

    private boolean coincideFiltro(
            SeguimientoService.ResumenAsignatura resumen,
            String filtro) {

        if (filtro == null) {

            return true;
        }

        return switch (filtro) {

            case "Todos los estados" -> true;

            case "Solo alertas activas" ->
                    resumen.alerta().esAlerta();

            case "Con actividades no entregadas" ->
                    resumen.noEntregadas() > 0;

            case "Con entregas tardías" ->
                    resumen.entregasTardias() > 0;

            case "Con actividades vencidas" ->
                    resumen.vencidas() > 0;

            default ->
                    filtro.equals(
                            resumen.alerta().getEstado()
                    );
        };
    }

    // Actualizar los indicadores

    private void actualizarIndicadores(
            List<SeguimientoService.ResumenAsignatura> lista) {

        long total = lista.stream()

                .filter(r -> r.alerta().esAlerta())

                .count();

        long precaucion = contarEstado(
                lista,
                "Precaución"
        );

        long riesgo = contarEstado(
                lista,
                "Riesgo alto"
        );

        long imposibles = contarEstado(
                lista,
                "Imposible aprobar"
        );

        long favorables = contarEstado(
                lista,
                "Situación favorable"
        );

        long aprobadas = contarEstado(
                lista,
                "Meta alcanzada"
        );

        totalLabel.setText(
                String.valueOf(total)
        );

        precaucionLabel.setText(
                String.valueOf(precaucion)
        );

        riesgoLabel.setText(
                String.valueOf(riesgo)
        );

        imposiblesLabel.setText(
                String.valueOf(imposibles)
        );

        favorablesLabel.setText(
                String.valueOf(favorables)
        );

        aprobadasLabel.setText(
                String.valueOf(aprobadas)
        );
    }

    // Contar asignaturas por estado

    private long contarEstado(
            List<SeguimientoService.ResumenAsignatura> lista,
            String estado) {

        return lista.stream()

                .filter(r ->
                        estado.equals(
                                r.alerta().getEstado()
                        )
                )

                .count();
    }

    // Crear tarjetas de indicadores

    private VBox crearIndicador(
            String titulo,
            Label valor,
            String clase) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add(
                "indicator-title"
        );

        etiqueta.setWrapText(true);

        valor.getStyleClass().add(
                "indicator-value"
        );

        if (clase != null) {

            valor.getStyleClass().add(clase);
        }

        VBox tarjeta = new VBox(
                12,
                etiqueta,
                valor
        );

        tarjeta.getStyleClass().add("indicator-card");

        tarjeta.setMaxWidth(Double.MAX_VALUE);

        tarjeta.setMinWidth(0);

        tarjeta.setPadding(new Insets(15));

        GridPane.setHgrow(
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

        estado.setWrapText(true);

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

        GridPane datos = crearCuadricula(3);

        datos.add(
                crearDato(
                        "Puntos acumulados",
                        formato(resumen.acumulado())
                                + " / 300"
                ),
                0, 0
        );

        datos.add(
                crearDato(
                        "Puntos necesarios",
                        formato(resumen.faltantes())
                ),
                1, 0
        );

        datos.add(
                crearDato(
                        "Puntos disponibles",
                        formato(resumen.disponibles())
                ),
                2, 0
        );

        datos.add(
                crearDato(
                        "Puntos perdidos",
                        formato(resumen.perdidos()),
                        resumen.perdidos() > 0
                                ? "academic-danger"
                                : null
                ),
                0, 1
        );

        datos.add(
                crearDato(
                        "Máximo alcanzable",
                        formato(resumen.maximoAlcanzable())
                                + " / 300"
                ),
                1, 1
        );

        datos.add(
                crearDato(
                        "Cortes con puntos disponibles",
                        String.valueOf(
                                alerta.getCortesPendientes()
                        )
                ),
                2, 1
        );

        ProgressBar progreso = new ProgressBar(
                resumen.progreso() / 100.0
        );

        progreso.setMaxWidth(Double.MAX_VALUE);

        progreso.setPrefHeight(14);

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
                crearPanelExigencia(resumen),
                new Separator(),
                crearPanelFactores(resumen),
                new Separator(),
                descripcion,
                crearRecomendaciones(resumen)
        );

        tarjeta.getStyleClass().addAll(
                "dashboard-panel",
                "academic-alert-card"
        );

        tarjeta.setPadding(new Insets(20));

        return tarjeta;
    }

    // Mostrar porcentaje necesario para aprobar

    private VBox crearPanelExigencia(
            SeguimientoService.ResumenAsignatura resumen) {

        Label titulo = new Label(
                "Exigencia académica"
        );

        titulo.getStyleClass().add(
                "panel-title"
        );

        Label detalle = new Label();

        detalle.setWrapText(true);

        double porcentaje =
                porcentajeNecesario(resumen);

        if (resumen.metaAlcanzada()) {

            detalle.setText(
                    "No necesitas puntos adicionales "
                            + "para alcanzar la meta."
            );

            detalle.getStyleClass().add(
                    "academic-success"
            );

        } else if (
                Double.isInfinite(porcentaje)) {

            detalle.setText(
                    "No quedan puntos disponibles "
                            + "para alcanzar la meta."
            );

            detalle.getStyleClass().add(
                    "academic-danger"
            );

        } else if (porcentaje > 100.000001) {

            detalle.setText(
                    "Necesitarías obtener el "
                            + formato(porcentaje)
                            + "% de los puntos disponibles. "
                            + "La meta no es alcanzable "
                            + "en las condiciones actuales."
            );

            detalle.getStyleClass().add(
                    "academic-danger"
            );

        } else {

            detalle.setText(
                    "Debes obtener el "
                            + formato(porcentaje)
                            + "% de los puntos disponibles "
                            + "para aprobar."
            );

            detalle.getStyleClass().add(
                    claseEstado(
                            resumen.alerta().getEstado()
                    )
            );
        }

        ProgressBar barra = new ProgressBar(
                Math.min(
                        1,
                        Math.max(0, porcentaje / 100.0)
                )
        );

        barra.setMaxWidth(Double.MAX_VALUE);

        barra.setPrefHeight(12);

        barra.getStyleClass().add(
                "academic-progress"
        );

        String color;

        if (porcentaje >= 80) {

            color = "#dc2626";

        } else if (porcentaje >= 60) {

            color = "#d97706";

        } else {

            color = "#16a34a";
        }

        barra.setStyle(
                "-fx-accent: " + color + ";"
        );

        return new VBox(
                10,
                titulo,
                barra,
                detalle
        );
    }

    // Mostrar factores que afectan el rendimiento

    private VBox crearPanelFactores(
            SeguimientoService.ResumenAsignatura resumen) {

        Label titulo = new Label(
                "Factores académicos"
        );

        titulo.getStyleClass().add(
                "panel-title"
        );

        GridPane datos = crearCuadricula(3);

        datos.add(
                crearDato(
                        "No entregadas",
                        String.valueOf(
                                resumen.noEntregadas()
                        ),
                        resumen.noEntregadas() > 0
                                ? "academic-danger"
                                : null
                ),
                0, 0
        );

        datos.add(
                crearDato(
                        "Entregas tardías",
                        String.valueOf(
                                resumen.entregasTardias()
                        ),
                        resumen.entregasTardias() > 0
                                ? "academic-warning"
                                : null
                ),
                1, 0
        );

        datos.add(
                crearDato(
                        "Actividades vencidas",
                        String.valueOf(
                                resumen.vencidas()
                        ),
                        resumen.vencidas() > 0
                                ? "academic-warning"
                                : null
                ),
                2, 0
        );

        datos.add(
                crearDato(
                        "Puntualidad",
                        formatoPorcentaje(
                                resumen.puntualidad()
                        )
                ),
                0, 1
        );

        datos.add(
                crearDato(
                        "Cumplimiento",
                        formatoPorcentaje(
                                resumen.cumplimiento()
                        )
                ),
                1, 1
        );

        datos.add(
                crearDato(
                        "Rendimiento",
                        formatoPorcentaje(
                                resumen.rendimiento()
                        )
                ),
                2, 1
        );

        Label puntosNoEntregados = new Label(
                "Puntos perdidos por actividades no entregadas: "
                        + formato(
                        resumen.puntosNoEntregados()
                )
        );

        puntosNoEntregados.setWrapText(true);

        if (resumen.puntosNoEntregados() > 0) {

            puntosNoEntregados.getStyleClass().add(
                    "academic-danger"
            );
        }

        return new VBox(
                12,
                titulo,
                datos,
                puntosNoEntregados
        );
    }

    // Generar recomendaciones básicas

    private VBox crearRecomendaciones(
            SeguimientoService.ResumenAsignatura resumen) {

        Label titulo = new Label(
                "Recomendaciones"
        );

        titulo.getStyleClass().add(
                "panel-title"
        );

        VBox recomendaciones = new VBox(8);

        recomendaciones.getChildren().add(titulo);

        if (resumen.noEntregadas() > 0) {

            recomendaciones.getChildren().add(
                    crearRecomendacion(
                            "Evita dejar actividades sin entregar. "
                                    + "Prioriza las evaluaciones "
                                    + "de mayor valor.",
                            "academic-danger"
                    )
            );
        }

        if (resumen.entregasTardias() > 0) {

            recomendaciones.getChildren().add(
                    crearRecomendacion(
                            "Organiza tus horarios y procura "
                                    + "entregar tus actividades "
                                    + "antes de la fecha límite.",
                            "academic-warning"
                    )
            );
        }

        if (resumen.vencidas() > 0) {

            recomendaciones.getChildren().add(
                    crearRecomendacion(
                            "Revisa tus actividades vencidas "
                                    + "y consulta si todavía "
                                    + "puedes entregarlas.",
                            "academic-warning"
                    )
            );
        }

        if (resumen.rendimiento() != null
                && resumen.rendimiento() < 70) {

            recomendaciones.getChildren().add(
                    crearRecomendacion(
                            "Tu rendimiento está por debajo "
                                    + "del 70%. Refuerza los temas "
                                    + "en los que tienes dificultades.",
                            "academic-warning"
                    )
            );
        }

        String estado =
                resumen.alerta().getEstado();

        switch (estado) {

            case "Imposible aprobar" ->

                    recomendaciones.getChildren().add(
                            crearRecomendacion(
                                    "Consulta con tu docente "
                                            + "si existen oportunidades "
                                            + "de recuperación.",
                                    "academic-danger"
                            )
                    );

            case "Riesgo alto" ->

                    recomendaciones.getChildren().add(
                            crearRecomendacion(
                                    "Prioriza esta asignatura "
                                            + "y evita perder más puntos "
                                            + "en las próximas evaluaciones.",
                                    "academic-danger"
                            )
                    );

            case "Precaución" ->

                    recomendaciones.getChildren().add(
                            crearRecomendacion(
                                    "Mantén un buen rendimiento "
                                            + "y prepara con anticipación "
                                            + "las próximas evaluaciones.",
                                    "academic-warning"
                            )
                    );

            case "Situación favorable" ->

                    recomendaciones.getChildren().add(
                            crearRecomendacion(
                                    "Continúa trabajando "
                                            + "para alcanzar la meta "
                                            + "de aprobación.",
                                    "academic-success"
                            )
                    );

            case "Meta alcanzada" ->

                    recomendaciones.getChildren().add(
                            crearRecomendacion(
                                    "Ya alcanzaste los puntos necesarios. "
                                            + "Completa las actividades restantes "
                                            + "para mejorar tu nota final.",
                                    "academic-success"
                            )
                    );
        }

        if (recomendaciones.getChildren().size() == 1) {

            recomendaciones.getChildren().add(
                    crearRecomendacion(
                            "Continúa registrando tus actividades "
                                    + "para obtener un análisis "
                                    + "más completo.",
                            "page-subtitle"
                    )
            );
        }

        return recomendaciones;
    }

    // Crear etiqueta de recomendación

    private Label crearRecomendacion(
            String texto,
            String clase) {

        Label recomendacion = new Label(
                "• " + texto
        );

        recomendacion.setWrapText(true);

        recomendacion.getStyleClass().add(clase);

        return recomendacion;
    }

    // Crear datos de las tarjetas

    private VBox crearDato(
            String titulo,
            String valor) {

        return crearDato(
                titulo,
                valor,
                null
        );
    }

    private VBox crearDato(
            String titulo,
            String valor,
            String clase) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add(
                "page-subtitle"
        );

        etiqueta.setWrapText(true);

        Label numero = new Label(valor);

        numero.getStyleClass().add(
                "academic-value"
        );

        numero.setWrapText(true);

        if (clase != null) {

            numero.getStyleClass().add(clase);
        }

        VBox dato = new VBox(
                8,
                etiqueta,
                numero
        );

        dato.setMaxWidth(Double.MAX_VALUE);

        dato.setMinWidth(0);

        GridPane.setHgrow(
                dato,
                Priority.ALWAYS
        );

        return dato;
    }

    // Calcular porcentaje necesario

    private double porcentajeNecesario(
            SeguimientoService.ResumenAsignatura resumen) {

        if (resumen.metaAlcanzada()) {

            return 0;
        }

        if (resumen.disponibles() <= 0) {

            return Double.POSITIVE_INFINITY;
        }

        return resumen.faltantes()
                / resumen.disponibles()
                * 100;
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

    // Obtener estilo del estado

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

    // Formatear porcentajes

    private String formatoPorcentaje(Double valor) {

        if (valor == null) {

            return "Sin datos";
        }

        return formato(valor) + "%";
    }

    // Formatear números

    private String formato(double valor) {

        return String.format("%.2f", valor);
    }

    // Mostrar errores

    private void mostrarError(Exception e) {

        e.printStackTrace();

        totalLabel.setText("—");

        precaucionLabel.setText("—");

        riesgoLabel.setText("—");

        imposiblesLabel.setText("—");

        favorablesLabel.setText("—");

        aprobadasLabel.setText("—");

        Label mensaje = new Label(
                "No se pudieron cargar las alertas. "
                        + "Revisa la terminal."
        );

        mensaje.setWrapText(true);

        resultados.getChildren().setAll(mensaje);
    }
}