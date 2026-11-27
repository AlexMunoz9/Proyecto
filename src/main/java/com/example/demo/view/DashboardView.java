package com.example.demo.view;

import com.example.demo.model.Usuario;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class DashboardView {

    private final BorderPane root = new BorderPane();

    private final VBox contenido = new VBox(20);

    private final Usuario usuario;

    private final Label nombreUsuario = new Label();

    private final Map<String, Function<Long, Node>> modulos =
            new HashMap<>();

    private final Map<String, Label> indicadores =
            new HashMap<>();

    public DashboardView() {

        this(null, () -> {});
    }

    public DashboardView(Usuario usuario,
                         Runnable cerrarSesion) {

        this.usuario = usuario;

        root.getStyleClass().add("app-root");

        root.setLeft(crearMenu(cerrarSesion));

        VBox principal = new VBox(20);

        principal.setPadding(new Insets(25));

        principal.getStyleClass().add("main-area");

        nombreUsuario.setText(
                usuario == null
                        ? "Vista previa"
                        : usuario.getNombre()
        );

        nombreUsuario.getStyleClass().add("user-label");

        HBox encabezado = new HBox(
                new Label("Panel académico"),
                new Region(),
                nombreUsuario
        );

        encabezado.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
                encabezado.getChildren().get(1),
                Priority.ALWAYS
        );

        ScrollPane scroll = new ScrollPane(contenido);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        VBox.setVgrow(scroll, Priority.ALWAYS);

        principal.getChildren().addAll(
                encabezado,
                scroll
        );

        root.setCenter(principal);

        mostrarInicio();
    }

    private VBox crearMenu(Runnable cerrarSesion) {

        VBox menu = new VBox(12);

        menu.setPadding(new Insets(20));
        menu.setPrefWidth(235);

        menu.getStyleClass().add("sidebar");

        Label logo = new Label("QualityTrack");

        logo.getStyleClass().add("logo");

        Label subtitulo = new Label(
                "Rendimiento académico"
        );

        subtitulo.getStyleClass().add("sidebar-subtitle");

        menu.getChildren().addAll(
                logo,
                subtitulo,
                new Separator()
        );

        agregarBoton(menu, "Inicio",
                this::mostrarInicio);

        agregarBoton(menu, "Mi perfil",
                this::mostrarPerfil);

        agregarBoton(menu, "Asignaturas",
                () -> abrirModulo("Asignaturas"));

        agregarBoton(menu, "Actividades",
                () -> abrirModulo("Actividades"));

        agregarBoton(menu, "Seguimiento",
                () -> abrirModulo("Seguimiento"));

        agregarBoton(menu, "Alertas",
                () -> abrirModulo("Alertas"));

        agregarBoton(menu, "Reportes",
                () -> abrirModulo("Reportes"));

        Region espacio = new Region();

        VBox.setVgrow(espacio, Priority.ALWAYS);

        menu.getChildren().add(espacio);

        agregarBoton(menu, "Cerrar sesión", () -> {

            Alert confirmacion = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "¿Deseas cerrar sesión?",
                    ButtonType.YES,
                    ButtonType.NO
            );

            confirmacion.showAndWait().ifPresent(
                    respuesta -> {

                        if (respuesta == ButtonType.YES) {
                            cerrarSesion.run();
                        }
                    }
            );
        });

        return menu;
    }

    private void agregarBoton(VBox menu,
                              String texto,
                              Runnable accion) {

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
    }

    private void mostrarPerfil() {

        if (usuario == null) {
            return;
        }

        PerfilView perfil = new PerfilView(
                usuario,
                actualizado -> nombreUsuario.setText(
                        actualizado.getNombre()
                )
        );

        mostrar(perfil.getRoot());
    }

    private VBox crearIndicador(String titulo,
                                String valor) {

        Label etiqueta = new Label(titulo);

        Label numero = new Label(valor);

        numero.getStyleClass().add("indicator-value");

        indicadores.put(titulo, numero);

        VBox tarjeta = new VBox(
                12,
                etiqueta,
                numero
        );

        tarjeta.setPadding(new Insets(20));

        tarjeta.getStyleClass().add("indicator-card");

        tarjeta.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(tarjeta, Priority.ALWAYS);

        return tarjeta;
    }

    private void mostrarInicio() {

        indicadores.clear();

        Label titulo = new Label(
                "Mi rendimiento académico"
        );

        titulo.getStyleClass().add("page-title");

        Label bienvenida = new Label(
                usuario == null
                        ? "Bienvenido a QualityTrack"
                        : "Bienvenido, " + usuario.getNombre()
        );

        HBox tarjetas = new HBox(
                15,
                crearIndicador("Asignaturas", "—"),
                crearIndicador("Actividades", "—"),
                crearIndicador("Promedio", "—"),
                crearIndicador("Alertas", "—")
        );

        Label meta = new Label(
                "Meta académica"
        );

        meta.getStyleClass().add("page-title");

        Label descripcion = new Label(
                "Cada asignatura tiene tres cortes de 100 puntos."
        );

        Label objetivo = new Label(
                "Puntuación necesaria para aprobar: 210 de 300."
        );

        VBox informacion = new VBox(
                15,
                meta,
                descripcion,
                objetivo
        );

        informacion.setPadding(new Insets(25));

        informacion.getStyleClass().add("dashboard-panel");

        VBox inicio = new VBox(
                25,
                titulo,
                bienvenida,
                tarjetas,
                informacion
        );

        mostrar(inicio);
    }

    public void actualizarIndicador(String nombre,
                                    String valor) {

        Label indicador = indicadores.get(nombre);

        if (indicador != null) {

            indicador.setText(valor);
        }
    }

    public void registrarModulo(
            String nombre,
            Function<Long, Node> fabrica) {

        modulos.put(nombre, fabrica);
    }

    private void abrirModulo(String nombre) {

        Function<Long, Node> modulo = modulos.get(nombre);

        if (modulo != null && usuario != null) {

            mostrar(modulo.apply(usuario.getId()));

        } else {

            Label titulo = new Label(nombre);

            titulo.getStyleClass().add("page-title");

            Label mensaje = new Label(
                    "Módulo pendiente de integración."
            );

            mostrar(new VBox(15, titulo, mensaje));
        }
    }

    public BorderPane getRoot() {

        return root;
    }
}
