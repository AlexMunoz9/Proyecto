package com.example.demo.view;

import com.example.demo.dao.ActividadDao;
import com.example.demo.dao.AsignaturaDao;
import com.example.demo.dao.CorteDao;

import com.example.demo.model.Actividad;
import com.example.demo.model.Asignatura;
import com.example.demo.model.Corte;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class ActividadesView {

    private final VBox root = new VBox(20);

    private final Long usuarioId;

    private final AsignaturaDao asignaturaDao =
            new AsignaturaDao();

    private final CorteDao corteDao =
            new CorteDao();

    private final ActividadDao actividadDao =
            new ActividadDao();

    // Controles de gestión.

    private final ComboBox<Asignatura> asignatura =
            new ComboBox<>();

    private final ComboBox<Corte> corte =
            new ComboBox<>();

    private final ComboBox<Actividad.Tipo> tipo =
            new ComboBox<>();

    private final ComboBox<Actividad.Estado> estado =
            new ComboBox<>();

    private final TextField nombre = new TextField();

    private final TextField descripcion = new TextField();

    private final TextField puntosMaximos = new TextField();

    private final TextField nota = new TextField();

    private final DatePicker fecha = new DatePicker();

    private final Label total = new Label();

    private final TableView<Actividad> tabla =
            new TableView<>();

    private Actividad seleccionada;

    // Controles del resumen general.

    private final ComboBox<String> filtroAsignatura =
            new ComboBox<>();

    private final ComboBox<String> filtroCorte =
            new ComboBox<>();

    private final ComboBox<String> filtroEstado =
            new ComboBox<>();

    private final TextField buscador = new TextField();

    private final TableView<Actividad> tablaResumen =
            new TableView<>();

    private final Label totalActividades = new Label("0");

    private final Label totalPendientes = new Label("0");

    private final Label totalEntregadas = new Label("0");

    private final Label totalCalificadas = new Label("0");

    private List<Actividad> todasActividades =
            new ArrayList<>();

    public ActividadesView(Long usuarioId) {

        this.usuarioId = usuarioId;

        root.setPadding(new Insets(20));

        Label titulo = new Label("Mis actividades");

        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label(
                "Gestiona tus evaluaciones y consulta "
                        + "tu historial académico."
        );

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

        pestanas.getTabs().addAll(
                gestion,
                resumen
        );

        pestanas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    if (actual == resumen) {
                        cargarResumen();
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

    // ==========================================
    // PESTAÑA DE GESTIÓN
    // ==========================================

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

        formulario.getStyleClass().add(
                "dashboard-panel"
        );

        ColumnConstraints izquierda =
                new ColumnConstraints();

        izquierda.setPercentWidth(50);

        ColumnConstraints derecha =
                new ColumnConstraints();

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
                crearCampo(
                        "Nombre de la actividad",
                        nombre
                ),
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
                crearCampo(
                        "Puntos máximos",
                        puntosMaximos
                ),
                0, 4
        );

        formulario.add(
                crearCampo("Fecha de entrega", fecha),
                1, 4
        );

        Button registrar = new Button(
                "Registrar actividad"
        );

        registrar.setOnAction(e -> registrar());

        Button actualizar = new Button(
                "Guardar cambios"
        );

        actualizar.setOnAction(e -> actualizar());

        Button eliminar = new Button(
                "Eliminar actividad"
        );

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

        actualizarEstado.setOnAction(
                e -> cambiarEstado()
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
                actualizarEstado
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

        // Permite desplazarse por toda la interfaz
        // sin reducir la altura de la tabla.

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

    // ==========================================
    // SELECTORES
    // ==========================================

    private void configurarSelectores() {

        asignatura.setPromptText(
                "Selecciona una asignatura"
        );

        corte.setPromptText("Selecciona un corte");

        tipo.setPromptText("Selecciona el tipo");

        estado.setPromptText("Selecciona el estado");

        tipo.getItems().setAll(
                Actividad.Tipo.values()
        );

        estado.getItems().setAll(
                Actividad.Estado.values()
        );

        asignatura.setMaxWidth(Double.MAX_VALUE);

        corte.setMaxWidth(Double.MAX_VALUE);

        tipo.setMaxWidth(Double.MAX_VALUE);

        estado.setMaxWidth(Double.MAX_VALUE);

        fecha.setMaxWidth(Double.MAX_VALUE);

        corte.setDisable(true);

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

    // ==========================================
    // TABLA DE GESTIÓN
    // ==========================================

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
                        a -> a.getPuntosMaximos() == null
                                ? "Sin definir"
                                : a.getPuntosMaximos().toString()
                ),

                crearColumna(
                        "Nota",
                        a -> a.getPuntosObtenidos() == null
                                ? "Sin calificar"
                                : a.getPuntosObtenidos().toString()
                ),

                crearColumna(
                        "Estado",
                        a -> a.getEstado().toString()
                ),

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

        tabla.setFixedCellSize(35);

        tabla.setPlaceholder(
                new Label(
                        "No hay actividades registradas."
                )
        );

        tabla.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    seleccionada = actual;

                    if (actual != null) {

                        nombre.setText(
                                actual.getNombre()
                        );

                        descripcion.setText(
                                actual.getDescripcion()
                        );

                        tipo.setValue(actual.getTipo());

                        estado.setValue(actual.getEstado());

                        fecha.setValue(
                                actual.getFechaEntrega()
                        );

                        puntosMaximos.setText(
                                actual.getPuntosMaximos() == null
                                        ? ""
                                        : actual.getPuntosMaximos()
                                        .toString()
                        );

                        nota.setText(
                                actual.getPuntosObtenidos() == null
                                        ? ""
                                        : actual.getPuntosObtenidos()
                                        .toString()
                        );
                    }
                });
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

    // ==========================================
    // RESUMEN GENERAL
    // ==========================================

    private ScrollPane crearResumen() {

        Label titulo = new Label(
                "Resumen general de actividades"
        );

        titulo.getStyleClass().add("page-title");

        Label descripcionResumen = new Label(
                "Consulta las actividades de todas tus "
                        + "asignaturas y cortes."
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
                "PENDIENTE",
                "ENTREGADA",
                "CALIFICADA"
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

        HBox.setHgrow(
                campoAsignatura,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                campoCorte,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                campoEstado,
                Priority.ALWAYS
        );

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

        HBox indicadores = new HBox(
                15,

                crearTarjeta(
                        "Total actividades",
                        totalActividades
                ),

                crearTarjeta(
                        "Pendientes",
                        totalPendientes
                ),

                crearTarjeta(
                        "Entregadas",
                        totalEntregadas
                ),

                crearTarjeta(
                        "Calificadas",
                        totalCalificadas
                )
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

        scroll.setFitToHeight(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        return scroll;
    }

    private VBox crearTarjeta(
            String titulo,
            Label valor) {

        valor.getStyleClass().add("indicator-value");

        VBox tarjeta = new VBox(
                10,
                new Label(titulo),
                valor
        );

        tarjeta.setPadding(new Insets(20));

        tarjeta.setMaxWidth(Double.MAX_VALUE);

        tarjeta.getStyleClass().add("indicator-card");

        HBox.setHgrow(tarjeta, Priority.ALWAYS);

        return tarjeta;
    }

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
                        a -> a.getPuntosMaximos() == null
                                ? "Sin definir"
                                : a.getPuntosMaximos().toString()
                ),

                crearColumna(
                        "Nota",
                        a -> a.getPuntosObtenidos() == null
                                ? "Sin calificar"
                                : a.getPuntosObtenidos().toString()
                ),

                crearColumna(
                        "Estado",
                        a -> a.getEstado().toString()
                ),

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

        tablaResumen.setFixedCellSize(35);

        tablaResumen.setPlaceholder(
                new Label(
                        "No se encontraron actividades."
                )
        );
    }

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

                        estadoSeleccionado == null

                                || estadoSeleccionado.equals("Todos")

                                || a.getEstado()
                                .toString()
                                .equals(estadoSeleccionado)
                )

                .filter(a ->

                        texto.isEmpty()

                                || a.getNombre()
                                .toLowerCase()
                                .contains(texto)
                )

                .toList();

        tablaResumen.getItems().setAll(filtradas);

        totalActividades.setText(
                String.valueOf(filtradas.size())
        );

        totalPendientes.setText(
                String.valueOf(
                        filtradas.stream()
                                .filter(a ->
                                        a.getEstado()
                                                == Actividad.Estado.PENDIENTE
                                )
                                .count()
                )
        );

        totalEntregadas.setText(
                String.valueOf(
                        filtradas.stream()
                                .filter(a ->
                                        a.getEstado()
                                                == Actividad.Estado.ENTREGADA
                                )
                                .count()
                )
        );

        totalCalificadas.setText(
                String.valueOf(
                        filtradas.stream()
                                .filter(a ->
                                        a.getEstado()
                                                == Actividad.Estado.CALIFICADA
                                )
                                .count()
                )
        );
    }

    // ==========================================
    // CARGAR DATOS
    // ==========================================

    private void cargarAsignaturas() {

        try {

            asignatura.getItems().setAll(
                    asignaturaDao.listar(usuarioId)
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    private void cargarActividades() {

        tabla.getItems().clear();

        if (corte.getValue() == null) {

            total.setText("");

            return;
        }

        try {

            Long corteId = corte.getValue().getId();

            tabla.getItems().setAll(
                    actividadDao.listar(
                            corteId,
                            usuarioId
                    )
            );

            double acumulado = corteDao.calcularPuntos(
                    corteId,
                    usuarioId
            );

            total.setText(
                    String.format(
                            "Puntos acumulados: %.2f / 100",
                            acumulado
                    )
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // ==========================================
    // REGISTRAR
    // ==========================================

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

    // ==========================================
    // ACTUALIZAR
    // ==========================================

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

    // ==========================================
    // CALIFICAR
    // ==========================================

    private void calificar() {

        try {

            validarSeleccion();

            Double calificacion =
                    convertirNumero(nota.getText());

            if (calificacion == null) {

                throw new IllegalArgumentException(
                        "Introduce una calificación."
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

    // ==========================================
    // CAMBIAR ESTADO
    // ==========================================

    private void cambiarEstado() {

        try {

            validarSeleccion();

            if (estado.getValue() == null) {

                throw new IllegalArgumentException(
                        "Selecciona un estado."
                );
            }

            if (seleccionada.getPuntosObtenidos() != null

                    && estado.getValue()
                    != Actividad.Estado.CALIFICADA) {

                Alert confirmacion = new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Cambiar el estado eliminará "
                                + "la calificación actual.",
                        ButtonType.YES,
                        ButtonType.NO
                );

                if (confirmacion.showAndWait()
                        .orElse(ButtonType.NO)
                        != ButtonType.YES) {

                    return;
                }
            }

            actividadDao.cambiarEstado(
                    seleccionada.getId(),
                    usuarioId,
                    estado.getValue()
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

    // ==========================================
    // ELIMINAR
    // ==========================================

    private void eliminar() {

        try {

            validarSeleccion();

            Alert confirmacion = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "¿Deseas eliminar esta actividad "
                            + "y su calificación?",
                    ButtonType.YES,
                    ButtonType.NO
            );

            if (confirmacion.showAndWait()
                    .orElse(ButtonType.NO)
                    != ButtonType.YES) {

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

    // ==========================================
    // VALIDACIONES
    // ==========================================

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
    }

    // ==========================================
    // MENSAJES
    // ==========================================

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.setTitle("QualityTrack");

        alerta.setHeaderText(null);

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void mostrarError(Exception e) {

        e.printStackTrace();

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setTitle("QualityTrack");

        alerta.setHeaderText(null);

        alerta.setContentText(
                e instanceof IllegalArgumentException

                        ? e.getMessage()

                        : "No se pudo completar la operación. "
                        + "Revisa la terminal."
        );

        alerta.showAndWait();
    }

    public VBox getRoot() {

        return root;
    }
}