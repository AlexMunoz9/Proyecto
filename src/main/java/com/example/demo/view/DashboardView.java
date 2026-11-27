package com.example.demo.view;

import com.example.demo.dao.DashboardDao;
import com.example.demo.model.Usuario;
import com.example.demo.service.SeguimientoService;
import com.example.demo.util.TemaUtil;

import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class DashboardView {

    private final BorderPane root = new BorderPane();
    private final VBox contenido = new VBox(20);
    private final VBox datosDashboard = new VBox(25);

    private final Usuario usuario;
    private final Label nombreUsuario = new Label();

    private final DashboardDao dashboardDao = new DashboardDao();
    private final SeguimientoService seguimientoService = new SeguimientoService();

    private final Map<String, Function<Long, Node>> modulos = new HashMap<>();
    private final Map<String, Label> indicadores = new HashMap<>();

    private final ComboBox<String> filtroSemestre = new ComboBox<>();

    private final ComboBox<DashboardDao.OpcionAsignatura>
            filtroAsignatura = new ComboBox<>();

    private final DashboardDao.OpcionAsignatura todas =
            new DashboardDao.OpcionAsignatura(
                    null, "Todas las asignaturas", null, null
            );

    private boolean cargandoFiltros = false;

    private static final String AZUL = "#2563eb";
    private static final String MORADO = "#8b5cf6";
    private static final String TURQUESA = "#14b8a6";
    private static final String VERDE = "#22c55e";
    private static final String AMARILLO = "#eab308";
    private static final String NARANJA = "#f97316";
    private static final String ROJO = "#dc2626";

    public DashboardView() {
        this(null, () -> {});
    }

    public DashboardView(Usuario usuario, Runnable cerrarSesion) {

        this.usuario = usuario;

        root.getStyleClass().add("app-root");
        root.setLeft(crearMenu(cerrarSesion));

        VBox principal = new VBox(20);

        principal.setPadding(new Insets(25));
        principal.getStyleClass().add("main-area");

        nombreUsuario.setText(
                usuario == null ? "Vista previa" : usuario.getNombre()
        );

        nombreUsuario.getStyleClass().add("user-label");

        Region espacio = new Region();

        HBox.setHgrow(espacio, Priority.ALWAYS);

        HBox encabezado = new HBox(
                15,
                new Label("Panel académico"),
                espacio,
                crearBotonTema(),
                nombreUsuario
        );

        encabezado.setAlignment(Pos.CENTER_LEFT);

        ScrollPane scroll = new ScrollPane(contenido);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("dashboard-scroll");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox.setVgrow(scroll, Priority.ALWAYS);

        principal.setMinWidth(0);
        contenido.setMinWidth(0);
        datosDashboard.setMinWidth(0);

        principal.getChildren().addAll(encabezado, scroll);

        root.setCenter(principal);

        // Integración de asignaturas con la carrera actual

        registrarModulo(
                "Asignaturas",
                id -> new AsignaturasView(
                        id, usuario.getCarrera()
                ).getRoot()
        );

        registrarModulo(
                "Actividades",
                id -> new ActividadesView(id).getRoot()
        );

        registrarModulo(
                "Seguimiento",
                id -> new SeguimientoView(id).getView()
        );

        registrarModulo(
                "Alertas",
                id -> new AlertasView(id).getView()
        );

        registrarModulo("Reportes", id-> new ReporteView(id).getView());

        configurarFiltros();
        mostrarInicio();
    }

    // Selector de tema

    private Button crearBotonTema() {

        Button boton = new Button(
                TemaUtil.esOscuro() ? "Modo claro" : "Modo oscuro"
        );

        boton.getStyleClass().add("theme-button");

        boton.setOnAction(e -> {

            boolean oscuro = !TemaUtil.esOscuro();

            TemaUtil.cambiarTema(root.getScene(), oscuro);

            boton.setText(oscuro ? "Modo claro" : "Modo oscuro");
        });

        return boton;
    }

    // Menú lateral

    private VBox crearMenu(Runnable cerrarSesion) {

        VBox menu = new VBox(12);

        menu.setPadding(new Insets(20));
        menu.setPrefWidth(235);
        menu.setMinWidth(235);
        menu.setMaxWidth(235);

        menu.getStyleClass().add("sidebar");

        Label logo = new Label("QualityTrack");
        logo.getStyleClass().add("logo");

        Label subtitulo = new Label("Rendimiento académico");
        subtitulo.getStyleClass().add("sidebar-subtitle");

        menu.getChildren().addAll(
                logo, subtitulo, new Separator()
        );

        agregarBoton(menu, "Inicio", this::mostrarInicio);
        agregarBoton(menu, "Mi perfil", this::mostrarPerfil);

        agregarBoton(
                menu, "Asignaturas",
                () -> abrirModulo("Asignaturas")
        );

        agregarBoton(
                menu, "Actividades",
                () -> abrirModulo("Actividades")
        );

        agregarBoton(
                menu, "Seguimiento",
                () -> abrirModulo("Seguimiento")
        );

        agregarBoton(
                menu, "Alertas",
                () -> abrirModulo("Alertas")
        );

        agregarBoton(
                menu, "Reportes",
                () -> abrirModulo("Reportes")
        );

        Region espacio = new Region();

        VBox.setVgrow(espacio, Priority.ALWAYS);

        menu.getChildren().add(espacio);

        agregarBoton(menu, "Cerrar sesión", () -> {

            ButtonType si = new ButtonType(
                    "Sí", ButtonBar.ButtonData.YES
            );

            ButtonType no = new ButtonType(
                    "No", ButtonBar.ButtonData.NO
            );

            Alert confirmacion = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "¿Deseas cerrar sesión?",
                    si, no
            );

            confirmacion.setTitle("QualityTrack");
            confirmacion.setHeaderText(null);

            configurarDialogo(confirmacion);

            if (confirmacion.showAndWait().orElse(no) == si) {
                cerrarSesion.run();
            }
        });

        return menu;
    }

    private void agregarBoton(
            VBox menu, String texto, Runnable accion) {

        Button boton = new Button(texto);

        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);
        boton.getStyleClass().add("menu-button");

        boton.setOnAction(e -> accion.run());

        menu.getChildren().add(boton);
    }

    private void mostrar(Node nodo) {

        contenido.getChildren().setAll(nodo);

        VBox.setVgrow(nodo, Priority.ALWAYS);

        Node padre = contenido.getParent();

        while (padre != null) {

            if (padre instanceof ScrollPane scroll) {

                scroll.setVvalue(0);
                scroll.setHvalue(0);

                break;
            }

            padre = padre.getParent();
        }
    }

    // Perfil

    private void mostrarPerfil() {

        if (usuario == null) {
            return;
        }

        String carreraAnterior = usuario.getCarrera();

        PerfilView perfil = new PerfilView(
                usuario,
                actualizado -> {

                    nombreUsuario.setText(
                            actualizado.getNombre()
                    );

                    usuario.setCarrera(
                            actualizado.getCarrera()
                    );

                    // Detectar cambio de carrera

                    if (!Objects.equals(
                            carreraAnterior,
                            actualizado.getCarrera()
                    )) {

                        cargandoFiltros = true;

                        try {

                            filtroSemestre.setValue(
                                    "Todos los semestres"
                            );

                            filtroAsignatura.getItems().setAll(todas);
                            filtroAsignatura.setValue(todas);

                            datosDashboard.getChildren().clear();
                            indicadores.clear();

                        } finally {

                            cargandoFiltros = false;
                        }

                        // Actualizar el dashboard

                        mostrarInicio();
                    }
                }
        );

        mostrar(perfil.getRoot());
    }

    // Filtros académicos

    private void configurarFiltros() {

        filtroSemestre.getItems().add("Todos los semestres");

        for (int i = 1; i <= 10; i++) {
            filtroSemestre.getItems().add("Semestre " + i);
        }

        filtroSemestre.setValue("Todos los semestres");

        filtroAsignatura.getItems().add(todas);
        filtroAsignatura.setValue(todas);

        filtroSemestre.setMaxWidth(Double.MAX_VALUE);
        filtroAsignatura.setMaxWidth(Double.MAX_VALUE);

        filtroSemestre.valueProperty().addListener(
                (obs, anterior, actual) -> {

                    if (!cargandoFiltros) {

                        cargarFiltroAsignaturas(false);
                        cargarDashboard();
                    }
                }
        );

        filtroAsignatura.valueProperty().addListener(
                (obs, anterior, actual) -> {

                    if (!cargandoFiltros) {
                        cargarDashboard();
                    }
                }
        );
    }

    private Integer obtenerSemestre() {

        String valor = filtroSemestre.getValue();

        if (valor == null || valor.equals("Todos los semestres")) {
            return null;
        }

        return Integer.parseInt(valor.replace("Semestre ", ""));
    }

    private Long obtenerAsignaturaId() {

        DashboardDao.OpcionAsignatura opcion =
                filtroAsignatura.getValue();

        return opcion == null ? null : opcion.id();
    }

    private void cargarFiltroAsignaturas(boolean conservarSeleccion) {

        if (usuario == null) {
            return;
        }

        cargandoFiltros = true;

        try {

            Long anterior = conservarSeleccion
                    ? obtenerAsignaturaId() : null;

            List<DashboardDao.OpcionAsignatura> lista =
                    dashboardDao.listarAsignaturas(
                            usuario.getId(), obtenerSemestre()
                    );

            filtroAsignatura.getItems().clear();
            filtroAsignatura.getItems().add(todas);
            filtroAsignatura.getItems().addAll(lista);

            filtroAsignatura.setValue(
                    lista.stream()
                            .filter(a -> Objects.equals(a.id(), anterior))
                            .findFirst()
                            .orElse(todas)
            );

        } catch (Exception e) {

            mostrarError(e);

        } finally {

            cargandoFiltros = false;
        }
    }

    private VBox crearPanelFiltros() {

        Label titulo = new Label("Filtros académicos");

        titulo.getStyleClass().add("panel-title");

        VBox campoSemestre = new VBox(
                8, new Label("Semestre"), filtroSemestre
        );

        VBox campoAsignatura = new VBox(
                8, new Label("Asignatura"), filtroAsignatura
        );

        HBox.setHgrow(campoSemestre, Priority.ALWAYS);
        HBox.setHgrow(campoAsignatura, Priority.ALWAYS);

        campoSemestre.setMaxWidth(Double.MAX_VALUE);
        campoAsignatura.setMaxWidth(Double.MAX_VALUE);

        Button actualizar = new Button("Actualizar");

        actualizar.getStyleClass().add("primary-button");

        actualizar.setOnAction(e -> {

            cargarFiltroAsignaturas(true);
            cargarDashboard();
        });

        Button limpiar = new Button("Limpiar filtros");

        limpiar.getStyleClass().add("secondary-button");

        limpiar.setOnAction(e -> {

            cargandoFiltros = true;

            filtroSemestre.setValue("Todos los semestres");

            cargandoFiltros = false;

            cargarFiltroAsignaturas(false);
            cargarDashboard();
        });

        HBox filtros = new HBox(
                15,
                campoSemestre,
                campoAsignatura,
                actualizar,
                limpiar
        );

        filtros.setAlignment(Pos.BOTTOM_LEFT);

        VBox panel = new VBox(15, titulo, filtros);

        panel.getStyleClass().add("dashboard-panel");
        panel.setPadding(new Insets(20));

        return panel;
    }

    // Inicio

    private void mostrarInicio() {

        Label titulo = new Label("Mi rendimiento académico");

        titulo.getStyleClass().add("page-title");

        Label bienvenida = new Label(
                usuario == null
                        ? "Bienvenido a QualityTrack"
                        : "Bienvenido, " + nombreUsuario.getText()
        );

        bienvenida.getStyleClass().add("page-subtitle");

        VBox inicio = new VBox(20, titulo, bienvenida);

        inicio.setMinWidth(0);

        separarDePadre(filtroSemestre);
        separarDePadre(filtroAsignatura);
        separarDePadre(datosDashboard);

        if (usuario == null) {

            inicio.getChildren().add(
                    new Label(
                            "Inicia sesión para consultar "
                                    + "tu rendimiento académico."
                    )
            );

            mostrar(inicio);

            return;
        }

        inicio.getChildren().addAll(
                crearPanelFiltros(), datosDashboard
        );

        mostrar(inicio);

        cargarFiltroAsignaturas(true);
        cargarDashboard();
    }

    private void separarDePadre(Node nodo) {

        if (nodo.getParent() instanceof Pane padre) {
            padre.getChildren().remove(nodo);
        }
    }

    // Carga de datos

    private void cargarDashboard() {

        if (usuario == null) {
            return;
        }

        datosDashboard.getChildren().clear();
        indicadores.clear();

        try {

            Integer semestre = obtenerSemestre();
            Long asignaturaId = obtenerAsignaturaId();

            DashboardDao.Resumen resumen =
                    dashboardDao.obtenerResumen(
                            usuario.getId(), semestre, asignaturaId
                    );

            List<DashboardDao.Rendimiento> rendimiento =
                    dashboardDao.obtenerRendimiento(
                            usuario.getId(), semestre, asignaturaId
                    );

            String cantidadAlertas = obtenerCantidadAlertas(
                    semestre, asignaturaId
            );

            GridPane tarjetas = crearIndicadoresPrincipales(
                    resumen, cantidadAlertas
            );

            Label aclaracion = new Label(
                    "El rendimiento se calcula sobre los puntos "
                            + "evaluados de la selección actual. "
                            + "Las actividades no entregadas "
                            + "cuentan como cero puntos. "
                            + "Las actividades pendientes de calificación "
                            + "no reducen el rendimiento."
            );

            aclaracion.getStyleClass().add("page-subtitle");
            aclaracion.setWrapText(true);

            VBox barras = crearGraficoRendimiento(rendimiento);
            VBox circular = crearGraficoActividades(resumen);

            barras.setMinWidth(0);
            circular.setMinWidth(0);

            GridPane graficos = new GridPane();

            graficos.setHgap(20);

            ColumnConstraints izquierda = new ColumnConstraints();

            izquierda.setPercentWidth(65);
            izquierda.setHgrow(Priority.ALWAYS);
            izquierda.setMinWidth(0);

            ColumnConstraints derecha = new ColumnConstraints();

            derecha.setPercentWidth(35);
            derecha.setHgrow(Priority.ALWAYS);
            derecha.setMinWidth(0);

            graficos.getColumnConstraints().addAll(
                    izquierda, derecha
            );

            graficos.add(barras, 0, 0);
            graficos.add(circular, 1, 0);

            datosDashboard.getChildren().addAll(
                    tarjetas,
                    aclaracion,
                    graficos,
                    crearPanelEstadisticas(resumen),
                    crearPanelProgreso(rendimiento),
                    crearPanelMeta()
            );

        } catch (Exception e) {

            mostrarError(e);

            datosDashboard.getChildren().add(
                    new Label("No se pudieron cargar los datos.")
            );
        }
    }

    // Indicadores principales

    private GridPane crearIndicadoresPrincipales(
            DashboardDao.Resumen resumen,
            String cantidadAlertas) {

        GridPane tarjetas = crearCuadricula(4);

        VBox tarjetaAlertas = crearIndicador(
                "Alertas", cantidadAlertas
        );

        tarjetaAlertas.setOnMouseClicked(
                e -> abrirModulo("Alertas")
        );

        tarjetaAlertas.setStyle("-fx-cursor: hand;");

        Tooltip.install(
                tarjetaAlertas,
                new Tooltip(
                        "Haz clic para consultar las alertas académicas."
                )
        );

        tarjetas.add(
                crearIndicador(
                        "Asignaturas",
                        String.valueOf(resumen.asignaturas())
                ), 0, 0
        );

        tarjetas.add(
                crearIndicador(
                        "Actividades",
                        String.valueOf(resumen.actividades())
                ), 1, 0
        );

        tarjetas.add(
                crearIndicador(
                        "Rendimiento general",
                        resumen.promedio() == null
                                ? "Sin datos"
                                : String.format("%.1f%%", resumen.promedio())
                ), 2, 0
        );

        tarjetas.add(tarjetaAlertas, 3, 0);

        tarjetas.add(
                crearIndicador(
                        "No entregadas",
                        String.valueOf(resumen.noEntregadas()),
                        resumen.noEntregadas() > 0
                                ? "academic-danger" : null
                ), 0, 1
        );

        tarjetas.add(
                crearIndicador(
                        "Entregas tardías",
                        String.valueOf(resumen.entregasTardias()),
                        resumen.entregasTardias() > 0
                                ? "academic-warning" : null
                ), 1, 1
        );

        tarjetas.add(
                crearIndicador(
                        "Actividades vencidas",
                        String.valueOf(resumen.vencidas()),
                        resumen.vencidas() > 0
                                ? "academic-warning" : null
                ), 2, 1
        );

        tarjetas.add(
                crearIndicador(
                        "Puntos perdidos",
                        formato(resumen.puntosPerdidos()),
                        resumen.puntosPerdidos() > 0
                                ? "academic-danger" : null
                ), 3, 1
        );

        return tarjetas;
    }

    // Cantidad de alertas

    private String obtenerCantidadAlertas(
            Integer semestre, Long asignaturaId) {

        try {

            long cantidad = seguimientoService.contarAlertas(
                    usuario.getId(), semestre, asignaturaId
            );

            return String.valueOf(cantidad);

        } catch (Exception e) {

            e.printStackTrace();

            return "—";
        }
    }

    // Crear cuadrículas

    private GridPane crearCuadricula(int columnas) {

        GridPane grid = new GridPane();

        grid.setHgap(15);
        grid.setVgap(15);

        for (int i = 0; i < columnas; i++) {

            ColumnConstraints columna = new ColumnConstraints();

            columna.setPercentWidth(100.0 / columnas);
            columna.setHgrow(Priority.ALWAYS);
            columna.setMinWidth(0);

            grid.getColumnConstraints().add(columna);
        }

        return grid;
    }

    // Indicadores

    private VBox crearIndicador(String titulo, String valor) {

        return crearIndicador(titulo, valor, null);
    }

    private VBox crearIndicador(
            String titulo, String valor, String clase) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add("indicator-title");
        etiqueta.setWrapText(true);

        Label numero = new Label(valor);

        numero.getStyleClass().add("indicator-value");
        numero.setWrapText(true);

        if (clase != null) {
            numero.getStyleClass().add(clase);
        }

        indicadores.put(titulo, numero);

        VBox tarjeta = new VBox(12, etiqueta, numero);

        tarjeta.getStyleClass().add("indicator-card");
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        tarjeta.setMinWidth(0);

        HBox.setHgrow(tarjeta, Priority.ALWAYS);
        GridPane.setHgrow(tarjeta, Priority.ALWAYS);

        return tarjeta;
    }

    // Gráfico de barras

    private VBox crearGraficoRendimiento(
            List<DashboardDao.Rendimiento> rendimiento) {

        Label titulo = new Label("Rendimiento por asignatura");

        titulo.getStyleClass().add("panel-title");

        VBox panel = new VBox(15, titulo);

        panel.getStyleClass().add("dashboard-panel");

        if (rendimiento.isEmpty()) {

            panel.getChildren().add(
                    new Label(
                            "No hay asignaturas para los filtros seleccionados."
                    )
            );

            return panel;
        }

        CategoryAxis ejeX = new CategoryAxis();

        ejeX.setTickLabelRotation(-30);

        NumberAxis ejeY = new NumberAxis(0, 100, 20);

        ejeY.setLabel("Puntos acumulados");

        BarChart<String, Number> grafico =
                new BarChart<>(ejeX, ejeY);

        grafico.getStyleClass().add("academic-chart");

        grafico.setAnimated(false);
        grafico.setLegendVisible(false);

        grafico.setCategoryGap(30);
        grafico.setBarGap(4);

        grafico.setPrefHeight(350);
        grafico.setMinHeight(350);

        double ancho = Math.max(
                420, rendimiento.size() * 165.0
        );

        grafico.setMinWidth(ancho);
        grafico.setPrefWidth(ancho);

        XYChart.Series<String, Number> corte1 = new XYChart.Series<>();
        XYChart.Series<String, Number> corte2 = new XYChart.Series<>();
        XYChart.Series<String, Number> corte3 = new XYChart.Series<>();

        corte1.setName("Corte 1");
        corte2.setName("Corte 2");
        corte3.setName("Corte 3");

        for (DashboardDao.Rendimiento dato : rendimiento) {

            String nombre = dato.asignatura();
            String corto = abreviarAsignatura(nombre);
            String categoria = corto + " #" + dato.id();

            agregarBarra(
                    corte1, categoria, nombre,
                    "Corte 1", dato.corte1(), AZUL
            );

            agregarBarra(
                    corte2, categoria, nombre,
                    "Corte 2", dato.corte2(), MORADO
            );

            agregarBarra(
                    corte3, categoria, nombre,
                    "Corte 3", dato.corte3(), TURQUESA
            );
        }

        grafico.getData().addAll(corte1, corte2, corte3);

        ScrollPane desplazamiento = new ScrollPane(grafico);

        desplazamiento.setFitToWidth(true);
        desplazamiento.setFitToHeight(true);
        desplazamiento.setPrefHeight(380);
        desplazamiento.setMinHeight(380);
        desplazamiento.setMinWidth(0);

        desplazamiento.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        desplazamiento.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        desplazamiento.getStyleClass().add("dashboard-scroll");

        FlowPane leyenda = new FlowPane(
                15, 10,
                crearLeyenda("Corte 1", AZUL),
                crearLeyenda("Corte 2", MORADO),
                crearLeyenda("Corte 3", TURQUESA)
        );

        leyenda.setAlignment(Pos.CENTER);

        Label descripcion = new Label(
                "Coloca el cursor sobre una barra "
                        + "para consultar los puntos exactos. "
                        + "Los cortes sin puntos obtenidos "
                        + "muestran cero puntos acumulados."
        );

        descripcion.setWrapText(true);
        descripcion.getStyleClass().add("page-subtitle");

        panel.getChildren().addAll(
                desplazamiento, leyenda, descripcion
        );

        return panel;
    }

    private void agregarBarra(
            XYChart.Series<String, Number> serie,
            String categoria,
            String asignatura,
            String corte,
            double puntos,
            String color) {

        XYChart.Data<String, Number> dato =
                new XYChart.Data<>(categoria, puntos);

        dato.nodeProperty().addListener(
                (obs, anterior, actual) -> {

                    if (actual != null) {

                        actual.setStyle(
                                "-fx-bar-fill: " + color + ";"
                        );

                        Tooltip.install(
                                actual,
                                new Tooltip(
                                        asignatura + "\n"
                                                + corte + ": "
                                                + formato(puntos)
                                                + " / 100 puntos"
                                )
                        );
                    }
                }
        );

        serie.getData().add(dato);
    }

    private String abreviarAsignatura(String nombre) {

        return switch (nombre.toLowerCase()) {

            case "administración de bases de datos" ->
                    "Administración BD";

            case "programación de aplicaciones de escritorio" ->
                    "Programación escritorio";

            case "tecnología de redes ii" ->
                    "Redes II";

            case "tecnología de redes i" ->
                    "Redes I";

            case "b1 communicative english" ->
                    "Inglés B1";

            default -> nombre.length() > 24
                    ? nombre.substring(0, 21) + "..."
                    : nombre;
        };
    }

    // Gráfico circular

    private VBox crearGraficoActividades(
            DashboardDao.Resumen resumen) {

        Label titulo = new Label("Estado de actividades");

        titulo.getStyleClass().add("panel-title");

        VBox panel = new VBox(15, titulo);

        panel.getStyleClass().add("dashboard-panel");

        PieChart grafico = new PieChart();

        grafico.setAnimated(false);
        grafico.setLegendVisible(false);
        grafico.setLabelsVisible(false);

        grafico.setPrefHeight(280);
        grafico.setMinHeight(260);
        grafico.setMinWidth(0);

        agregarPorcion(
                grafico, "Pendientes",
                resumen.pendientes(), AMARILLO
        );

        agregarPorcion(
                grafico, "Entregadas",
                resumen.entregadas(), AZUL
        );

        agregarPorcion(
                grafico, "Calificadas",
                resumen.calificadas(), VERDE
        );

        agregarPorcion(
                grafico, "No entregadas",
                resumen.noEntregadas(), ROJO
        );

        agregarPorcion(
                grafico, "Entrega tardía",
                resumen.tardiasSinCalificar(), NARANJA
        );

        if (resumen.actividades() == 0) {

            panel.getChildren().add(
                    new Label("No hay actividades registradas.")
            );

        } else {

            panel.getChildren().add(grafico);
        }

        VBox leyenda = new VBox(
                12,
                crearFilaEstado(
                        "Pendientes", resumen.pendientes(), AMARILLO
                ),
                crearFilaEstado(
                        "Entregadas", resumen.entregadas(), AZUL
                ),
                crearFilaEstado(
                        "Calificadas", resumen.calificadas(), VERDE
                ),
                crearFilaEstado(
                        "No entregadas", resumen.noEntregadas(), ROJO
                ),
                crearFilaEstado(
                        "Tardías sin calificar",
                        resumen.tardiasSinCalificar(), NARANJA
                )
        );

        Label aclaracion = new Label(
                "Las entregas tardías que ya tienen nota "
                        + "se incluyen en las actividades calificadas."
        );

        aclaracion.getStyleClass().add("page-subtitle");
        aclaracion.setWrapText(true);

        panel.getChildren().addAll(leyenda, aclaracion);

        return panel;
    }

    private void agregarPorcion(
            PieChart grafico,
            String nombre,
            long cantidad,
            String color) {

        if (cantidad <= 0) {
            return;
        }

        PieChart.Data dato = new PieChart.Data(nombre, cantidad);

        dato.nodeProperty().addListener(
                (obs, anterior, actual) -> {

                    if (actual != null) {

                        configurarPorcion(
                                actual, nombre, cantidad, color
                        );
                    }
                }
        );

        grafico.getData().add(dato);

        if (dato.getNode() != null) {

            configurarPorcion(
                    dato.getNode(), nombre, cantidad, color
            );
        }
    }

    private void configurarPorcion(
            Node nodo,
            String nombre,
            long cantidad,
            String color) {

        nodo.setStyle("-fx-pie-color: " + color + ";");

        Tooltip.install(
                nodo,
                new Tooltip(nombre + ": " + cantidad)
        );
    }

    // Leyendas de gráficos

    private HBox crearLeyenda(String nombre, String color) {

        Rectangle cuadrado = new Rectangle(
                12, 12, Color.web(color)
        );

        cuadrado.setArcWidth(4);
        cuadrado.setArcHeight(4);

        Label etiqueta = new Label(nombre);

        etiqueta.setWrapText(true);

        HBox fila = new HBox(8, cuadrado, etiqueta);

        fila.setAlignment(Pos.CENTER_LEFT);

        return fila;
    }

    private HBox crearFilaEstado(
            String nombre, long cantidad, String color) {

        HBox etiqueta = crearLeyenda(nombre, color);

        Region espacio = new Region();

        HBox.setHgrow(espacio, Priority.ALWAYS);

        Label numero = new Label(String.valueOf(cantidad));

        numero.setStyle(
                "-fx-font-weight: bold;"
                        + "-fx-font-size: 15px;"
        );

        HBox fila = new HBox(
                10, etiqueta, espacio, numero
        );

        fila.setAlignment(Pos.CENTER_LEFT);

        return fila;
    }

    // Estadísticas académicas

    private VBox crearPanelEstadisticas(
            DashboardDao.Resumen resumen) {

        Label titulo = new Label("Estadísticas académicas");

        titulo.getStyleClass().add("panel-title");

        Label descripcion = new Label(
                "Resumen de los puntos evaluados "
                        + "y los hábitos de entrega."
        );

        descripcion.getStyleClass().add("page-subtitle");
        descripcion.setWrapText(true);

        GridPane datos = crearCuadricula(3);

        datos.add(
                crearDato(
                        "Puntos evaluados",
                        formato(resumen.puntosEvaluados()),
                        null
                ), 0, 0
        );

        datos.add(
                crearDato(
                        "Puntos obtenidos",
                        formato(resumen.puntosObtenidos()),
                        "academic-success"
                ), 1, 0
        );

        datos.add(
                crearDato(
                        "Puntos perdidos",
                        formato(resumen.puntosPerdidos()),
                        resumen.puntosPerdidos() > 0
                                ? "academic-danger" : null
                ), 2, 0
        );

        long entregadasTotales =
                resumen.entregadas()
                        + resumen.calificadas()
                        + resumen.tardiasSinCalificar();

        long entregadasATiempo = Math.max(
                0, entregadasTotales - resumen.entregasTardias()
        );

        long actividadesResueltas =
                entregadasTotales + resumen.noEntregadas();

        String puntualidad = entregadasTotales == 0
                ? "Sin datos"
                : String.format(
                "%.1f%%",
                entregadasATiempo * 100.0 / entregadasTotales
        );

        String cumplimiento = actividadesResueltas == 0
                ? "Sin datos"
                : String.format(
                "%.1f%%",
                entregadasTotales * 100.0 / actividadesResueltas
        );

        datos.add(
                crearDato("Puntualidad", puntualidad, null),
                0, 1
        );

        datos.add(
                crearDato("Cumplimiento", cumplimiento, null),
                1, 1
        );

        datos.add(
                crearDato(
                        "Entregadas sin calificar",
                        String.valueOf(
                                resumen.entregadas()
                                        + resumen.tardiasSinCalificar()
                        ),
                        null
                ), 2, 1
        );

        Label aclaracion = new Label(
                "La puntualidad considera las actividades "
                        + "entregadas a tiempo respecto al total entregado. "
                        + "El cumplimiento incluye las actividades "
                        + "entregadas y no entregadas. "
                        + "Las pendientes todavía no se consideran "
                        + "actividades resueltas."
        );

        aclaracion.setWrapText(true);
        aclaracion.getStyleClass().add("page-subtitle");

        VBox panel = new VBox(
                15, titulo, descripcion, datos, aclaracion
        );

        panel.getStyleClass().add("dashboard-panel");
        panel.setPadding(new Insets(20));

        return panel;
    }

    private VBox crearDato(
            String titulo, String valor, String clase) {

        Label etiqueta = new Label(titulo);

        etiqueta.getStyleClass().add("page-subtitle");
        etiqueta.setWrapText(true);

        Label numero = new Label(valor);

        numero.getStyleClass().add("academic-value");
        numero.setWrapText(true);

        if (clase != null) {
            numero.getStyleClass().add(clase);
        }

        VBox dato = new VBox(8, etiqueta, numero);

        dato.getStyleClass().add("progress-card");
        dato.setPadding(new Insets(15));
        dato.setMinWidth(0);
        dato.setMaxWidth(Double.MAX_VALUE);

        return dato;
    }

    // Progreso académico

    private VBox crearPanelProgreso(
            List<DashboardDao.Rendimiento> rendimiento) {

        Label titulo = new Label("Progreso hacia la aprobación");

        titulo.getStyleClass().add("panel-title");

        Label descripcion = new Label(
                "Meta académica: 210 puntos acumulados por asignatura."
        );

        descripcion.getStyleClass().add("page-subtitle");

        VBox panel = new VBox(20, titulo, descripcion);

        panel.getStyleClass().add("dashboard-panel");
        panel.setMinWidth(0);

        if (rendimiento.isEmpty()) {

            panel.getChildren().add(
                    new Label("No hay asignaturas disponibles.")
            );

            return panel;
        }

        for (DashboardDao.Rendimiento dato : rendimiento) {

            Label nombre = new Label(dato.asignatura());

            nombre.setStyle(
                    "-fx-font-size: 15px;"
                            + "-fx-font-weight: bold;"
            );

            nombre.setWrapText(true);

            Label puntos = new Label(
                    String.format("%.1f / 210 puntos", dato.total())
            );

            Region espacio = new Region();

            HBox.setHgrow(espacio, Priority.ALWAYS);

            HBox encabezado = new HBox(
                    15, nombre, espacio, puntos
            );

            encabezado.setAlignment(Pos.CENTER_LEFT);

            boolean metaAlcanzada =
                    dato.total() >= 210 - 0.000001;

            boolean imposible =
                    dato.faltantes() > dato.disponibles() + 0.000001;

            String color;

            if (metaAlcanzada) {

                color = VERDE;

            } else if (imposible) {

                color = ROJO;

            } else {

                color = AZUL;
            }

            StackPane barra = crearBarraProgreso(
                    dato.progreso(), color
            );

            Label porcentaje = new Label(
                    String.format(
                            "%.1f%% de la meta",
                            dato.progreso() * 100
                    )
            );

            porcentaje.getStyleClass().add("page-subtitle");

            FlowPane cortes = new FlowPane(
                    20, 10,
                    crearEtiquetaCorte(
                            "Corte 1", dato.corte1(), AZUL
                    ),
                    crearEtiquetaCorte(
                            "Corte 2", dato.corte2(), MORADO
                    ),
                    crearEtiquetaCorte(
                            "Corte 3", dato.corte3(), TURQUESA
                    )
            );

            GridPane estadisticas = crearCuadricula(3);

            estadisticas.add(
                    crearDato(
                            "Disponibles",
                            formato(dato.disponibles()),
                            null
                    ), 0, 0
            );

            estadisticas.add(
                    crearDato(
                            "Perdidos",
                            formato(dato.perdidos()),
                            dato.perdidos() > 0
                                    ? "academic-danger" : null
                    ), 1, 0
            );

            estadisticas.add(
                    crearDato(
                            "Máximo alcanzable",
                            formato(dato.maximoAlcanzable()) + " / 300",
                            null
                    ), 2, 0
            );

            Label estado = new Label();

            estado.setWrapText(true);

            if (metaAlcanzada) {

                estado.setText("Meta de aprobación alcanzada.");

                estado.getStyleClass().add("academic-success");

            } else if (imposible) {

                estado.setText(
                        "No es posible alcanzar la meta "
                                + "con los puntos disponibles actuales."
                );

                estado.getStyleClass().add("academic-danger");

            } else {

                estado.setText(
                        String.format(
                                "Te faltan %.1f puntos de los "
                                        + "%.1f disponibles para aprobar.",
                                dato.faltantes(),
                                dato.disponibles()
                        )
                );

                estado.getStyleClass().add("page-subtitle");
            }

            VBox fila = new VBox(
                    12,
                    encabezado,
                    barra,
                    porcentaje,
                    cortes,
                    estadisticas,
                    estado
            );

            fila.getStyleClass().add("progress-card");
            fila.setMinWidth(0);

            panel.getChildren().add(fila);
        }

        return panel;
    }

    // Barra de progreso adaptable al tema

    private StackPane crearBarraProgreso(
            double progreso, String color) {

        StackPane fondo = new StackPane();

        fondo.setMinHeight(14);
        fondo.setPrefHeight(14);
        fondo.setMaxHeight(14);

        fondo.setMinWidth(0);
        fondo.setPrefWidth(0);
        fondo.setMaxWidth(Double.MAX_VALUE);

        fondo.getStyleClass().add("progress-track");

        Region relleno = new Region();

        relleno.setMinWidth(0);
        relleno.setMinHeight(14);
        relleno.setPrefHeight(14);
        relleno.setMaxHeight(14);

        relleno.setStyle(
                "-fx-background-color: " + color
                        + "; -fx-background-radius: 8;"
        );

        double valor = Math.max(0, Math.min(1, progreso));

        relleno.prefWidthProperty().bind(
                fondo.widthProperty().multiply(valor)
        );

        relleno.maxWidthProperty().bind(
                fondo.widthProperty().multiply(valor)
        );

        StackPane.setAlignment(relleno, Pos.CENTER_LEFT);

        fondo.getChildren().add(relleno);

        return fondo;
    }

    // Etiquetas de los cortes

    private Label crearEtiquetaCorte(
            String nombre, double puntos, String color) {

        Label etiqueta = new Label(
                String.format("%s: %.1f / 100", nombre, puntos)
        );

        etiqueta.getStyleClass().add("cut-label");

        Runnable actualizarColor = () -> {

            String colorTexto = color;

            if (TemaUtil.esOscuro()) {

                colorTexto = switch (color) {

                    case AZUL -> "#60a5fa";
                    case MORADO -> "#a78bfa";
                    case TURQUESA -> "#2dd4bf";
                    default -> color;
                };
            }

            etiqueta.setStyle(
                    "-fx-text-fill: " + colorTexto + ";"
                            + "-fx-font-weight: bold;"
            );
        };

        actualizarColor.run();

        ListChangeListener<String> listenerTema =
                cambio -> actualizarColor.run();

        etiqueta.sceneProperty().addListener(
                (obs, anterior, actual) -> {

                    if (anterior != null) {

                        anterior.getStylesheets()
                                .removeListener(listenerTema);
                    }

                    if (actual != null) {

                        actualizarColor.run();

                        actual.getStylesheets()
                                .addListener(listenerTema);
                    }
                }
        );

        return etiqueta;
    }

    // Meta académica

    private VBox crearPanelMeta() {

        Label titulo = new Label("Información académica");

        titulo.getStyleClass().add("panel-title");

        Label descripcion = new Label(
                "Cada asignatura tiene tres cortes de 100 puntos."
        );

        Label objetivo = new Label(
                "La meta de aprobación es 210 puntos de 300."
        );

        Label pendientes = new Label(
                "Las actividades pendientes o entregadas "
                        + "sin calificar no disminuyen "
                        + "el rendimiento general."
        );

        Label noEntregadas = new Label(
                "Las actividades no entregadas cuentan "
                        + "como cero puntos obtenidos "
                        + "y reducen los puntos disponibles."
        );

        Label tardias = new Label(
                "Las entregas tardías no reciben "
                        + "una penalización automática. "
                        + "Su calificación depende de la nota registrada."
        );

        Label cortesCerrados = new Label(
                "Los cortes cerrados no tienen "
                        + "puntos adicionales disponibles."
        );

        descripcion.setWrapText(true);
        objetivo.setWrapText(true);
        pendientes.setWrapText(true);
        noEntregadas.setWrapText(true);
        tardias.setWrapText(true);
        cortesCerrados.setWrapText(true);

        VBox panel = new VBox(
                12,
                titulo,
                descripcion,
                objetivo,
                pendientes,
                noEntregadas,
                tardias,
                cortesCerrados
        );

        panel.getStyleClass().add("dashboard-panel");

        return panel;
    }

    // Integración de módulos

    public void actualizarIndicador(
            String nombre, String valor) {

        if ("Promedio".equals(nombre)) {
            nombre = "Rendimiento general";
        }

        Label indicador = indicadores.get(nombre);

        if (indicador != null) {
            indicador.setText(valor);
        }
    }

    public void registrarModulo(
            String nombre, Function<Long, Node> fabrica) {

        modulos.put(nombre, fabrica);
    }

    private void abrirModulo(String nombre) {

        Function<Long, Node> modulo = modulos.get(nombre);

        if (modulo != null && usuario != null) {

            try {

                mostrar(modulo.apply(usuario.getId()));

            } catch (Exception e) {

                mostrarError(e);
            }

        } else {

            Label titulo = new Label(nombre);

            titulo.getStyleClass().add("page-title");

            Label mensaje = new Label(
                    usuario == null
                            ? "Inicia sesión para continuar."
                            : "Módulo pendiente de integración."
            );

            mostrar(new VBox(15, titulo, mensaje));
        }
    }

    // Formatear números

    private String formato(double valor) {

        return String.format("%.2f", valor);
    }

    // Configurar diálogos

    private void configurarDialogo(Alert alerta) {

        if (root.getScene() != null
                && root.getScene().getWindow() != null) {

            alerta.initOwner(root.getScene().getWindow());

            alerta.getDialogPane()
                    .getStylesheets()
                    .setAll(root.getScene().getStylesheets());
        }

        if (TemaUtil.esOscuro()) {

            alerta.getDialogPane()
                    .getStyleClass()
                    .add("academic-dark-dialog");
        }
    }

    // Manejo de errores

    private void mostrarError(Exception e) {

        e.printStackTrace();

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("QualityTrack");
        alerta.setHeaderText(null);

        alerta.setContentText(
                "No se pudieron cargar los datos. Revisa la terminal."
        );

        configurarDialogo(alerta);

        alerta.showAndWait();
    }

    public BorderPane getRoot() {

        return root;
    }
}