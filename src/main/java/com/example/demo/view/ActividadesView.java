package com.example.demo.view;

import com.example.demo.dao.ActividadDao;
import com.example.demo.dao.AsignaturaDao;
import com.example.demo.dao.CorteDao;
import com.example.demo.model.Actividad;
import com.example.demo.model.Asignatura;
import com.example.demo.model.Corte;
import com.example.demo.util.TemaUtil;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class ActividadesView {

    private final VBox root = new VBox(20);
    private final Long usuarioId;

    private final AsignaturaDao asignaturaDao = new AsignaturaDao();
    private final CorteDao corteDao = new CorteDao();
    private final ActividadDao actividadDao = new ActividadDao();

    // Controles de gestión

    private final ComboBox<Asignatura> asignatura = new ComboBox<>();
    private final ComboBox<Corte> corte = new ComboBox<>();
    private final ComboBox<Actividad.Tipo> tipo = new ComboBox<>();
    private final ComboBox<Actividad.Estado> estado = new ComboBox<>();

    private final TextField nombre = new TextField();
    private final TextField descripcion = new TextField();
    private final TextField puntosMaximos = new TextField();
    private final TextField nota = new TextField();
    private final DatePicker fecha = new DatePicker();

    private final Label total = new Label();
    private final Label informacionEstado = new Label();

    private final TableView<Actividad> tabla = new TableView<>();

    private Actividad seleccionada;

    // Controles del resumen general

    private final ComboBox<String> filtroAsignatura = new ComboBox<>();
    private final ComboBox<String> filtroCorte = new ComboBox<>();
    private final ComboBox<String> filtroEstado = new ComboBox<>();

    private final TextField buscador = new TextField();

    private final TableView<Actividad> tablaResumen = new TableView<>();

    private final Label totalActividades = new Label("0");
    private final Label totalPendientes = new Label("0");
    private final Label totalEntregadas = new Label("0");
    private final Label totalCalificadas = new Label("0");
    private final Label totalNoEntregadas = new Label("0");
    private final Label totalTardias = new Label("0");

    private List<Actividad> todasActividades = new ArrayList<>();

    public ActividadesView(Long usuarioId) {

        this.usuarioId = usuarioId;

        root.setPadding(new Insets(20));

        Label titulo = new Label("Mis actividades");
        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label(
                "Gestiona tus evaluaciones, entregas y consulta "
                        + "tu historial académico."
        );

        subtitulo.getStyleClass().add("page-subtitle");

        configurarSelectores();
        configurarTabla();

        TabPane pestanas = new TabPane();

        Tab gestion = new Tab(
                "Gestionar actividades",
                crearGestion()
        );

        Tab resumen = new Tab(
                "Resumen general",
                crearResumen()
        );

        gestion.setClosable(false);
        resumen.setClosable(false);

        pestanas.getTabs().addAll(gestion, resumen);

        pestanas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    if (actual == resumen) {
                        cargarResumen();
                    }

                    if (actual == gestion) {
                        cargarActividades();
                    }
                });

        VBox.setVgrow(pestanas, Priority.ALWAYS);

        root.getChildren().addAll(
                titulo,
                subtitulo,
                pestanas
        );

        cargarAsignaturas();
    }

    // Pestaña de gestión

    private ScrollPane crearGestion() {

        nombre.setPromptText("Ej. Primer examen");

        descripcion.setPromptText(
                "Descripción opcional"
        );

        puntosMaximos.setPromptText(
                "Dejar vacío si todavía no conoces su valor"
        );

        nota.setPromptText("Puntos obtenidos");

        GridPane formulario = new GridPane();

        formulario.setHgap(20);
        formulario.setVgap(12);
        formulario.setPadding(new Insets(20));

        formulario.getStyleClass().add("dashboard-panel");

        ColumnConstraints izquierda = new ColumnConstraints();
        izquierda.setPercentWidth(50);

        ColumnConstraints derecha = new ColumnConstraints();
        derecha.setPercentWidth(50);

        formulario.getColumnConstraints().addAll(
                izquierda,
                derecha
        );

        formulario.add(
                crearCampo("Asignatura", asignatura),
                0, 0
        );

        formulario.add(
                crearCampo("Corte", corte),
                1, 0
        );

        formulario.add(total, 0, 1, 2, 1);

        formulario.add(
                crearCampo("Nombre de la actividad", nombre),
                0, 2
        );

        formulario.add(
                crearCampo("Tipo de actividad", tipo),
                1, 2
        );

        formulario.add(
                crearCampo("Descripción", descripcion),
                0, 3, 2, 1
        );

        formulario.add(
                crearCampo("Puntos máximos", puntosMaximos),
                0, 4
        );

        formulario.add(
                crearCampo("Fecha límite de entrega", fecha),
                1, 4
        );

        Button registrar = new Button("Registrar actividad");
        registrar.setOnAction(e -> registrar());

        Button actualizar = new Button("Guardar cambios");
        actualizar.setOnAction(e -> actualizar());

        Button eliminar = new Button("Eliminar actividad");
        eliminar.setOnAction(e -> eliminar());

        Button limpiar = new Button("Limpiar");
        limpiar.setOnAction(e -> limpiar());

        FlowPane botones = new FlowPane(
                10, 10,
                registrar,
                actualizar,
                eliminar,
                limpiar
        );

        formulario.add(botones, 0, 5, 2, 1);

        Label tituloTabla = new Label(
                "Actividades del corte seleccionado"
        );

        tituloTabla.getStyleClass().add("page-title");

        Button guardarNota = new Button(
                "Guardar calificación"
        );

        guardarNota.setOnAction(e -> calificar());

        Button actualizarEstado = new Button(
                "Actualizar estado"
        );

        actualizarEstado.setOnAction(e -> cambiarEstado());

        informacionEstado.setWrapText(true);

        informacionEstado.getStyleClass().add(
                "page-subtitle"
        );

        informacionEstado.setText(
                "Selecciona una actividad para modificar su estado."
        );

        VBox panelNota = new VBox(
                10,
                new Label("Puntos obtenidos"),
                nota,
                guardarNota
        );

        VBox panelEstado = new VBox(
                10,
                new Label("Estado de la actividad"),
                estado,
                actualizarEstado,
                informacionEstado
        );

        panelNota.setMaxWidth(Double.MAX_VALUE);
        panelEstado.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(panelNota, Priority.ALWAYS);
        HBox.setHgrow(panelEstado, Priority.ALWAYS);

        HBox calificaciones = new HBox(
                20,
                panelNota,
                panelEstado
        );

        calificaciones.setPadding(new Insets(20));

        calificaciones.getStyleClass().add(
                "dashboard-panel"
        );

        VBox gestion = new VBox(
                20,
                formulario,
                tituloTabla,
                tabla,
                calificaciones
        );

        gestion.setPadding(new Insets(15));

        ScrollPane scroll = new ScrollPane(gestion);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        return scroll;
    }

    private VBox crearCampo(
            String etiqueta,
            Control control) {

        control.setMaxWidth(Double.MAX_VALUE);

        return new VBox(
                6,
                new Label(etiqueta),
                control
        );
    }

    // Configuración de selectores

    private void configurarSelectores() {

        asignatura.setPromptText("Selecciona una asignatura");
        corte.setPromptText("Selecciona un corte");
        tipo.setPromptText("Selecciona el tipo");
        estado.setPromptText("Selecciona el estado");

        tipo.getItems().setAll(
                Actividad.Tipo.values()
        );

        estado.getItems().setAll(
                Actividad.Estado.values()
        );

        estado.setConverter(
                new StringConverter<Actividad.Estado>() {

                    @Override
                    public String toString(Actividad.Estado valor) {

                        return nombreEstado(valor);
                    }

                    @Override
                    public Actividad.Estado fromString(String texto) {

                        for (Actividad.Estado valor
                                : Actividad.Estado.values()) {

                            if (nombreEstado(valor).equals(texto)) {
                                return valor;
                            }
                        }

                        return null;
                    }
                }
        );

        asignatura.setMaxWidth(Double.MAX_VALUE);
        corte.setMaxWidth(Double.MAX_VALUE);
        tipo.setMaxWidth(Double.MAX_VALUE);
        estado.setMaxWidth(Double.MAX_VALUE);
        fecha.setMaxWidth(Double.MAX_VALUE);

        corte.setDisable(true);

        estado.valueProperty().addListener(
                (obs, anterior, actual) ->
                        actualizarInformacionEstado(actual)
        );

        asignatura.valueProperty().addListener(
                (obs, anterior, actual) -> {

                    limpiar();

                    corte.setValue(null);
                    corte.getItems().clear();
                    tabla.getItems().clear();
                    total.setText("");

                    corte.setDisable(actual == null);

                    if (actual != null) {

                        try {

                            corte.getItems().setAll(
                                    corteDao.listar(
                                            actual.getId(),
                                            usuarioId
                                    )
                            );

                        } catch (Exception e) {

                            mostrarError(e);
                        }
                    }
                }
        );

        corte.valueProperty().addListener(
                (obs, anterior, actual) -> {

                    limpiar();
                    cargarActividades();
                }
        );
    }

    // Nombres de los estados

    private String nombreEstado(Actividad.Estado valor) {

        if (valor == null) {
            return "";
        }

        return switch (valor) {

            case PENDIENTE -> "Pendiente";

            case ENTREGADA -> "Entregada";

            case CALIFICADA -> "Calificada";

            case NO_ENTREGADA -> "No entregada";

            case ENTREGA_TARDIA -> "Entrega tardía";
        };
    }

    private String estadoVisible(Actividad actividad) {

        if (actividad.getEstado() == Actividad.Estado.CALIFICADA
                && actividad.isEntregaTardia()) {

            return "Calificada (tardía)";
        }

        if (actividad.getEstado() == Actividad.Estado.PENDIENTE
                && actividad.isVencida()) {

            return "Pendiente (vencida)";
        }

        return nombreEstado(actividad.getEstado());
    }

    // Información del estado seleccionado

    private void actualizarInformacionEstado(
            Actividad.Estado valor) {

        if (valor == null) {

            informacionEstado.setText(
                    "Selecciona una actividad para modificar su estado."
            );

            return;
        }

        String mensaje = switch (valor) {

            case PENDIENTE ->
                    "La actividad todavía no se ha entregado.";

            case ENTREGADA ->
                    "La actividad fue entregada y espera calificación.";

            case ENTREGA_TARDIA ->
                    "La actividad fue entregada fuera del plazo. "
                            + "Todavía puede recibir una calificación.";

            case NO_ENTREGADA ->
                    "La actividad se considerará perdida "
                            + "y obtendrá cero puntos.";

            case CALIFICADA ->
                    "Utiliza Guardar calificación para registrar la nota.";
        };

        informacionEstado.setText(mensaje);
    }

    // Tabla de gestión

    private void configurarTabla() {

        tabla.getColumns().addAll(

                crearColumna(
                        "Actividad",
                        Actividad::getNombre
                ),

                crearColumna(
                        "Tipo",
                        a -> a.getTipo().toString()
                ),

                crearColumna(
                        "Valor",
                        this::mostrarValor
                ),

                crearColumna(
                        "Nota",
                        this::mostrarNota
                ),

                crearColumnaEstado(),

                crearColumna(
                        "Fecha de entrega",
                        a -> a.getFechaEntrega() == null
                                ? "Sin fecha"
                                : a.getFechaEntrega().toString()
                )
        );

        tabla.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setMinHeight(300);
        tabla.setPrefHeight(350);
        tabla.setFixedCellSize(38);

        tabla.setPlaceholder(
                new Label("No hay actividades registradas.")
        );

        tabla.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    seleccionada = actual;

                    if (actual != null) {

                        nombre.setText(actual.getNombre());
                        descripcion.setText(actual.getDescripcion());

                        tipo.setValue(actual.getTipo());
                        estado.setValue(actual.getEstado());

                        fecha.setValue(actual.getFechaEntrega());

                        puntosMaximos.setText(
                                actual.getPuntosMaximos() == null
                                        ? ""
                                        : actual.getPuntosMaximos().toString()
                        );

                        nota.setText(
                                actual.getPuntosObtenidos() == null
                                        ? ""
                                        : actual.getPuntosObtenidos().toString()
                        );
                    }
                });
    }

    private String mostrarValor(Actividad actividad) {

        return actividad.getPuntosMaximos() == null
                ? "Sin definir"
                : actividad.getPuntosMaximos().toString();
    }

    private String mostrarNota(Actividad actividad) {

        if (actividad.isNoEntregada()) {
            return "0.0";
        }

        return actividad.getPuntosObtenidos() == null
                ? "Sin calificar"
                : actividad.getPuntosObtenidos().toString();
    }

    private TableColumn<Actividad, String> crearColumna(
            String titulo,
            Function<Actividad, String> funcion) {

        TableColumn<Actividad, String> columna =
                new TableColumn<>(titulo);

        columna.setCellValueFactory(
                dato -> new SimpleStringProperty(
                        funcion.apply(dato.getValue())
                )
        );

        return columna;
    }

    // Colores de los estados

    private TableColumn<Actividad, String> crearColumnaEstado() {

        TableColumn<Actividad, String> columna =
                crearColumna("Estado", this::estadoVisible);

        columna.setMinWidth(150);

        columna.setCellFactory(col -> new TableCell<>() {

            @Override
            protected void updateItem(
                    String texto,
                    boolean vacio) {

                super.updateItem(texto, vacio);

                setText(null);
                setGraphic(null);
                setStyle("");

                if (vacio || texto == null) {
                    return;
                }

                Label etiqueta = new Label(texto);

                String fondo;
                String color;

                switch (texto) {

                    case "Pendiente" -> {

                        fondo = "#fef3c7";
                        color = "#92400e";
                    }

                    case "Entregada" -> {

                        fondo = "#dbeafe";
                        color = "#1d4ed8";
                    }

                    case "Calificada" -> {

                        fondo = "#dcfce7";
                        color = "#166534";
                    }

                    case "No entregada" -> {

                        fondo = "#fee2e2";
                        color = "#b91c1c";
                    }

                    case "Entrega tardía",
                         "Calificada (tardía)",
                         "Pendiente (vencida)" -> {

                        fondo = "#ffedd5";
                        color = "#c2410c";
                    }

                    default -> {

                        fondo = "#e2e8f0";
                        color = "#334155";
                    }
                }

                etiqueta.setStyle(
                        "-fx-background-color: " + fondo + ";"
                                + "-fx-text-fill: " + color + ";"
                                + "-fx-background-radius: 6;"
                                + "-fx-padding: 4 8;"
                                + "-fx-font-weight: bold;"
                );

                setGraphic(etiqueta);
            }
        });

        return columna;
    }

    // Resumen general

    private ScrollPane crearResumen() {

        Label titulo = new Label(
                "Resumen general de actividades"
        );

        titulo.getStyleClass().add("page-title");

        Label descripcionResumen = new Label(
                "Consulta tus actividades, calificaciones "
                        + "y cumplimiento de entregas."
        );

        descripcionResumen.getStyleClass().add(
                "page-subtitle"
        );

        filtroAsignatura.getItems().add("Todas");
        filtroAsignatura.setValue("Todas");

        filtroCorte.getItems().addAll(
                "Todos",
                "Corte 1",
                "Corte 2",
                "Corte 3"
        );

        filtroCorte.setValue("Todos");

        filtroEstado.getItems().addAll(
                "Todos",
                "Pendiente",
                "Entregada",
                "Calificada",
                "No entregada",
                "Entrega tardía",
                "Vencida"
        );

        filtroEstado.setValue("Todos");

        buscador.setPromptText(
                "Buscar actividad por nombre..."
        );

        buscador.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(buscador, Priority.ALWAYS);

        Button actualizar = new Button("Actualizar");

        actualizar.setOnAction(e -> cargarResumen());

        Button limpiarFiltros = new Button(
                "Limpiar filtros"
        );

        limpiarFiltros.setOnAction(e -> {

            filtroAsignatura.setValue("Todas");
            filtroCorte.setValue("Todos");
            filtroEstado.setValue("Todos");

            buscador.clear();

            aplicarFiltros();
        });

        VBox campoAsignatura = crearCampo(
                "Asignatura",
                filtroAsignatura
        );

        VBox campoCorte = crearCampo(
                "Corte",
                filtroCorte
        );

        VBox campoEstado = crearCampo(
                "Estado",
                filtroEstado
        );

        HBox.setHgrow(campoAsignatura, Priority.ALWAYS);
        HBox.setHgrow(campoCorte, Priority.ALWAYS);
        HBox.setHgrow(campoEstado, Priority.ALWAYS);

        HBox filtros = new HBox(
                15,
                campoAsignatura,
                campoCorte,
                campoEstado
        );

        HBox busqueda = new HBox(
                10,
                buscador,
                actualizar,
                limpiarFiltros
        );

        VBox panelFiltros = new VBox(
                15,
                filtros,
                busqueda
        );

        panelFiltros.setPadding(new Insets(20));

        panelFiltros.getStyleClass().add(
                "dashboard-panel"
        );

        GridPane indicadores = new GridPane();

        indicadores.setHgap(15);
        indicadores.setVgap(15);

        for (int i = 0; i < 3; i++) {

            ColumnConstraints columna =
                    new ColumnConstraints();

            columna.setPercentWidth(100.0 / 3);
            columna.setHgrow(Priority.ALWAYS);

            indicadores.getColumnConstraints().add(columna);
        }

        indicadores.add(
                crearTarjeta(
                        "Total actividades",
                        totalActividades
                ),
                0, 0
        );

        indicadores.add(
                crearTarjeta(
                        "Pendientes",
                        totalPendientes
                ),
                1, 0
        );

        indicadores.add(
                crearTarjeta(
                        "Entregadas sin calificar",
                        totalEntregadas
                ),
                2, 0
        );

        indicadores.add(
                crearTarjeta(
                        "Calificadas",
                        totalCalificadas
                ),
                0, 1
        );

        indicadores.add(
                crearTarjeta(
                        "No entregadas",
                        totalNoEntregadas
                ),
                1, 1
        );

        indicadores.add(
                crearTarjeta(
                        "Entregas tardías",
                        totalTardias
                ),
                2, 1
        );

        Label aclaracion = new Label(
                "Las entregas tardías incluyen actividades "
                        + "calificadas y sin calificar."
        );

        aclaracion.setWrapText(true);

        aclaracion.getStyleClass().add(
                "page-subtitle"
        );

        configurarTablaResumen();

        filtroAsignatura.valueProperty().addListener(
                (obs, anterior, actual) -> aplicarFiltros()
        );

        filtroCorte.valueProperty().addListener(
                (obs, anterior, actual) -> aplicarFiltros()
        );

        filtroEstado.valueProperty().addListener(
                (obs, anterior, actual) -> aplicarFiltros()
        );

        buscador.textProperty().addListener(
                (obs, anterior, actual) -> aplicarFiltros()
        );

        VBox resumen = new VBox(
                20,
                titulo,
                descripcionResumen,
                indicadores,
                aclaracion,
                panelFiltros,
                tablaResumen
        );

        resumen.setPadding(new Insets(15));

        VBox.setVgrow(
                tablaResumen,
                Priority.ALWAYS
        );

        ScrollPane scroll = new ScrollPane(resumen);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        return scroll;
    }

    private VBox crearTarjeta(
            String titulo,
            Label valor) {

        valor.getStyleClass().add("indicator-value");

        Label etiqueta = new Label(titulo);
        etiqueta.setWrapText(true);

        VBox tarjeta = new VBox(
                10,
                etiqueta,
                valor
        );

        tarjeta.setPadding(new Insets(20));
        tarjeta.setMaxWidth(Double.MAX_VALUE);

        tarjeta.getStyleClass().add("indicator-card");

        HBox.setHgrow(tarjeta, Priority.ALWAYS);

        return tarjeta;
    }

    // Tabla del resumen general

    private void configurarTablaResumen() {

        tablaResumen.getColumns().addAll(

                crearColumna(
                        "Asignatura",
                        a -> a.getCorte()
                                .getAsignatura()
                                .getNombre()
                ),

                crearColumna(
                        "Corte",
                        a -> "Corte "
                                + a.getCorte().getNumero()
                ),

                crearColumna(
                        "Actividad",
                        Actividad::getNombre
                ),

                crearColumna(
                        "Tipo",
                        a -> a.getTipo().toString()
                ),

                crearColumna(
                        "Valor",
                        this::mostrarValor
                ),

                crearColumna(
                        "Nota",
                        this::mostrarNota
                ),

                crearColumnaEstado(),

                crearColumna(
                        "Fecha",
                        a -> a.getFechaEntrega() == null
                                ? "Sin fecha"
                                : a.getFechaEntrega().toString()
                )
        );

        tablaResumen.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tablaResumen.setMinHeight(350);
        tablaResumen.setPrefHeight(450);
        tablaResumen.setFixedCellSize(38);

        tablaResumen.setPlaceholder(
                new Label(
                        "No se encontraron actividades."
                )
        );
    }

    // Cargar resumen

    private void cargarResumen() {

        try {

            todasActividades =
                    actividadDao.listarTodas(usuarioId);

            String anterior =
                    filtroAsignatura.getValue();

            List<String> nombres = new ArrayList<>();

            nombres.add("Todas");

            asignaturaDao.listar(usuarioId)
                    .stream()
                    .map(Asignatura::getNombre)
                    .distinct()
                    .sorted()
                    .forEach(nombres::add);

            filtroAsignatura.getItems().setAll(nombres);

            filtroAsignatura.setValue(
                    nombres.contains(anterior)
                            ? anterior
                            : "Todas"
            );

            aplicarFiltros();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Filtrar por estado

    private boolean coincideEstado(
            Actividad actividad,
            String filtro) {

        if (filtro == null || filtro.equals("Todos")) {

            return true;
        }

        if (filtro.equals("Entrega tardía")) {

            return actividad.isEntregaTardia();
        }

        if (filtro.equals("Vencida")) {

            return actividad.isVencida()
                    && !actividad.getCorte().isCerrado();
        }

        return nombreEstado(
                actividad.getEstado()
        ).equals(filtro);
    }

    // Aplicar filtros

    private void aplicarFiltros() {

        String asignaturaSeleccionada =
                filtroAsignatura.getValue();

        String corteSeleccionado =
                filtroCorte.getValue();

        String estadoSeleccionado =
                filtroEstado.getValue();

        String texto = buscador.getText() == null
                ? ""
                : buscador.getText().trim().toLowerCase();

        List<Actividad> filtradas = todasActividades
                .stream()

                .filter(a ->

                        asignaturaSeleccionada == null

                                || asignaturaSeleccionada.equals("Todas")

                                || Objects.equals(
                                a.getCorte()
                                        .getAsignatura()
                                        .getNombre(),
                                asignaturaSeleccionada
                        )
                )

                .filter(a ->

                        corteSeleccionado == null

                                || corteSeleccionado.equals("Todos")

                                || corteSeleccionado.equals(
                                "Corte " + a.getCorte().getNumero()
                        )
                )

                .filter(a ->
                        coincideEstado(a, estadoSeleccionado)
                )

                .filter(a ->

                        texto.isEmpty()

                                || a.getNombre()
                                .toLowerCase()
                                .contains(texto)
                )

                .toList();

        tablaResumen.getItems().setAll(filtradas);

        actualizarIndicadores(filtradas);
    }

    // Actualizar indicadores del resumen

    private void actualizarIndicadores(
            List<Actividad> actividades) {

        totalActividades.setText(
                String.valueOf(actividades.size())
        );

        totalPendientes.setText(
                String.valueOf(
                        actividades.stream()
                                .filter(a ->
                                        a.getEstado()
                                                == Actividad.Estado.PENDIENTE
                                )
                                .count()
                )
        );

        totalEntregadas.setText(
                String.valueOf(
                        actividades.stream()
                                .filter(a ->
                                        a.getEstado()
                                                == Actividad.Estado.ENTREGADA

                                                || a.getEstado()
                                                == Actividad.Estado.ENTREGA_TARDIA
                                )
                                .count()
                )
        );

        totalCalificadas.setText(
                String.valueOf(
                        actividades.stream()
                                .filter(a ->
                                        a.getEstado()
                                                == Actividad.Estado.CALIFICADA
                                )
                                .count()
                )
        );

        totalNoEntregadas.setText(
                String.valueOf(
                        actividades.stream()
                                .filter(Actividad::isNoEntregada)
                                .count()
                )
        );

        totalTardias.setText(
                String.valueOf(
                        actividades.stream()
                                .filter(Actividad::isEntregaTardia)
                                .count()
                )
        );
    }

    // Cargar asignaturas

    private void cargarAsignaturas() {

        try {

            asignatura.getItems().setAll(
                    asignaturaDao.listar(usuarioId)
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Cargar actividades

    private void cargarActividades() {

        tabla.getItems().clear();

        if (corte.getValue() == null) {

            total.setText("");

            return;
        }

        try {

            Long corteId = corte.getValue().getId();

            List<Actividad> actividades =
                    actividadDao.listar(
                            corteId,
                            usuarioId
                    );

            tabla.getItems().setAll(actividades);

            double acumulado = corteDao.calcularPuntos(
                    corteId,
                    usuarioId
            );

            double registrados = actividades.stream()

                    .filter(a -> a.getPuntosMaximos() != null)

                    .mapToDouble(Actividad::getPuntosMaximos)

                    .sum();

            double perdidos = actividades.stream()

                    .filter(Actividad::isNoEntregada)

                    .filter(a -> a.getPuntosMaximos() != null)

                    .mapToDouble(Actividad::getPuntosMaximos)

                    .sum();

            total.setText(
                    String.format(
                            "Puntos acumulados: %.2f / 100"
                                    + " | Valor registrado: %.2f / 100"
                                    + " | Puntos perdidos por no entregar: %.2f",
                            acumulado,
                            registrados,
                            perdidos
                    )
            );

            total.setWrapText(true);

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Registrar actividad

    private void registrar() {

        try {

            validarFormulario();

            actividadDao.registrar(
                    usuarioId,
                    corte.getValue().getId(),
                    nombre.getText(),
                    descripcion.getText(),
                    tipo.getValue(),
                    convertirNumero(puntosMaximos.getText()),
                    fecha.getValue()
            );

            cargarActividades();
            limpiar();

            mostrarMensaje(
                    "Actividad registrada correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Actualizar actividad

    private void actualizar() {

        try {

            validarSeleccion();
            validarFormulario();

            actividadDao.actualizar(
                    seleccionada.getId(),
                    usuarioId,
                    nombre.getText(),
                    descripcion.getText(),
                    tipo.getValue(),
                    convertirNumero(puntosMaximos.getText()),
                    fecha.getValue()
            );

            cargarActividades();
            limpiar();

            mostrarMensaje(
                    "Actividad actualizada correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Guardar calificación

    private void calificar() {

        try {

            validarSeleccion();

            if (seleccionada.isNoEntregada()) {

                throw new IllegalArgumentException(
                        "Esta actividad está marcada como no entregada. "
                                + "Cambia su estado antes de calificarla."
                );
            }

            Double calificacion =
                    convertirNumero(nota.getText());

            if (calificacion == null) {

                throw new IllegalArgumentException(
                        "Introduce una calificación."
                );
            }

            if (seleccionada.getPuntosMaximos() == null) {

                throw new IllegalArgumentException(
                        "Primero debes definir los puntos máximos "
                                + "y guardar los cambios."
                );
            }

            if (calificacion < 0
                    || calificacion > seleccionada.getPuntosMaximos()) {

                throw new IllegalArgumentException(
                        "La calificación debe estar entre 0 y "
                                + seleccionada.getPuntosMaximos() + "."
                );
            }

            actividadDao.calificar(
                    seleccionada.getId(),
                    usuarioId,
                    calificacion
            );

            cargarActividades();
            limpiar();

            mostrarMensaje(
                    "Calificación guardada correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Cambiar estado

    private void cambiarEstado() {

        try {

            validarSeleccion();

            Actividad.Estado nuevoEstado = estado.getValue();

            if (nuevoEstado == null) {

                throw new IllegalArgumentException(
                        "Selecciona un estado."
                );
            }

            if (nuevoEstado == seleccionada.getEstado()) {

                mostrarMensaje(
                        "La actividad ya tiene ese estado."
                );

                return;
            }

            if (nuevoEstado == Actividad.Estado.CALIFICADA) {

                throw new IllegalArgumentException(
                        "Introduce los puntos obtenidos y presiona "
                                + "Guardar calificación."
                );
            }

            if (nuevoEstado == Actividad.Estado.NO_ENTREGADA) {

                String mensaje =
                        "¿Estás seguro de marcar esta actividad "
                                + "como no entregada?\n\n"
                                + "La actividad tendrá cero puntos.";

                if (seleccionada.getPuntosMaximos() != null) {

                    mensaje += "\nPuntos que perderás: "
                            + seleccionada.getPuntosMaximos();
                }

                if (seleccionada.getPuntosObtenidos() != null) {

                    mensaje += "\nLa calificación anterior "
                            + "será reemplazada.";
                }

                if (!confirmar(mensaje)) {

                    estado.setValue(
                            seleccionada.getEstado()
                    );

                    return;
                }

            } else if (
                    seleccionada.getPuntosObtenidos() != null
                            && !seleccionada.isNoEntregada()) {

                if (!confirmar(
                        "Cambiar el estado puede eliminar "
                                + "la calificación actual.\n\n"
                                + "¿Deseas continuar?"
                )) {

                    estado.setValue(
                            seleccionada.getEstado()
                    );

                    return;
                }

            } else if (
                    nuevoEstado == Actividad.Estado.ENTREGA_TARDIA) {

                if (!confirmar(
                        "¿Confirmas que esta actividad "
                                + "fue entregada fuera del plazo?"
                )) {

                    estado.setValue(
                            seleccionada.getEstado()
                    );

                    return;
                }
            }

            actividadDao.cambiarEstado(
                    seleccionada.getId(),
                    usuarioId,
                    nuevoEstado
            );

            cargarActividades();
            limpiar();

            mostrarMensaje(
                    "Estado actualizado correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Eliminar actividad

    private void eliminar() {

        try {

            validarSeleccion();

            if (!confirmar(
                    "¿Deseas eliminar esta actividad "
                            + "y su calificación?"
            )) {

                return;
            }

            actividadDao.eliminar(
                    seleccionada.getId(),
                    usuarioId
            );

            cargarActividades();
            limpiar();

            mostrarMensaje(
                    "Actividad eliminada correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Validar formulario

    private void validarFormulario() {

        if (asignatura.getValue() == null) {

            throw new IllegalArgumentException(
                    "Selecciona una asignatura."
            );
        }

        if (corte.getValue() == null) {

            throw new IllegalArgumentException(
                    "Selecciona un corte."
            );
        }

        if (corte.getValue().isCerrado()) {

            throw new IllegalArgumentException(
                    "El corte está cerrado."
            );
        }

        if (nombre.getText().isBlank()) {

            throw new IllegalArgumentException(
                    "Introduce el nombre de la actividad."
            );
        }

        if (tipo.getValue() == null) {

            throw new IllegalArgumentException(
                    "Selecciona el tipo de actividad."
            );
        }
    }

    private void validarSeleccion() {

        if (seleccionada == null) {

            throw new IllegalArgumentException(
                    "Selecciona una actividad de la tabla."
            );
        }

        if (corte.getValue() != null
                && corte.getValue().isCerrado()) {

            throw new IllegalArgumentException(
                    "El corte está cerrado."
            );
        }
    }

    private Double convertirNumero(String texto) {

        if (texto == null || texto.isBlank()) {

            return null;
        }

        try {

            double valor = Double.parseDouble(
                    texto.trim().replace(",", ".")
            );

            if (!Double.isFinite(valor)) {

                throw new NumberFormatException();
            }

            return valor;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Introduce un número válido."
            );
        }
    }

    // Limpiar formulario

    private void limpiar() {

        tabla.getSelectionModel().clearSelection();

        seleccionada = null;

        nombre.clear();
        descripcion.clear();
        puntosMaximos.clear();
        nota.clear();

        tipo.setValue(null);
        estado.setValue(null);
        fecha.setValue(null);

        informacionEstado.setText(
                "Selecciona una actividad para modificar su estado."
        );
    }

    // Configurar ventanas de mensajes

    private void configurarAlerta(Alert alerta) {

        alerta.setTitle("QualityTrack");
        alerta.setHeaderText(null);

        if (root.getScene() != null
                && root.getScene().getWindow() != null) {

            alerta.initOwner(
                    root.getScene().getWindow()
            );
        }

        DialogPane panel = alerta.getDialogPane();

        panel.setMinHeight(Region.USE_PREF_SIZE);

        if (TemaUtil.esOscuro()) {

            panel.setStyle(
                    "-fx-background-color: #1e293b;"
            );

            panel.lookupAll(".label").forEach(nodo -> {

                nodo.setStyle(
                        "-fx-text-fill: #e2e8f0;"
                );
            });

            for (ButtonType tipoBoton
                    : panel.getButtonTypes()) {

                if (panel.lookupButton(tipoBoton) != null) {

                    panel.lookupButton(tipoBoton).setStyle(
                            "-fx-background-color: #334155;"
                                    + "-fx-text-fill: white;"
                                    + "-fx-background-radius: 6;"
                    );
                }
            }
        }
    }

    // Mensaje de confirmación

    private boolean confirmar(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION,
                mensaje,
                ButtonType.YES,
                ButtonType.NO
        );

        configurarAlerta(alerta);

        Button aceptar = (Button) alerta
                .getDialogPane()
                .lookupButton(ButtonType.YES);

        Button cancelar = (Button) alerta
                .getDialogPane()
                .lookupButton(ButtonType.NO);

        aceptar.setText("Sí");
        cancelar.setText("No");

        aceptar.setDefaultButton(false);
        cancelar.setDefaultButton(true);

        return alerta.showAndWait()
                .orElse(ButtonType.NO)
                == ButtonType.YES;
    }

    // Mensaje informativo

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.setContentText(mensaje);

        configurarAlerta(alerta);

        alerta.showAndWait();
    }

    // Mensaje de error

    private void mostrarError(Exception e) {

        e.printStackTrace();

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setContentText(
                e instanceof IllegalArgumentException

                        ? e.getMessage()

                        : "No se pudo completar la operación. "
                        + "Revisa la terminal."
        );

        configurarAlerta(alerta);

        alerta.showAndWait();
    }

    public VBox getRoot() {

        return root;
    }
}