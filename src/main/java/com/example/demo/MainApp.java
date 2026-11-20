package com.example.demo;

import jakarta.persistence.EntityManager;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

public class MainApp extends Application {

    private Stage ventana;
    private Usuario usuarioActual;

    private final UsuarioDao usuarioDao = new UsuarioDao();

    private final TableView<Criterio> tablaCriterios =
            new TableView<>();

    private final TableView<Evaluacion> tablaEvaluaciones =
            new TableView<>();

    private final TableView<AccionCorrectiva> tablaAcciones =
            new TableView<>();

    private final VBox camposNotas = new VBox(10);
    private final Label resumen = new Label();
    private final List<NotaCampo> notas = new ArrayList<>();

    private record NotaCampo(Criterio criterio, TextField campo) {}

    @Override
    public void start(Stage stage) {
        ventana = stage;
        ventana.setTitle("QualityTrack - Control de Calidad");
        ventana.setMinWidth(850);
        ventana.setMinHeight(600);

        try {
            if (usuarioDao.existenUsuarios()) {
                mostrarLogin();
            } else {
                mostrarRegistroInicial();
            }
        } catch (Exception ex) {
            error("No se pudo conectar con PostgreSQL.\n"
                    + mensajeError(ex));
        }
    }

    private Label titulo(String texto) {
        Label label = new Label(texto);
        label.setStyle(
                "-fx-font-size: 23px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #17365d;"
        );
        return label;
    }

    private Button boton(String texto) {
        Button button = new Button(texto);
        button.setStyle(
                "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 18;" +
                        "-fx-background-radius: 7;"
        );
        return button;
    }

    private VBox formularioAcceso(String encabezado) {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));
        root.setMaxWidth(430);
        root.getChildren().add(titulo(encabezado));
        return root;
    }

    private void mostrarRegistroInicial() {
        VBox formulario = formularioAcceso(
                "Configurar QualityTrack"
        );

        Label explicacion = new Label(
                "Crea el primer usuario administrador."
        );

        TextField nombre = new TextField();
        nombre.setPromptText("Nombre completo");

        TextField username = new TextField();
        username.setPromptText("Usuario");

        PasswordField password = new PasswordField();
        password.setPromptText("Contraseña (mínimo 8 caracteres)");

        Button registrar = boton("Crear administrador");

        registrar.setOnAction(e -> {
            try {
                usuarioDao.registrar(
                        username.getText().trim(),
                        password.getText(),
                        nombre.getText().trim()
                );

                info("Administrador creado correctamente.");
                mostrarLogin();

            } catch (Exception ex) {
                error("No se pudo registrar: " + mensajeError(ex));
            }
        });

        formulario.getChildren().addAll(
                explicacion,
                nombre,
                username,
                password,
                registrar
        );

        mostrarAcceso(formulario);
    }

    private void mostrarLogin() {
        VBox formulario = formularioAcceso("QualityTrack");

        Label subtitulo = new Label(
                "Sistema de Evaluación y Control de Calidad"
        );

        TextField username = new TextField();
        username.setPromptText("Usuario");

        PasswordField password = new PasswordField();
        password.setPromptText("Contraseña");

        Button ingresar = boton("Iniciar sesión");

        ingresar.setOnAction(e -> {
            try {
                Usuario usuario = usuarioDao.login(
                        username.getText().trim(),
                        password.getText()
                );

                if (usuario == null) {
                    error("Usuario o contraseña incorrectos.");
                    return;
                }

                usuarioActual = usuario;
                mostrarPrincipal();

            } catch (Exception ex) {
                error("Error al iniciar sesión: "
                        + mensajeError(ex));
            }
        });

        password.setOnAction(e -> ingresar.fire());

        formulario.getChildren().addAll(
                subtitulo,
                username,
                password,
                ingresar
        );

        mostrarAcceso(formulario);
    }

    private void mostrarAcceso(VBox formulario) {
        StackPane root = new StackPane(formulario);
        root.setStyle("-fx-background-color: #f1f5f9;");

        ventana.setScene(new Scene(root, 950, 650));
        ventana.show();
    }

    private void mostrarPrincipal() {
        TabPane tabs = new TabPane();

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE
        );

        tabs.getTabs().addAll(
                crearTabCriterios(),
                crearTabEvaluaciones(),
                crearTabAcciones(),
                crearTabReportes()
        );

        Label encabezado = new Label(
                "QualityTrack  |  Bienvenido, "
                        + usuarioActual.getNombre()
        );

        encabezado.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Button salir = new Button("Cerrar sesión");
        salir.setOnAction(e -> {
            usuarioActual = null;
            mostrarLogin();
        });

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);

        HBox barra = new HBox(
                15, encabezado, espacio, salir
        );
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(15));
        barra.setStyle("-fx-background-color: #17365d;");

        BorderPane root = new BorderPane();
        root.setTop(barra);
        root.setCenter(tabs);

        ventana.setScene(new Scene(root, 1050, 720));
        cargarDatos();
    }

    private void transaccion(Consumer<EntityManager> accion) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            accion.accept(em);
            em.getTransaction().commit();

        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(ex);

        } finally {
            em.close();
        }
    }

    private <T> List<T> consultar(
            String jpql, Class<T> clase) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(jpql, clase)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    private <T> TableColumn<T, String> columna(
            String nombre,
            Function<T, String> funcion) {

        TableColumn<T, String> columna =
                new TableColumn<>(nombre);

        columna.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(
                        funcion.apply(datos.getValue())
                )
        );

        columna.setPrefWidth(180);
        return columna;
    }

    private Tab crearTabCriterios() {
        TextField nombre = new TextField();
        nombre.setPromptText("Nombre del criterio");

        TextField peso = new TextField();
        peso.setPromptText("Peso porcentual (ejemplo: 25)");

        Button agregar = boton("Agregar");
        Button actualizar = boton("Actualizar");
        Button eliminar = boton("Eliminar");
        Button limpiar = new Button("Limpiar");

        tablaCriterios.getColumns().setAll(
                columna("ID", c -> String.valueOf(c.getId())),
                columna("Nombre", Criterio::getNombre),
                columna("Peso", c -> formato(c.getPeso()) + "%")
        );

        tablaCriterios.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        nombre.setText(seleccionado.getNombre());
                        peso.setText(
                                String.valueOf(seleccionado.getPeso())
                        );
                    }
                });

        agregar.setOnAction(e -> {
            try {
                String texto = nombre.getText().trim();
                double valor = validarPeso(peso.getText());

                if (texto.isBlank()) {
                    throw new IllegalArgumentException(
                            "Escribe un nombre."
                    );
                }

                transaccion(em ->
                        em.persist(new Criterio(texto, valor))
                );

                cargarDatos();
                nombre.clear();
                peso.clear();
                info("Criterio registrado.");

            } catch (Exception ex) {
                error(mensajeError(ex));
            }
        });

        actualizar.setOnAction(e -> {
            Criterio seleccionado =
                    tablaCriterios.getSelectionModel()
                            .getSelectedItem();

            if (seleccionado == null) {
                error("Selecciona un criterio.");
                return;
            }

            try {
                String texto = nombre.getText().trim();
                double valor = validarPeso(peso.getText());

                if (texto.isBlank()) {
                    throw new IllegalArgumentException(
                            "Escribe un nombre."
                    );
                }

                transaccion(em -> {
                    Criterio criterio = em.find(
                            Criterio.class, seleccionado.getId()
                    );

                    criterio.setNombre(texto);
                    criterio.setPeso(valor);
                });

                cargarDatos();
                info("Criterio actualizado.");

            } catch (Exception ex) {
                error(mensajeError(ex));
            }
        });

        eliminar.setOnAction(e -> {
            Criterio seleccionado =
                    tablaCriterios.getSelectionModel()
                            .getSelectedItem();

            if (seleccionado == null) {
                error("Selecciona un criterio.");
                return;
            }

            try {
                transaccion(em -> {
                    Criterio criterio = em.find(
                            Criterio.class, seleccionado.getId()
                    );
                    em.remove(criterio);
                });

                cargarDatos();
                nombre.clear();
                peso.clear();

            } catch (Exception ex) {
                error("No se pudo eliminar. Puede estar "
                        + "utilizado en una evaluación.");
            }
        });

        limpiar.setOnAction(e -> {
            tablaCriterios.getSelectionModel().clearSelection();
            nombre.clear();
            peso.clear();
        });

        VBox contenido = new VBox(
                12,
                titulo("Gestión de criterios"),
                nombre,
                peso,
                new HBox(10, agregar, actualizar, eliminar, limpiar),
                tablaCriterios
        );

        contenido.setPadding(new Insets(20));
        VBox.setVgrow(tablaCriterios, Priority.ALWAYS);

        return new Tab("Criterios", contenido);
    }

    private double validarPeso(String texto) {
        double valor;

        try {
            valor = Double.parseDouble(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "El peso debe ser numérico."
            );
        }

        if (!Double.isFinite(valor)
                || valor <= 0 || valor > 100) {
            throw new IllegalArgumentException(
                    "El peso debe estar entre 0 y 100."
            );
        }

        return valor;
    }

    private Tab crearTabEvaluaciones() {
        TextField nombre = new TextField();
        nombre.setPromptText("Nombre de la evaluación");

        Button cargar = boton("Cargar criterios");
        Button guardar = boton("Guardar evaluación");

        tablaEvaluaciones.getColumns().setAll(
                columna("ID", e -> String.valueOf(e.getId())),
                columna("Evaluación", Evaluacion::getNombre),
                columna("Fecha", e -> String.valueOf(e.getFecha())),
                columna("Resultado", e ->
                        formato(e.getResultado()) + "%")
        );

        cargar.setOnAction(e -> cargarCamposNotas());

        guardar.setOnAction(e -> {
            try {
                if (nombre.getText().isBlank()
                        || notas.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Escribe el nombre y carga los criterios."
                    );
                }

                double totalPesos = notas.stream()
                        .mapToDouble(n -> n.criterio().getPeso())
                        .sum();

                if (Math.abs(totalPesos - 100) > 0.001) {
                    throw new IllegalArgumentException(
                            "Los pesos deben sumar 100%. "
                                    + "Actualmente suman "
                                    + formato(totalPesos) + "%."
                    );
                }

                List<Double> calificaciones = new ArrayList<>();
                double resultado = 0;

                for (NotaCampo n : notas) {
                    double nota = Double.parseDouble(
                            n.campo().getText().trim()
                    );

                    if (!Double.isFinite(nota)
                            || nota < 0 || nota > 100) {
                        throw new IllegalArgumentException(
                                "Las notas deben estar entre 0 y 100."
                        );
                    }

                    calificaciones.add(nota);
                    resultado += nota
                            * n.criterio().getPeso() / 100;
                }

                Evaluacion evaluacion = new Evaluacion(
                        nombre.getText().trim(), resultado
                );

                transaccion(em -> {
                    em.persist(evaluacion);

                    for (int i = 0; i < notas.size(); i++) {
                        NotaCampo n = notas.get(i);

                        Criterio criterio = em.getReference(
                                Criterio.class,
                                n.criterio().getId()
                        );

                        em.persist(new DetalleEvaluacion(
                                evaluacion,
                                criterio,
                                calificaciones.get(i),
                                n.criterio().getPeso()
                        ));
                    }
                });

                nombre.clear();
                cargarDatos();
                cargarCamposNotas();

                info("Evaluación registrada. Resultado: "
                        + formato(resultado) + "%");

            } catch (NumberFormatException ex) {
                error("Todas las notas deben ser números válidos.");
            } catch (Exception ex) {
                error(mensajeError(ex));
            }
        });

        VBox contenido = new VBox(
                15,
                titulo("Evaluaciones de calidad"),
                nombre,
                cargar,
                camposNotas,
                guardar,
                new Label("Historial de evaluaciones"),
                tablaEvaluaciones
        );

        contenido.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);

        return new Tab("Evaluaciones", scroll);
    }

    private void cargarCamposNotas() {
        notas.clear();
        camposNotas.getChildren().clear();

        try {
            List<Criterio> criterios = consultar(
                    "SELECT c FROM Criterio c ORDER BY c.id",
                    Criterio.class
            );

            for (Criterio criterio : criterios) {
                TextField campo = new TextField();
                campo.setPromptText("Calificación 0-100");

                notas.add(new NotaCampo(criterio, campo));

                HBox fila = new HBox(
                        15,
                        new Label(criterio.toString()),
                        campo
                );

                fila.setAlignment(Pos.CENTER_LEFT);
                camposNotas.getChildren().add(fila);
            }

        } catch (Exception ex) {
            error(mensajeError(ex));
        }
    }

    private Tab crearTabAcciones() {
        TextField descripcion = new TextField();
        descripcion.setPromptText("Descripción de la acción");

        TextField responsable = new TextField();
        responsable.setPromptText("Responsable");

        ComboBox<String> estado = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Pendiente", "En proceso", "Completada"
                )
        );

        estado.setValue("Pendiente");

        Button agregar = boton("Agregar");
        Button actualizar = boton("Actualizar");
        Button eliminar = boton("Eliminar");

        tablaAcciones.getColumns().setAll(
                columna("ID", a -> String.valueOf(a.getId())),
                columna("Descripción",
                        AccionCorrectiva::getDescripcion),
                columna("Responsable",
                        AccionCorrectiva::getResponsable),
                columna("Estado",
                        AccionCorrectiva::getEstado)
        );

        tablaAcciones.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> {
                    if (seleccionada != null) {
                        descripcion.setText(
                                seleccionada.getDescripcion()
                        );
                        responsable.setText(
                                seleccionada.getResponsable()
                        );
                        estado.setValue(seleccionada.getEstado());
                    }
                });

        agregar.setOnAction(e -> {
            try {
                String desc = descripcion.getText().trim();
                String resp = responsable.getText().trim();

                if (desc.isBlank() || resp.isBlank()) {
                    throw new IllegalArgumentException(
                            "Completa todos los campos."
                    );
                }

                transaccion(em -> {
                    AccionCorrectiva accion =
                            new AccionCorrectiva(desc, resp);
                    accion.setEstado(estado.getValue());
                    em.persist(accion);
                });

                cargarDatos();
                descripcion.clear();
                responsable.clear();
                estado.setValue("Pendiente");

            } catch (Exception ex) {
                error(mensajeError(ex));
            }
        });

        actualizar.setOnAction(e -> {
            AccionCorrectiva seleccionada =
                    tablaAcciones.getSelectionModel()
                            .getSelectedItem();

            if (seleccionada == null) {
                error("Selecciona una acción.");
                return;
            }

            String desc = descripcion.getText().trim();
            String resp = responsable.getText().trim();
            String est = estado.getValue();

            if (desc.isBlank() || resp.isBlank()) {
                error("Completa todos los campos.");
                return;
            }

            try {
                transaccion(em -> {
                    AccionCorrectiva accion = em.find(
                            AccionCorrectiva.class,
                            seleccionada.getId()
                    );

                    accion.setDescripcion(desc);
                    accion.setResponsable(resp);
                    accion.setEstado(est);
                });

                cargarDatos();
                info("Acción actualizada.");

            } catch (Exception ex) {
                error(mensajeError(ex));
            }
        });

        eliminar.setOnAction(e -> {
            AccionCorrectiva seleccionada =
                    tablaAcciones.getSelectionModel()
                            .getSelectedItem();

            if (seleccionada == null) {
                error("Selecciona una acción.");
                return;
            }

            try {
                transaccion(em -> {
                    AccionCorrectiva accion = em.find(
                            AccionCorrectiva.class,
                            seleccionada.getId()
                    );
                    em.remove(accion);
                });

                cargarDatos();
                descripcion.clear();
                responsable.clear();
                estado.setValue("Pendiente");

            } catch (Exception ex) {
                error(mensajeError(ex));
            }
        });

        VBox contenido = new VBox(
                12,
                titulo("Acciones correctivas"),
                descripcion,
                responsable,
                new Label("Estado"),
                estado,
                new HBox(10, agregar, actualizar, eliminar),
                tablaAcciones
        );

        contenido.setPadding(new Insets(20));
        VBox.setVgrow(tablaAcciones, Priority.ALWAYS);

        return new Tab("Acciones correctivas", contenido);
    }

    private Tab crearTabReportes() {
        resumen.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-line-spacing: 12;"
        );

        Button actualizar = boton("Actualizar reporte");
        actualizar.setOnAction(e -> cargarDatos());

        VBox contenido = new VBox(
                20,
                titulo("Reporte general de calidad"),
                resumen,
                actualizar
        );

        contenido.setPadding(new Insets(30));

        return new Tab("Reportes", contenido);
    }

    private void cargarDatos() {
        try {
            List<Criterio> criterios = consultar(
                    "SELECT c FROM Criterio c ORDER BY c.id",
                    Criterio.class
            );

            List<Evaluacion> evaluaciones = consultar(
                    "SELECT e FROM Evaluacion e ORDER BY e.id",
                    Evaluacion.class
            );

            List<AccionCorrectiva> acciones = consultar(
                    "SELECT a FROM AccionCorrectiva a ORDER BY a.id",
                    AccionCorrectiva.class
            );

            tablaCriterios.setItems(
                    FXCollections.observableArrayList(criterios)
            );

            tablaEvaluaciones.setItems(
                    FXCollections.observableArrayList(evaluaciones)
            );

            tablaAcciones.setItems(
                    FXCollections.observableArrayList(acciones)
            );

            double promedio = evaluaciones.stream()
                    .mapToDouble(Evaluacion::getResultado)
                    .average()
                    .orElse(0);

            long pendientes = acciones.stream()
                    .filter(a -> "Pendiente".equals(a.getEstado()))
                    .count();

            long proceso = acciones.stream()
                    .filter(a -> "En proceso".equals(a.getEstado()))
                    .count();

            long completadas = acciones.stream()
                    .filter(a -> "Completada".equals(a.getEstado()))
                    .count();

            resumen.setText(
                    "Criterios registrados: " + criterios.size()
                            + "\nEvaluaciones realizadas: "
                            + evaluaciones.size()
                            + "\nPromedio general: "
                            + formato(promedio) + "%"
                            + "\nAcciones pendientes: " + pendientes
                            + "\nAcciones en proceso: " + proceso
                            + "\nAcciones completadas: " + completadas
            );

        } catch (Exception ex) {
            error("Error al cargar los datos: "
                    + mensajeError(ex));
        }
    }

    private String formato(double numero) {
        return String.format(Locale.US, "%.2f", numero);
    }

    private String mensajeError(Exception ex) {
        Throwable causa = ex;

        while (causa.getCause() != null) {
            causa = causa.getCause();
        }

        return causa.getMessage() == null
                ? ex.toString()
                : causa.getMessage();
    }

    private void error(String mensaje) {
        Alert alerta = new Alert(
                Alert.AlertType.ERROR, mensaje
        );
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    private void info(String mensaje) {
        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION, mensaje
        );
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    @Override
    public void stop() {
        JpaUtil.cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
