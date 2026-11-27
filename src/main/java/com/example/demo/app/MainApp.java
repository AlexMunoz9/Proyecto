package com.example.demo.app;

import com.example.demo.dao.UsuarioDao;
import com.example.demo.model.Usuario;
import com.example.demo.util.JpaUtil;
import com.example.demo.util.TemaUtil;
import com.example.demo.view.DashboardView;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class MainApp extends Application {

    private Stage stage;
    private Usuario usuarioActual;

    private final UsuarioDao dao = new UsuarioDao();

    @Override
    public void start(Stage stage) {

        this.stage = stage;

        stage.setTitle("QualityTrack");

        mostrarLogin();
    }

    // Estilos

    private void aplicarEstilos(Scene scene) {

        var recurso = MainApp.class.getResource("/styles.css");

        if (recurso == null) {

            throw new IllegalStateException(
                    "No se encontró styles.css"
            );
        }

        scene.getStylesheets().setAll(
                recurso.toExternalForm()
        );
    }

    // Pantalla de autenticación

    private void mostrarPantalla(VBox contenido) {

        contenido.setAlignment(Pos.CENTER);
        contenido.setMaxWidth(420);
        contenido.setMaxHeight(Region.USE_PREF_SIZE);
        contenido.setPadding(new Insets(35));

        contenido.getStyleClass().add("auth-card");

        StackPane root = new StackPane(contenido);

        root.setPadding(new Insets(25));
        root.getStyleClass().add("auth-background");

        StackPane.setAlignment(contenido, Pos.CENTER);

        ScrollPane scroll = new ScrollPane(root);

        scroll.getStyleClass().add("auth-scroll");

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        stage.setMaximized(false);
        stage.setMinWidth(500);
        stage.setMinHeight(500);

        Scene scene = new Scene(scroll, 850, 750);

        aplicarEstilos(scene);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // Controles

    private TextField crearCampo(String texto) {

        TextField campo = new TextField();

        campo.setPromptText(texto);
        campo.setMaxWidth(Double.MAX_VALUE);

        return campo;
    }

    private PasswordField crearPassword(String texto) {

        PasswordField campo = new PasswordField();

        campo.setPromptText(texto);
        campo.setMaxWidth(Double.MAX_VALUE);

        return campo;
    }

    private Button crearBoton(String texto) {

        Button boton = new Button(texto);

        boton.setMaxWidth(Double.MAX_VALUE);

        return boton;
    }

    private Label crearTitulo(String texto) {

        Label titulo = new Label(texto);

        titulo.getStyleClass().add("auth-title");

        return titulo;
    }

    // Selector de carreras

    private ComboBox<String> crearSelectorCarreras() {

        ComboBox<String> carrera = new ComboBox<>();

        carrera.getItems().addAll(
                "Ingeniería en Sistemas",
                "Ingeniería Industrial",
                "Ingeniería Civil",
                "Ingeniería en Computación",
                "Ingeniería Eléctrica",
                "Ingeniería Electrónica",
                "Ingeniería Mecánica",
                "Ingeniería Ambiental",
                "Ingeniería en Telecomunicaciones",
                "Arquitectura",
                "Medicina",
                "Odontología",
                "Enfermería",
                "Psicología",
                "Derecho",
                "Administración de Empresas",
                "Marketing",
                "Contabilidad y Finanzas",
                "Economía",
                "Negocios Internacionales",
                "Relaciones Internacionales",
                "Comunicación",
                "Diseño Gráfico",
                "Diseño de Interiores",
                "Turismo y Hotelería",
                "Educación",
                "Otra carrera"
        );

        carrera.setPromptText("Selecciona tu carrera");
        carrera.setMaxWidth(Double.MAX_VALUE);
        carrera.setVisibleRowCount(8);
        carrera.setEditable(false);

        return carrera;
    }

    // Mensajes

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.initOwner(stage);
        alerta.setTitle("QualityTrack");
        alerta.setHeaderText("Ha ocurrido un error");
        alerta.setContentText(mensaje);

        alerta.getDialogPane().setMinHeight(
                Region.USE_PREF_SIZE
        );

        alerta.showAndWait();
    }

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.initOwner(stage);
        alerta.setTitle("QualityTrack");
        alerta.setHeaderText("Operación exitosa");
        alerta.setContentText(mensaje);

        alerta.getDialogPane().setMinHeight(
                Region.USE_PREF_SIZE
        );

        alerta.showAndWait();
    }

    // Operaciones en segundo plano

    private <T> void ejecutarOperacion(
            VBox formulario,
            Label estado,
            String mensaje,
            Callable<T> operacion,
            Consumer<T> resultado) {

        formulario.setDisable(true);

        estado.setText(mensaje);

        Task<T> tarea = new Task<>() {

            @Override
            protected T call() throws Exception {

                return operacion.call();
            }
        };

        tarea.setOnSucceeded(e -> {

            formulario.setDisable(false);

            estado.setText("");

            try {

                resultado.accept(tarea.getValue());

            } catch (Exception ex) {

                ex.printStackTrace();

                mostrarError(
                        "No se pudo abrir la siguiente pantalla."
                );
            }
        });

        tarea.setOnFailed(e -> {

            formulario.setDisable(false);

            estado.setText("");

            Throwable error = tarea.getException();

            error.printStackTrace();

            if (error instanceof IllegalArgumentException) {

                mostrarError(error.getMessage());

            } else {

                mostrarError(
                        "No se pudo completar la operación. "
                                + "Verifica la conexión con PostgreSQL "
                                + "y revisa la terminal."
                );
            }
        });

        Thread hilo = new Thread(tarea);

        hilo.setDaemon(true);

        hilo.start();
    }

    // Inicio de sesión

    private void mostrarLogin() {

        usuarioActual = null;

        Label titulo = crearTitulo("QualityTrack");

        Label subtitulo = new Label(
                "Seguimiento del rendimiento académico"
        );

        subtitulo.setWrapText(true);

        TextField username = crearCampo("Usuario");

        PasswordField password = crearPassword("Contraseña");

        TextField passwordVisible = crearCampo("Contraseña");

        passwordVisible.textProperty().bindBidirectional(
                password.textProperty()
        );

        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);

        CheckBox mostrarPassword = new CheckBox(
                "Mostrar contraseña"
        );

        mostrarPassword.selectedProperty().addListener(
                (observable, anterior, seleccionado) -> {

                    password.setVisible(!seleccionado);
                    password.setManaged(!seleccionado);

                    passwordVisible.setVisible(seleccionado);
                    passwordVisible.setManaged(seleccionado);
                }
        );

        Button ingresar = crearBoton("Iniciar sesión");

        Button registro = crearBoton("Crear cuenta");

        registro.getStyleClass().add("secondary-button");

        Label estado = new Label();

        estado.setWrapText(true);

        VBox formulario = new VBox(
                15,
                username,
                password,
                passwordVisible,
                mostrarPassword,
                ingresar,
                registro
        );

        ingresar.setOnAction(e -> {

            String usuarioIngresado =
                    username.getText().trim();

            String claveIngresada = password.getText();

            if (usuarioIngresado.isBlank()
                    || claveIngresada.isBlank()) {

                mostrarError(
                        "Ingresa tu usuario y contraseña."
                );

                return;
            }

            ejecutarOperacion(
                    formulario,
                    estado,
                    "Iniciando sesión...",

                    () -> dao.login(
                            usuarioIngresado,
                            claveIngresada
                    ),

                    usuario -> {

                        if (usuario == null) {

                            mostrarError(
                                    "Usuario o contraseña incorrectos."
                            );

                            return;
                        }

                        usuarioActual = usuario;

                        mostrarDashboard();
                    }
            );
        });

        password.setOnAction(e -> ingresar.fire());

        passwordVisible.setOnAction(
                e -> ingresar.fire()
        );

        registro.setOnAction(e -> mostrarRegistro());

        VBox contenido = new VBox(
                20,
                titulo,
                subtitulo,
                formulario,
                estado
        );

        mostrarPantalla(contenido);
    }

    // Registro

    private void mostrarRegistro() {

        Label titulo = crearTitulo("Crear cuenta");

        Label subtitulo = new Label(
                "Registra tu perfil de estudiante"
        );

        TextField nombre = crearCampo("Nombre completo");

        TextField username = crearCampo("Nombre de usuario");

        ComboBox<String> carrera = crearSelectorCarreras();

        TextField otraCarrera = crearCampo(
                "Escribe el nombre de tu carrera"
        );

        otraCarrera.setVisible(false);
        otraCarrera.setManaged(false);

        carrera.valueProperty().addListener(
                (observable, anterior, seleccion) -> {

                    boolean otra = "Otra carrera".equals(
                            seleccion
                    );

                    otraCarrera.setVisible(otra);
                    otraCarrera.setManaged(otra);
                }
        );

        PasswordField password = crearPassword(
                "Contraseña (mínimo 8 caracteres)"
        );

        PasswordField confirmar = crearPassword(
                "Confirmar contraseña"
        );

        TextField passwordVisible = crearCampo("Contraseña");

        TextField confirmarVisible = crearCampo(
                "Confirmar contraseña"
        );

        passwordVisible.textProperty().bindBidirectional(
                password.textProperty()
        );

        confirmarVisible.textProperty().bindBidirectional(
                confirmar.textProperty()
        );

        passwordVisible.setVisible(false);
        passwordVisible.setManaged(false);

        confirmarVisible.setVisible(false);
        confirmarVisible.setManaged(false);

        CheckBox mostrarPassword = new CheckBox(
                "Mostrar contraseñas"
        );

        mostrarPassword.selectedProperty().addListener(
                (observable, anterior, seleccionado) -> {

                    password.setVisible(!seleccionado);
                    password.setManaged(!seleccionado);

                    confirmar.setVisible(!seleccionado);
                    confirmar.setManaged(!seleccionado);

                    passwordVisible.setVisible(seleccionado);
                    passwordVisible.setManaged(seleccionado);

                    confirmarVisible.setVisible(seleccionado);
                    confirmarVisible.setManaged(seleccionado);
                }
        );

        Button registrar = crearBoton("Registrarme");

        Button volver = crearBoton("Volver al inicio");

        volver.getStyleClass().add("secondary-button");

        Label estado = new Label();

        estado.setWrapText(true);

        VBox formulario = new VBox(
                13,
                nombre,
                username,
                carrera,
                otraCarrera,
                password,
                passwordVisible,
                confirmar,
                confirmarVisible,
                mostrarPassword,
                registrar,
                volver
        );

        registrar.setOnAction(e -> {

            String nombreIngresado = nombre.getText().trim();

            String usuarioIngresado = username.getText().trim();

            String claveIngresada = password.getText();

            String confirmacion = confirmar.getText();

            String carreraSeleccionada = carrera.getValue();

            if (nombreIngresado.isBlank()
                    || usuarioIngresado.isBlank()
                    || carreraSeleccionada == null
                    || claveIngresada.isBlank()
                    || confirmacion.isBlank()) {

                mostrarError(
                        "Completa todos los campos obligatorios."
                );

                return;
            }

            if (usuarioIngresado.length() < 4) {

                mostrarError(
                        "El usuario debe tener al menos 4 caracteres."
                );

                return;
            }

            if (!usuarioIngresado.matches("[a-zA-Z0-9._-]+")) {

                mostrarError(
                        "El usuario solo puede contener letras, "
                                + "números, puntos, guiones y guiones bajos."
                );

                return;
            }

            if (claveIngresada.length() < 8) {

                mostrarError(
                        "La contraseña debe tener al menos 8 caracteres."
                );

                return;
            }

            if (!claveIngresada.equals(confirmacion)) {

                mostrarError(
                        "Las contraseñas no coinciden."
                );

                return;
            }

            if ("Otra carrera".equals(carreraSeleccionada)
                    && otraCarrera.getText().isBlank()) {

                mostrarError(
                        "Escribe el nombre de tu carrera."
                );

                return;
            }

            final String carreraFinal =
                    "Otra carrera".equals(carreraSeleccionada)
                            ? otraCarrera.getText().trim()
                            : carreraSeleccionada;

            ejecutarOperacion(
                    formulario,
                    estado,
                    "Creando tu cuenta...",

                    () -> {

                        dao.registrar(
                                usuarioIngresado,
                                claveIngresada,
                                nombreIngresado,
                                carreraFinal
                        );

                        return true;
                    },

                    resultado -> {

                        mostrarMensaje(
                                "Tu cuenta ha sido creada correctamente.\n"
                                        + "Ya puedes iniciar sesión."
                        );

                        mostrarLogin();
                    }
            );
        });

        confirmar.setOnAction(e -> registrar.fire());

        confirmarVisible.setOnAction(
                e -> registrar.fire()
        );

        volver.setOnAction(e -> mostrarLogin());

        VBox contenido = new VBox(
                15,
                titulo,
                subtitulo,
                formulario,
                estado
        );

        mostrarPantalla(contenido);
    }

    // Dashboard

    private void mostrarDashboard() {

        DashboardView dashboard = new DashboardView(
                usuarioActual,
                this::mostrarLogin
        );

        Scene scene = new Scene(
                dashboard.getRoot(),
                1200,
                800
        );

        aplicarEstilos(scene);

        TemaUtil.aplicarTema(scene);

        stage.setScene(scene);

        stage.setMaximized(true);
    }

    // Cierre de aplicación

    @Override
    public void stop() {

        JpaUtil.cerrar();
    }

    public static void main(String[] args) {

        launch(args);
    }
}