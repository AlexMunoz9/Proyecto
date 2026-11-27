package com.example.demo.view;

import com.example.demo.dao.AsignaturaDao;
import com.example.demo.model.Asignatura;
import com.example.demo.util.PlanEstudios;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AsignaturasView {

    private final VBox root = new VBox(20);

    private final AsignaturaDao dao = new AsignaturaDao();

    private final Long usuarioId;

    private final TableView<Asignatura> tabla =
            new TableView<>();

    private final ComboBox<Integer> semestre =
            new ComboBox<>();

    private final ComboBox<String> asignatura =
            new ComboBox<>();

    private final TextField nombreManual = new TextField();
    private final TextField docente = new TextField();
    private final TextField periodo = new TextField();

    private static final String OTRA = "Otra asignatura";

    private Asignatura seleccionada;

    public AsignaturasView(Long usuarioId) {

        this.usuarioId = usuarioId;

        root.setPadding(new Insets(25));

        Label titulo = new Label("Mis asignaturas");
        titulo.getStyleClass().add("page-title");

        Label descripcion = new Label(
                "Selecciona tu semestre y registra tus asignaturas."
        );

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
                new Label("Docente"),
                docente,
                new Label("Periodo académico"),
                periodo
        );

        formulario.setPadding(new Insets(20));
        formulario.getStyleClass().add("dashboard-panel");

        Button registrar = new Button("Registrar asignatura");
        Button actualizar = new Button("Guardar cambios");
        Button eliminar = new Button("Eliminar asignatura");
        Button limpiar = new Button("Limpiar");

        registrar.setOnAction(e -> registrar());
        actualizar.setOnAction(e -> actualizar());
        eliminar.setOnAction(e -> eliminar());
        limpiar.setOnAction(e -> limpiar());

        FlowPane botones = new FlowPane(
                10, 10,
                registrar,
                actualizar,
                eliminar,
                limpiar
        );

        botones.setAlignment(Pos.CENTER_LEFT);

        formulario.getChildren().add(botones);

        configurarTabla();

        root.getChildren().addAll(
                titulo,
                descripcion,
                formulario,
                tabla
        );

        VBox.setVgrow(tabla, Priority.ALWAYS);

        cargarDatos();
    }

    private void configurarSelectores() {

        for (int i = 1; i <= 10; i++) {
            semestre.getItems().add(i);
        }

        semestre.setPromptText("Selecciona tu semestre");
        semestre.setMaxWidth(Double.MAX_VALUE);

        asignatura.setPromptText("Selecciona una asignatura");
        asignatura.setMaxWidth(Double.MAX_VALUE);
        asignatura.setDisable(true);

        nombreManual.setPromptText(
                "Escribe el nombre de la asignatura"
        );

        nombreManual.setVisible(false);
        nombreManual.setManaged(false);

        semestre.valueProperty().addListener(
                (obs, anterior, actual) -> {

                    asignatura.getItems().clear();
                    asignatura.setValue(null);

                    nombreManual.clear();
                    nombreManual.setVisible(false);
                    nombreManual.setManaged(false);

                    if (actual != null) {

                        asignatura.getItems().addAll(
                                PlanEstudios.obtenerAsignaturas(actual)
                        );

                        asignatura.getItems().add(OTRA);

                        asignatura.setDisable(false);

                    } else {

                        asignatura.setDisable(true);
                    }
                }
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
                new Label("Todavía no tienes asignaturas registradas.")
        );

        tabla.setPrefHeight(350);

        tabla.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    seleccionada = actual;

                    if (actual != null) {

                        semestre.setValue(
                                actual.getSemestre()
                        );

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
                        }

                        docente.setText(actual.getDocente());
                        periodo.setText(actual.getPeriodo());
                    }
                });
    }

    private void cargarDatos() {

        try {

            tabla.getItems().setAll(
                    dao.listar(usuarioId)
            );

        } catch (Exception e) {

            mostrarError(e);
        }
    }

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
                "Se ocultará de tus asignaturas activas, " +
                        "pero conservará su historial académico."
        );

        if (confirmacion.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {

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

    private void limpiar() {

        tabla.getSelectionModel().clearSelection();

        seleccionada = null;

        asignatura.setValue(null);
        nombreManual.clear();
        docente.clear();

        // Conservamos el semestre y periodo para
        // registrar varias asignaturas consecutivamente.
    }

    private void mostrarMensaje(
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.setTitle("QualityTrack");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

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
                        : "No se pudo completar la operación. Revisa la terminal."
        );

        alerta.showAndWait();
    }

    public VBox getRoot() {
        return root;
    }
}