package com.example.demo.view;

import com.example.demo.dao.AsignaturaDao;
import com.example.demo.model.Asignatura;
import com.example.demo.model.Usuario;
import com.example.demo.util.PlanEstudios;
import com.example.demo.util.TemaUtil;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class AsignaturasView {

    private final VBox root = new VBox(20);

    private final AsignaturaDao dao = new AsignaturaDao();

    private final Long usuarioId;

    private final String carreraActual;

    private final TableView<Asignatura> tabla =
            new TableView<>();

    private final ComboBox<Integer> semestre =
            new ComboBox<>();

    private final ComboBox<String> asignatura =
            new ComboBox<>();

    private final TextField nombreManual = new TextField();
    private final TextField docente = new TextField();
    private final TextField periodo = new TextField();

    private final Label informacionPensum = new Label();

    private static final String OTRA = "Otra asignatura";

    private Asignatura seleccionada;

    // Constructor con usuario

    public AsignaturasView(Usuario usuario) {

        this(usuario.getId(), usuario.getCarrera());
    }

    // Constructor compatible con el dashboard anterior

    public AsignaturasView(Long usuarioId) {

        this(usuarioId, null);
    }

    // Constructor principal

    public AsignaturasView(
            Long usuarioId,
            String carreraActual
    ) {

        this.usuarioId = usuarioId;
        this.carreraActual = carreraActual;

        root.setPadding(new Insets(25));

        root.getStyleClass().add("academic-module");

        Label titulo = new Label("Mis asignaturas");

        titulo.getStyleClass().add("page-title");

        Label descripcion = new Label(
                "Selecciona tu semestre y registra las "
                        + "asignaturas de tu plan de estudios."
        );

        descripcion.setWrapText(true);

        descripcion.getStyleClass().add("page-subtitle");

        configurarSelectores();

        docente.setPromptText("Nombre del docente");

        periodo.setPromptText("Ej. II semestre 2026");

        VBox formulario = new VBox(
                10,
                new Label("Semestre"),
                semestre,
                new Label("Nombre de la asignatura"),
                asignatura,
                nombreManual,
                informacionPensum,
                new Label("Docente"),
                docente,
                new Label("Periodo académico"),
                periodo
        );

        formulario.setPadding(new Insets(20));

        formulario.getStyleClass().add("dashboard-panel");

        Button registrar = new Button(
                "Registrar asignatura"
        );

        Button actualizar = new Button(
                "Guardar cambios"
        );

        Button eliminar = new Button(
                "Eliminar asignatura"
        );

        Button limpiar = new Button("Limpiar");

        registrar.getStyleClass().add("primary-button");

        actualizar.getStyleClass().add("secondary-button");

        eliminar.getStyleClass().add("secondary-button");

        limpiar.getStyleClass().add("secondary-button");

        registrar.setOnAction(e -> registrar());

        actualizar.setOnAction(e -> actualizar());

        eliminar.setOnAction(e -> eliminar());

        limpiar.setOnAction(e -> limpiar());

        FlowPane botones = new FlowPane(
                10,
                10,
                registrar,
                actualizar,
                eliminar,
                limpiar
        );

        botones.setAlignment(Pos.CENTER_LEFT);

        formulario.getChildren().add(botones);

        configurarTabla();

        Label tituloTabla = new Label(
                "Asignaturas registradas"
        );

        tituloTabla.getStyleClass().add("panel-title");

        root.getChildren().addAll(
                titulo,
                descripcion,
                crearPanelCarrera(),
                formulario,
                tituloTabla,
                tabla
        );

        VBox.setVgrow(tabla, Priority.ALWAYS);

        cargarDatos();
    }

    // Información de la carrera actual

    private VBox crearPanelCarrera() {

        Label titulo = new Label("Mi plan de estudios");

        titulo.getStyleClass().add("panel-title");

        String nombreCarrera =
                carreraActual == null
                        || carreraActual.isBlank()
                        ? "Sin carrera seleccionada"
                        : carreraActual;

        Label carrera = new Label(nombreCarrera);

        carrera.getStyleClass().add("indicator-value");

        carrera.setWrapText(true);

        Label informacion = new Label();

        informacion.setWrapText(true);

        informacion.getStyleClass().add("page-subtitle");

        if (carreraActual != null
                && PlanEstudios.tienePensum(carreraActual)) {

            int cantidadSemestres = PlanEstudios
                    .obtenerSemestres(carreraActual)
                    .size();

            int cantidadAsignaturas = PlanEstudios
                    .contarAsignaturas(carreraActual);

            informacion.setText(
                    cantidadSemestres
                            + " semestres · "
                            + cantidadAsignaturas
                            + " asignaturas disponibles en el pensum."
            );

        } else {

            informacion.setText(
                    "Selecciona una carrera disponible desde "
                            + "Mi perfil para cargar su plan de estudios."
            );
        }

        Label aviso = new Label(
                "Puedes registrar asignaturas manualmente. "
                        + "Las asignaturas registradas anteriormente "
                        + "se conservarán aunque cambies de carrera."
        );

        aviso.setWrapText(true);

        aviso.getStyleClass().add("page-subtitle");

        VBox panel = new VBox(
                10,
                titulo,
                carrera,
                informacion,
                aviso
        );

        panel.setPadding(new Insets(20));

        panel.getStyleClass().add("dashboard-panel");

        return panel;
    }

    // Selectores de semestre y asignatura

    private void configurarSelectores() {

        for (int i = 1; i <= 10; i++) {

            semestre.getItems().add(i);
        }

        semestre.setPromptText(
                "Selecciona tu semestre"
        );

        semestre.setMaxWidth(Double.MAX_VALUE);

        asignatura.setPromptText(
                "Selecciona una asignatura"
        );

        asignatura.setMaxWidth(Double.MAX_VALUE);

        asignatura.setDisable(true);

        nombreManual.setPromptText(
                "Escribe el nombre de la asignatura"
        );

        nombreManual.setVisible(false);

        nombreManual.setManaged(false);

        informacionPensum.setWrapText(true);

        informacionPensum.getStyleClass().add(
                "page-subtitle"
        );

        informacionPensum.setText(
                "Selecciona un semestre para consultar "
                        + "las asignaturas disponibles."
        );

        semestre.valueProperty().addListener(
                (obs, anterior, actual) ->
                        cargarAsignaturasPensum(actual)
        );

        asignatura.valueProperty().addListener(
                (obs, anterior, actual) -> {

                    boolean manual = OTRA.equals(actual);

                    nombreManual.setVisible(manual);

                    nombreManual.setManaged(manual);

                    if (!manual) {

                        nombreManual.clear();
                    }
                }
        );
    }

    // Cargar asignaturas según carrera y semestre

    private void cargarAsignaturasPensum(
            Integer semestreSeleccionado
    ) {

        asignatura.getItems().clear();

        asignatura.setValue(null);

        nombreManual.clear();

        nombreManual.setVisible(false);

        nombreManual.setManaged(false);

        if (semestreSeleccionado == null) {

            asignatura.setDisable(true);

            informacionPensum.setText(
                    "Selecciona un semestre para consultar "
                            + "las asignaturas disponibles."
            );

            return;
        }

        List<String> disponibles = List.of();

        if (carreraActual != null
                && PlanEstudios.tienePensum(carreraActual)) {

            disponibles = PlanEstudios.obtenerAsignaturas(
                    carreraActual,
                    semestreSeleccionado
            );
        }

        asignatura.getItems().addAll(disponibles);

        asignatura.getItems().add(OTRA);

        asignatura.setDisable(false);

        if (disponibles.isEmpty()) {

            informacionPensum.setText(
                    "No hay asignaturas disponibles en el "
                            + "catálogo para esta selección. "
                            + "Puedes registrarlas manualmente."
            );

        } else {

            informacionPensum.setText(
                    disponibles.size()
                            + " asignaturas disponibles para el "
                            + "semestre "
                            + semestreSeleccionado
                            + " de "
                            + carreraActual
                            + "."
            );
        }
    }

    // Obtener el nombre de la asignatura

    private String obtenerNombre() {

        if (semestre.getValue() == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar un semestre."
            );
        }

        if (asignatura.getValue() == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una asignatura."
            );
        }

        String nombre = OTRA.equals(asignatura.getValue())
                ? nombreManual.getText()
                : asignatura.getValue();

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la asignatura es obligatorio."
            );
        }

        return nombre.trim();
    }

    // Tabla de asignaturas

    private void configurarTabla() {

        TableColumn<Asignatura, String> colSemestre =
                new TableColumn<>("Semestre");

        colSemestre.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getSemestre() == null
                                ? "Sin asignar"
                                : String.valueOf(
                                dato.getValue().getSemestre()
                        )
                )
        );

        TableColumn<Asignatura, String> colNombre =
                new TableColumn<>("Asignatura");

        colNombre.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getNombre()
                )
        );

        TableColumn<Asignatura, String> colDocente =
                new TableColumn<>("Docente");

        colDocente.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getDocente()
                )
        );

        TableColumn<Asignatura, String> colPeriodo =
                new TableColumn<>("Periodo");

        colPeriodo.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getPeriodo()
                )
        );

        TableColumn<Asignatura, String> colEstado =
                new TableColumn<>("Estado");

        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().isActiva()
                                ? "Activa"
                                : "Inactiva"
                )
        );

        colSemestre.setPrefWidth(100);

        colNombre.setPrefWidth(320);

        colDocente.setPrefWidth(220);

        colPeriodo.setPrefWidth(180);

        colEstado.setPrefWidth(100);

        tabla.getColumns().addAll(
                colSemestre,
                colNombre,
                colDocente,
                colPeriodo,
                colEstado
        );

        tabla.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setPlaceholder(
                new Label(
                        "Todavía no tienes asignaturas registradas."
                )
        );

        tabla.setPrefHeight(350);

        tabla.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    seleccionada = actual;

                    if (actual != null) {

                        cargarAsignaturaSeleccionada(actual);
                    }
                });
    }

    // Cargar una asignatura existente

    private void cargarAsignaturaSeleccionada(
            Asignatura actual
    ) {

        semestre.setValue(actual.getSemestre());

        cargarAsignaturasPensum(actual.getSemestre());

        if (actual.getSemestre() != null) {

            if (asignatura.getItems().contains(
                    actual.getNombre()
            )) {

                asignatura.setValue(
                        actual.getNombre()
                );

            } else {

                asignatura.setValue(OTRA);

                nombreManual.setText(
                        actual.getNombre()
                );
            }

        } else {

            asignatura.setDisable(false);

            asignatura.getItems().setAll(OTRA);

            asignatura.setValue(OTRA);

            nombreManual.setText(
                    actual.getNombre()
            );
        }

        docente.setText(actual.getDocente());

        periodo.setText(actual.getPeriodo());
    }

    // Consultar asignaturas del usuario

    private void cargarDatos() {

        try {

            tabla.getItems().setAll(
                    dao.listar(usuarioId)
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Registrar asignatura

    private void registrar() {

        try {

            dao.registrar(
                    usuarioId,
                    obtenerNombre(),
                    docente.getText(),
                    periodo.getText(),
                    semestre.getValue()
            );

            cargarDatos();

            limpiar();

            mostrarMensaje(
                    "Asignatura registrada",
                    "Se creó la asignatura y sus tres cortes."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Actualizar asignatura

    private void actualizar() {

        if (seleccionada == null) {

            mostrarMensaje(
                    "Selecciona una asignatura",
                    "Debes seleccionar una asignatura de la tabla."
            );

            return;
        }

        try {

            dao.actualizar(
                    seleccionada.getId(),
                    usuarioId,
                    obtenerNombre(),
                    docente.getText(),
                    periodo.getText(),
                    semestre.getValue()
            );

            cargarDatos();

            limpiar();

            mostrarMensaje(
                    "Cambios guardados",
                    "La asignatura fue actualizada correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Eliminar asignatura

    private void eliminar() {

        if (seleccionada == null) {

            mostrarMensaje(
                    "Selecciona una asignatura",
                    "Debes seleccionar una asignatura de la tabla."
            );

            return;
        }

        Long id = seleccionada.getId();

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Eliminar asignatura");

        confirmacion.setHeaderText(
                "¿Deseas eliminar esta asignatura?"
        );

        confirmacion.setContentText(
                "Asignatura: "
                        + seleccionada.getNombre()
                        + "\n\n"
                        + "Se ocultará de tus asignaturas activas, "
                        + "pero conservará su historial académico."
        );

        ButtonType aceptar = new ButtonType(
                "Eliminar",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelar = new ButtonType(
                "Cancelar",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        confirmacion.getButtonTypes().setAll(
                aceptar,
                cancelar
        );

        configurarAlerta(confirmacion);

        Button botonAceptar = (Button) confirmacion
                .getDialogPane()
                .lookupButton(aceptar);

        Button botonCancelar = (Button) confirmacion
                .getDialogPane()
                .lookupButton(cancelar);

        botonAceptar.setDefaultButton(false);

        botonCancelar.setDefaultButton(true);

        if (confirmacion.showAndWait()
                .orElse(cancelar) != aceptar) {

            return;
        }

        try {

            dao.eliminar(id, usuarioId);

            cargarDatos();

            limpiar();

            mostrarMensaje(
                    "Asignatura eliminada",
                    "La asignatura fue desactivada correctamente."
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // Limpiar formulario

    private void limpiar() {

        tabla.getSelectionModel().clearSelection();

        seleccionada = null;

        asignatura.setValue(null);

        nombreManual.clear();

        docente.clear();

        // Conservamos el semestre y periodo académico
        // para registrar varias asignaturas consecutivamente.
    }

    // Mostrar mensajes

    private void mostrarMensaje(
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.setTitle("QualityTrack");

        alerta.setHeaderText(titulo);

        alerta.setContentText(mensaje);

        configurarAlerta(alerta);

        alerta.showAndWait();
    }

    // Mostrar errores

    private void mostrarError(Exception e) {

        e.printStackTrace();

        Alert alerta = new Alert(
                Alert.AlertType.ERROR
        );

        alerta.setTitle("QualityTrack");

        alerta.setHeaderText("Ha ocurrido un error");

        alerta.setContentText(
                e instanceof IllegalArgumentException
                        ? e.getMessage()
                        : "No se pudo completar la operación. "
                        + "Revisa la terminal."
        );

        configurarAlerta(alerta);

        alerta.showAndWait();
    }

    // Aplicar modo oscuro a los diálogos

    private void configurarAlerta(Alert alerta) {

        if (root.getScene() != null) {

            alerta.initOwner(
                    root.getScene().getWindow()
            );
        }

        alerta.getDialogPane().setMinWidth(450);

        if (TemaUtil.esOscuro()) {

            var recurso = getClass().getResource(
                    "/dark.css"
            );

            if (recurso != null) {

                alerta.getDialogPane()
                        .getStylesheets()
                        .add(recurso.toExternalForm());
            }

            alerta.getDialogPane()
                    .getStyleClass()
                    .add("academic-dark-dialog");
        }
    }

    public VBox getRoot() {

        return root;
    }
}