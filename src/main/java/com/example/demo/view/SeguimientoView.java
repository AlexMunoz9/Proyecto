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
                "Consulta tus calificaciones, rendimiento, "
                        + "hábitos de entrega y progreso académico."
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

    // Crear panel de filtros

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

        campoSemestre.setMaxWidth(Double.MAX_VALUE);
        campoAsignatura.setMaxWidth(Double.MAX_VALUE);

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

            Label mensaje = new Label(
                    "No hay asignaturas disponibles "
                            + "para el semestre seleccionado."
            );

            mensaje.setWrapText(true);

            resultados.getChildren().add(mensaje);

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

            resultados.getChildren().addAll(
                    nombre,
                    crearIndicadoresAcademicos(resumen),
                    crearPanelProgreso(resumen),
                    crearPanelCortes(resumen),
                    crearPanelHabitos(resumen),
                    crearPanelEstado(resumen)
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Indicadores académicos

    private GridPane crearIndicadoresAcademicos(
            SeguimientoService.ResumenAsignatura resumen) {

        GridPane indicadores = crearCuadricula(3);

        indicadores.add(
                crearIndicador(
                        "Puntos acumulados",
                        formato(resumen.acumulado()) + " / 300"
                ),
                0, 0
        );

        indicadores.add(
                crearIndicador(
                        "Rendimiento",
                        formatoPorcentaje(resumen.rendimiento())
                ),
                1, 0
        );

        indicadores.add(
                crearIndicador(
                        "Puntos para aprobar",
                        formato(resumen.faltantes())
                ),
                2, 0
        );

        indicadores.add(
                crearIndicador(
                        "Puntos disponibles",
                        formato(resumen.disponibles())
                ),
                0, 1
        );

        indicadores.add(
                crearIndicador(
                        "Puntos perdidos",
                        formato(resumen.perdidos()),
                        resumen.perdidos() > 0
                                ? "academic-danger"
                                : null
                ),
                1, 1
        );

        indicadores.add(
                crearIndicador(
                        "Máximo alcanzable",
                        formato(resumen.maximoAlcanzable())
                                + " / 300"
                ),
                2, 1
        );

        return indicadores;
    }

    // Crear cuadrícula de indicadores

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

    // Crear tarjetas de indicadores

    private VBox crearIndicador(
            String titulo,
            String valor) {

        return crearIndicador(
                titulo,
                valor,
                null
        );
    }

    private VBox crearIndicador(
            String titulo,
            String valor,
            String clase) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add("indicator-title");

        etiqueta.setWrapText(true);

        Label numero = new Label(valor);

        numero.getStyleClass().add("indicator-value");

        numero.setWrapText(true);

        if (clase != null) {

            numero.getStyleClass().add(clase);
        }

        VBox tarjeta = new VBox(
                12,
                etiqueta,
                numero
        );

        tarjeta.getStyleClass().add("indicator-card");

        tarjeta.setMaxWidth(Double.MAX_VALUE);

        tarjeta.setMinWidth(0);

        tarjeta.setPadding(new Insets(15));

        HBox.setHgrow(
                tarjeta,
                Priority.ALWAYS
        );

        GridPane.setHgrow(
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

        detalle.setWrapText(true);

        Label informacion = new Label();

        informacion.setWrapText(true);

        if (resumen.metaAlcanzada()) {

            informacion.setText(
                    "Ya alcanzaste la meta de aprobación. "
                            + "Puedes continuar mejorando tu nota final."
            );

            informacion.getStyleClass().add(
                    "academic-success"
            );

        } else if (
                resumen.faltantes()
                        > resumen.disponibles() + 0.000001) {

            informacion.setText(
                    "Los puntos disponibles no son suficientes "
                            + "para alcanzar la meta de aprobación "
                            + "en las condiciones actuales."
            );

            informacion.getStyleClass().add(
                    "academic-danger"
            );

        } else {

            informacion.setText(
                    "Todavía necesitas "
                            + formato(resumen.faltantes())
                            + " puntos de los "
                            + formato(resumen.disponibles())
                            + " disponibles."
            );

            informacion.getStyleClass().add(
                    "page-subtitle"
            );
        }

        VBox panel = new VBox(
                15,
                titulo,
                progreso,
                porcentaje,
                detalle,
                new Separator(),
                crearDistribucionPuntos(
                        resumen.acumulado(),
                        resumen.perdidos(),
                        resumen.disponibles(),
                        300
                ),
                informacion
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
    }

    // Distribución visual de puntos

    private VBox crearDistribucionPuntos(
            double acumulados,
            double perdidos,
            double disponibles,
            double maximo) {

        Label titulo = new Label(
                "Distribución de puntos"
        );

        titulo.getStyleClass().add("panel-title");

        HBox barra = new HBox();

        barra.setMinHeight(18);
        barra.setPrefHeight(18);
        barra.setMaxHeight(18);

        barra.getStyleClass().add("progress-track");

        Region obtenidosRegion = new Region();
        Region perdidosRegion = new Region();
        Region disponiblesRegion = new Region();

        obtenidosRegion.setMinWidth(0);
        perdidosRegion.setMinWidth(0);
        disponiblesRegion.setMinWidth(0);

        obtenidosRegion.setMaxWidth(Double.MAX_VALUE);
        perdidosRegion.setMaxWidth(Double.MAX_VALUE);
        disponiblesRegion.setMaxWidth(Double.MAX_VALUE);

        obtenidosRegion.getStyleClass().add(
                "academic-points-earned"
        );

        perdidosRegion.getStyleClass().add(
                "academic-points-lost"
        );

        disponiblesRegion.getStyleClass().add(
                "academic-points-available"
        );

        obtenidosRegion.setStyle(
                "-fx-background-color: #16a34a;"
        );

        perdidosRegion.setStyle(
                "-fx-background-color: #dc2626;"
        );

        disponiblesRegion.setStyle(
                "-fx-background-color: #3b82f6;"
        );

        double proporcionObtenidos =
                Math.max(
                        0,
                        Math.min(1, acumulados / maximo)
                );

        double proporcionPerdidos =
                Math.max(
                        0,
                        Math.min(1, perdidos / maximo)
                );

        double proporcionDisponibles =
                Math.max(
                        0,
                        Math.min(1, disponibles / maximo)
                );

        obtenidosRegion.prefWidthProperty().bind(
                barra.widthProperty()
                        .multiply(proporcionObtenidos)
        );

        perdidosRegion.prefWidthProperty().bind(
                barra.widthProperty()
                        .multiply(proporcionPerdidos)
        );

        disponiblesRegion.prefWidthProperty().bind(
                barra.widthProperty()
                        .multiply(proporcionDisponibles)
        );

        barra.getChildren().addAll(
                obtenidosRegion,
                perdidosRegion,
                disponiblesRegion
        );

        FlowPane leyenda = new FlowPane(
                20,
                10,
                crearLeyenda(
                        "#16a34a",
                        "Acumulados: " + formato(acumulados)
                ),
                crearLeyenda(
                        "#dc2626",
                        "Perdidos: " + formato(perdidos)
                ),
                crearLeyenda(
                        "#3b82f6",
                        "Disponibles: " + formato(disponibles)
                )
        );

        return new VBox(
                12,
                titulo,
                barra,
                leyenda
        );
    }

    // Crear leyenda de colores

    private HBox crearLeyenda(
            String color,
            String texto) {

        Region cuadro = new Region();

        cuadro.setMinSize(10, 10);
        cuadro.setPrefSize(10, 10);
        cuadro.setMaxSize(10, 10);

        cuadro.setStyle(
                "-fx-background-color: " + color + ";"
                        + "-fx-background-radius: 3;"
        );

        Label etiqueta = new Label(texto);

        etiqueta.setWrapText(true);

        HBox leyenda = new HBox(
                7,
                cuadro,
                etiqueta
        );

        leyenda.setAlignment(Pos.CENTER_LEFT);

        return leyenda;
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

    // Crear tarjeta de cada corte

    private VBox crearTarjetaCorte(
            SeguimientoService.ResumenCorte corte) {

        Label titulo = new Label(
                "Corte " + corte.numero()
        );

        titulo.getStyleClass().add("panel-title");

        boolean sinEvaluaciones =
                corte.calificadas() == 0
                        && corte.noEntregadas() == 0
                        && !corte.cerrado();

        Label puntos = new Label(

                sinEvaluaciones

                        ? "Sin evaluar"

                        : formato(corte.obtenidos()) + " / 100"
        );

        puntos.getStyleClass().add("indicator-value");

        puntos.setWrapText(true);

        ProgressBar barra = new ProgressBar(
                Math.min(
                        1,
                        corte.obtenidos() / 100.0
                )
        );

        barra.setMaxWidth(Double.MAX_VALUE);

        barra.getStyleClass().add(
                "academic-progress"
        );

        Label rendimiento = crearDetalle(
                "Rendimiento: "
                        + formatoPorcentaje(corte.rendimiento())
        );

        Label registrados = crearDetalle(
                "Puntos registrados: "
                        + formato(corte.registrados())
        );

        Label evaluados = crearDetalle(
                "Puntos evaluados: "
                        + formato(corte.evaluados())
        );

        Label disponibles = crearDetalle(
                "Disponibles: "
                        + formato(corte.disponibles())
        );

        Label perdidos = crearDetalle(
                "Perdidos: "
                        + formato(corte.perdidos())
        );

        if (corte.perdidos() > 0) {

            perdidos.getStyleClass().add(
                    "academic-danger"
            );
        }

        Label sinRegistrar = crearDetalle(
                "Puntos sin registrar: "
                        + formato(corte.sinRegistrar())
        );

        Label maximo = crearDetalle(
                "Máximo alcanzable: "
                        + formato(corte.maximoAlcanzable())
        );

        Label actividades = crearDetalle(
                "Actividades registradas: "
                        + corte.actividades()
        );

        Label calificadas = crearDetalle(
                "Calificadas: "
                        + corte.calificadas()
        );

        Label pendientes = crearDetalle(
                "Pendientes: "
                        + corte.pendientes()
        );

        Label entregadas = crearDetalle(
                "Entregadas sin calificar: "
                        + corte.entregadas()
        );

        Label noEntregadas = crearDetalle(
                "No entregadas: "
                        + corte.noEntregadas()
        );

        if (corte.noEntregadas() > 0) {

            noEntregadas.getStyleClass().add(
                    "academic-danger"
            );
        }

        Label tardias = crearDetalle(
                "Entregas tardías: "
                        + corte.entregasTardias()
        );

        if (corte.entregasTardias() > 0) {

            tardias.getStyleClass().add(
                    "academic-warning"
            );
        }

        Label vencidas = crearDetalle(
                "Pendientes vencidas: "
                        + corte.vencidas()
        );

        if (corte.vencidas() > 0) {

            vencidas.getStyleClass().add(
                    "academic-warning"
            );
        }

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
                10,
                titulo,
                puntos,
                barra,
                rendimiento,
                new Separator(),
                registrados,
                evaluados,
                disponibles,
                perdidos,
                sinRegistrar,
                maximo,
                new Separator(),
                actividades,
                calificadas,
                pendientes,
                entregadas,
                noEntregadas,
                tardias,
                vencidas,
                new Separator(),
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

    // Crear etiquetas de detalle

    private Label crearDetalle(String texto) {

        Label etiqueta = new Label(texto);

        etiqueta.setWrapText(true);

        return etiqueta;
    }

    // Mostrar hábitos académicos

    private VBox crearPanelHabitos(
            SeguimientoService.ResumenAsignatura resumen) {

        Label titulo = new Label(
                "Hábitos y cumplimiento académico"
        );

        titulo.getStyleClass().add("panel-title");

        Label subtitulo = new Label(
                "Consulta cómo tus hábitos de entrega "
                        + "afectan tu desempeño académico."
        );

        subtitulo.getStyleClass().add("page-subtitle");

        subtitulo.setWrapText(true);

        GridPane indicadores = crearCuadricula(3);

        indicadores.add(
                crearIndicador(
                        "Puntualidad",
                        formatoPorcentaje(resumen.puntualidad())
                ),
                0, 0
        );

        indicadores.add(
                crearIndicador(
                        "Cumplimiento",
                        formatoPorcentaje(resumen.cumplimiento())
                ),
                1, 0
        );

        indicadores.add(
                crearIndicador(
                        "Actividades registradas",
                        String.valueOf(resumen.actividades())
                ),
                2, 0
        );

        indicadores.add(
                crearIndicador(
                        "No entregadas",
                        String.valueOf(resumen.noEntregadas()),
                        resumen.noEntregadas() > 0
                                ? "academic-danger"
                                : null
                ),
                0, 1
        );

        indicadores.add(
                crearIndicador(
                        "Entregas tardías",
                        String.valueOf(resumen.entregasTardias()),
                        resumen.entregasTardias() > 0
                                ? "academic-warning"
                                : null
                ),
                1, 1
        );

        indicadores.add(
                crearIndicador(
                        "Actividades vencidas",
                        String.valueOf(resumen.vencidas()),
                        resumen.vencidas() > 0
                                ? "academic-warning"
                                : null
                ),
                2, 1
        );

        Label puntosNoEntregados = new Label(
                "Puntos perdidos por actividades no entregadas: "
                        + formato(resumen.puntosNoEntregados())
        );

        puntosNoEntregados.setWrapText(true);

        if (resumen.puntosNoEntregados() > 0) {

            puntosNoEntregados.getStyleClass().add(
                    "academic-danger"
            );
        }

        Label aclaracion = new Label(
                "La puntualidad se calcula sobre las actividades "
                        + "entregadas. El cumplimiento considera "
                        + "las actividades entregadas y no entregadas. "
                        + "Las entregas tardías no reciben "
                        + "una penalización automática."
        );

        aclaracion.getStyleClass().add("page-subtitle");

        aclaracion.setWrapText(true);

        VBox panel = new VBox(
                15,
                titulo,
                subtitulo,
                indicadores,
                puntosNoEntregados,
                aclaracion
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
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

        estado.setWrapText(true);

        Label descripcion = new Label(
                alerta.getDescripcion()
        );

        descripcion.setWrapText(true);

        Label porcentajeNecesario = new Label();

        porcentajeNecesario.setWrapText(true);

        if (resumen.metaAlcanzada()) {

            porcentajeNecesario.setText(
                    "Puntos adicionales necesarios: 0"
            );

        } else if (resumen.disponibles() <= 0) {

            porcentajeNecesario.setText(
                    "No quedan puntos disponibles."
            );

        } else {

            double porcentaje =
                    resumen.faltantes()
                            / resumen.disponibles()
                            * 100;

            porcentajeNecesario.setText(
                    "Porcentaje necesario de los puntos disponibles: "
                            + formato(porcentaje)
                            + "%"
            );
        }

        VBox panel = new VBox(
                12,
                titulo,
                estado,
                descripcion,
                porcentajeNecesario
        );

        panel.getStyleClass().add("dashboard-panel");

        panel.setPadding(new Insets(20));

        return panel;
    }

    // Obtener estilo del estado académico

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

        Label mensaje = new Label(
                "No se pudo cargar el seguimiento. "
                        + "Revisa la terminal."
        );

        mensaje.setWrapText(true);

        resultados.getChildren().setAll(mensaje);
    }
}