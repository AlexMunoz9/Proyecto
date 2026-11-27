package com.example.demo.view;

import com.example.demo.dao.UsuarioDao;
import com.example.demo.model.Usuario;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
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

        TextField nombre = new TextField(
                usuario.getNombre()
        );

        TextField carrera = new TextField(
                usuario.getCarrera() == null
                        ? ""
                        : usuario.getCarrera()
        );

        TextField username = new TextField(
                usuario.getUsername()
        );

        username.setEditable(false);

        nombre.setMaxWidth(450);
        carrera.setMaxWidth(450);
        username.setMaxWidth(450);

        Button guardar = new Button(
                "Guardar cambios"
        );

        guardar.setOnAction(e -> {

            try {
                Usuario resultado = dao.actualizarPerfil(
                        usuario.getId(),
                        nombre.getText(),
                        carrera.getText(),
                        rutaFoto
                );

                usuario.setNombre(resultado.getNombre());
                usuario.setCarrera(resultado.getCarrera());
                usuario.setRutaFoto(resultado.getRutaFoto());

                actualizado.accept(usuario);

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Perfil actualizado correctamente."
                ).showAndWait();

            } catch (Exception ex) {

                ex.printStackTrace();

                new Alert(
                        Alert.AlertType.ERROR,
                        "No se pudo actualizar el perfil."
                ).showAndWait();
            }
        });

        root.getChildren().addAll(
                titulo,
                imagen,
                seleccionarFoto,
                eliminarFoto,
                new Label("Nombre completo"),
                nombre,
                new Label("Usuario"),
                username,
                new Label("Carrera universitaria"),
                carrera,
                guardar
        );
    }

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
