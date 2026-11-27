package com.example.demo.view;

import com.example.demo.dao.UsuarioDao;
import com.example.demo.model.Usuario;
import com.example.demo.util.PlanEstudios;
import com.example.demo.util.TemaUtil;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.Objects;
import java.util.function.Consumer;

public class PerfilView {

    private final VBox root = new VBox(15);

    private String rutaFoto;

    private final UsuarioDao dao = new UsuarioDao();

    public PerfilView(Usuario usuario,
                      Consumer<Usuario> actualizado) {

        root.setPadding(new Insets(25));

        rutaFoto = usuario.getRutaFoto();

        Label titulo = new Label("Mi perfil");
        titulo.getStyleClass().add("page-title");

        Label subtitulo = new Label(
                "Administra tu información personal y académica."
        );

        subtitulo.getStyleClass().add("page-subtitle");

        // Fotografía del usuario

        ImageView imagen = new ImageView();

        imagen.setFitWidth(120);
        imagen.setFitHeight(120);
        imagen.setPreserveRatio(true);

        cargarImagen(imagen);

        Button seleccionarFoto = new Button(
                "Seleccionar fotografía"
        );

        Button eliminarFoto = new Button(
                "Eliminar fotografía"
        );

        eliminarFoto.setOnAction(e -> {

            rutaFoto = null;
            imagen.setImage(null);
        });

        seleccionarFoto.setOnAction(e -> {

            FileChooser selector = new FileChooser();

            selector.setTitle("Seleccionar fotografía");

            selector.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(
                            "Imágenes",
                            "*.png",
                            "*.jpg",
                            "*.jpeg"
                    )
            );

            File archivo = selector.showOpenDialog(
                    root.getScene().getWindow()
            );

            if (archivo != null) {

                rutaFoto = archivo.getAbsolutePath();

                cargarImagen(imagen);
            }
        });

        // Información personal

        TextField nombre = new TextField(
                usuario.getNombre()
        );

        TextField username = new TextField(
                usuario.getUsername()
        );

        username.setEditable(false);

        nombre.setMaxWidth(450);
        username.setMaxWidth(450);

        // Selector de carrera

        ComboBox<String> carrera = new ComboBox<>();

        carrera.getItems().setAll(
                PlanEstudios.obtenerCarreras()
        );

        carrera.setPromptText("Selecciona tu carrera");

        carrera.setMaxWidth(450);

        carrera.setEditable(false);

        seleccionarCarreraActual(
                carrera,
                usuario.getCarrera()
        );

        // Información del pensum

        Label informacionPensum = new Label();

        informacionPensum.setWrapText(true);

        informacionPensum.setMaxWidth(600);

        informacionPensum.getStyleClass().add(
                "page-subtitle"
        );

        actualizarInformacionPensum(
                carrera.getValue(),
                informacionPensum
        );

        carrera.setOnAction(e -> {

            actualizarInformacionPensum(
                    carrera.getValue(),
                    informacionPensum
            );
        });

        Label avisoCarrera = new Label(
                "Cambiar de carrera actualizará el catálogo "
                        + "de asignaturas disponibles. Tus registros "
                        + "académicos anteriores se conservarán."
        );

        avisoCarrera.setWrapText(true);

        avisoCarrera.setMaxWidth(600);

        avisoCarrera.getStyleClass().add(
                "page-subtitle"
        );

        // Guardar información

        Button guardar = new Button(
                "Guardar cambios"
        );

        guardar.getStyleClass().add(
                "primary-button"
        );

        guardar.setOnAction(e -> {

            String nombreSeleccionado =
                    nombre.getText().trim();

            String carreraSeleccionada =
                    carrera.getValue();

            if (nombreSeleccionado.isBlank()) {

                mostrarMensaje(
                        Alert.AlertType.WARNING,
                        "Información incompleta",
                        "Debes ingresar tu nombre completo."
                );

                return;
            }

            if (carreraSeleccionada == null) {

                mostrarMensaje(
                        Alert.AlertType.WARNING,
                        "Carrera requerida",
                        "Debes seleccionar una carrera universitaria."
                );

                return;
            }

            if (!PlanEstudios.tienePensum(
                    carreraSeleccionada
            )) {

                mostrarMensaje(
                        Alert.AlertType.WARNING,
                        "Carrera no disponible",
                        "Selecciona una de las carreras disponibles."
                );

                return;
            }

            // Confirmar cambio de carrera

            boolean cambioCarrera = !Objects.equals(
                    usuario.getCarrera(),
                    carreraSeleccionada
            );

            if (cambioCarrera) {

                boolean confirmado = confirmarCambioCarrera(
                        usuario.getCarrera(),
                        carreraSeleccionada
                );

                if (!confirmado) {

                    seleccionarCarreraActual(
                            carrera,
                            usuario.getCarrera()
                    );

                    actualizarInformacionPensum(
                            carrera.getValue(),
                            informacionPensum
                    );

                    return;
                }
            }

            try {

                Usuario resultado = dao.actualizarPerfil(
                        usuario.getId(),
                        nombreSeleccionado,
                        carreraSeleccionada,
                        rutaFoto
                );

                usuario.setNombre(
                        resultado.getNombre()
                );

                usuario.setCarrera(
                        resultado.getCarrera()
                );

                usuario.setRutaFoto(
                        resultado.getRutaFoto()
                );

                actualizado.accept(usuario);

                if (cambioCarrera) {

                    mostrarMensaje(
                            Alert.AlertType.INFORMATION,
                            "Carrera actualizada",
                            "Tu carrera se ha cambiado correctamente a "
                                    + carreraSeleccionada
                                    + ".\n\n"
                                    + "Tus asignaturas, actividades y "
                                    + "calificaciones anteriores "
                                    + "se han conservado."
                    );

                } else {

                    mostrarMensaje(
                            Alert.AlertType.INFORMATION,
                            "Perfil actualizado",
                            "Perfil actualizado correctamente."
                    );
                }

            } catch (Exception ex) {

                ex.printStackTrace();

                mostrarMensaje(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No se pudo actualizar el perfil."
                );
            }
        });

        // Componentes de la vista

        root.getChildren().addAll(
                titulo,
                subtitulo,
                imagen,
                seleccionarFoto,
                eliminarFoto,
                new Label("Nombre completo"),
                nombre,
                new Label("Usuario"),
                username,
                new Label("Carrera universitaria"),
                carrera,
                informacionPensum,
                avisoCarrera,
                guardar
        );
    }

    // Seleccionar la carrera registrada

    private void seleccionarCarreraActual(
            ComboBox<String> selector,
            String carreraActual
    ) {

        selector.getSelectionModel().clearSelection();
        selector.setValue(null);

        if (carreraActual == null
                || carreraActual.isBlank()) {

            return;
        }

        selector.getItems()
                .stream()
                .filter(c -> c.equalsIgnoreCase(
                        carreraActual.trim()
                ))
                .findFirst()
                .ifPresent(selector::setValue);
    }

    // Mostrar información del pensum

    private void actualizarInformacionPensum(
            String carrera,
            Label informacion
    ) {

        if (carrera == null) {

            informacion.setText(
                    "Selecciona una carrera para consultar "
                            + "su plan de estudios."
            );

            return;
        }

        if (PlanEstudios.tienePensum(carrera)) {

            int semestres = PlanEstudios
                    .obtenerSemestres(carrera)
                    .size();

            int asignaturas = PlanEstudios
                    .contarAsignaturas(carrera);

            informacion.setText(
                    "Plan de estudios disponible: "
                            + semestres
                            + " semestres y "
                            + asignaturas
                            + " asignaturas."
            );

        } else {

            informacion.setText(
                    "No existe un plan de estudios "
                            + "para esta carrera."
            );
        }
    }

    // Confirmación de cambio de carrera

    private boolean confirmarCambioCarrera(
            String carreraActual,
            String nuevaCarrera
    ) {

        String anterior =
                carreraActual == null
                        || carreraActual.isBlank()
                        ? "Sin carrera registrada"
                        : carreraActual;

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alerta.setTitle(
                "Confirmar cambio de carrera"
        );

        alerta.setHeaderText(
                "¿Deseas cambiar tu carrera universitaria?"
        );

        alerta.setContentText(
                "Carrera actual: " + anterior
                        + "\nNueva carrera: " + nuevaCarrera
                        + "\n\n"
                        + "El catálogo de asignaturas se actualizará "
                        + "según el nuevo plan de estudios."
                        + "\n\n"
                        + "No se eliminarán tus asignaturas, "
                        + "actividades ni calificaciones anteriores."
        );

        ButtonType confirmar = new ButtonType(
                "Confirmar cambio",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelar = new ButtonType(
                "Cancelar",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        alerta.getButtonTypes().setAll(
                confirmar,
                cancelar
        );

        configurarAlerta(alerta);

        Button botonConfirmar = (Button) alerta
                .getDialogPane()
                .lookupButton(confirmar);

        Button botonCancelar = (Button) alerta
                .getDialogPane()
                .lookupButton(cancelar);

        botonConfirmar.setDefaultButton(false);

        botonCancelar.setDefaultButton(true);

        return alerta.showAndWait()
                .filter(confirmar::equals)
                .isPresent();
    }

    // Mostrar mensajes

    private void mostrarMensaje(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);

        alerta.setHeaderText(null);

        alerta.setContentText(mensaje);

        configurarAlerta(alerta);

        alerta.showAndWait();
    }

    // Aplicar el tema a las ventanas de diálogo

    private void configurarAlerta(Alert alerta) {

        if (root.getScene() != null) {

            alerta.initOwner(
                    root.getScene().getWindow()
            );
        }

        alerta.getDialogPane().setMinWidth(480);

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

    // Cargar fotografía

    private void cargarImagen(ImageView imagen) {

        if (rutaFoto != null) {

            File archivo = new File(rutaFoto);

            if (archivo.isFile()) {

                imagen.setImage(
                        new Image(
                                archivo.toURI().toString()
                        )
                );

                return;
            }
        }

        imagen.setImage(null);
    }

    public VBox getRoot() {

        return root;
    }
}