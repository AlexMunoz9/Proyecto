package com.example.demo;

import com.example.demo.dao.CriterioDao;
import com.example.demo.model.Criterio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.GridPane;
import javafx.util.converter.DoubleStringConverter;

import java.util.Optional;

public class CriteriosController {
    @FXML private Button agregar;
    @FXML private Button eliminar;
    @FXML private TableView<Criterio> criterios;
    @FXML private TableColumn<Criterio, String> colNombre;
    @FXML private TableColumn<Criterio, Double> colPeso;

    private final ObservableList<Criterio> listaCriterios = FXCollections.observableArrayList();
    private final CriterioDao criterioDao = new CriterioDao();

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setCellFactory(TextFieldTableCell.forTableColumn());

        colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));
        colPeso.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));

        colNombre.setOnEditCommit(event -> {
            Criterio clase = event.getRowValue();
            String nuevoNombre = event.getNewValue();

            if (clase != null && nuevoNombre != null) {
                String limpio = nuevoNombre.trim();
                if (limpio.isEmpty()) {
                    mostrarAlerta("El nombre no puede estar vacío.");
                    criterios.setItems(getCriterios());
                    return;
                }

                String anterior = clase.getNombre();
                clase.setNombre(limpio);

                try {
                    criterioDao.actualizar(clase);
                    criterios.setItems(getCriterios());
                } catch (Exception e) {
                    clase.setNombre(anterior);
                    criterios.setItems(getCriterios());
                    mostrarAlerta("No se pudo guardar el cambio en la base de datos.");
                }
            }
        });

        colPeso.setOnEditCommit(event -> {
            Criterio clase = event.getRowValue();
            Double nuevoPeso = event.getNewValue();

            if (clase != null && nuevoPeso != null) {
                if (!Double.isFinite(nuevoPeso) || nuevoPeso < 0 || nuevoPeso > 100) {
                    mostrarAlerta("El peso debe estar entre 0 y 100.");
                    criterios.setItems(getCriterios());
                    return;
                }

                double anterior = clase.getPeso();
                clase.setPeso(nuevoPeso);

                try {
                    criterioDao.actualizar(clase);
                    criterios.setItems(getCriterios());
                } catch (Exception e) {
                    clase.setPeso(anterior);
                    criterios.setItems(getCriterios());
                    mostrarAlerta("No se pudo guardar el cambio en la base de datos.");
                }
            }
        });

        criterios.setItems(getCriterios());
    }

    private ObservableList<Criterio> getCriterios() {
        return FXCollections.observableArrayList(criterioDao.listarTodos());
    }



    @FXML
    private void onAgregar() {
        Dialog<Criterio> dialog = new Dialog<>();
        dialog.setTitle("Nueva Clase");
        dialog.setHeaderText("Ingrese los datos necesarios");

        ButtonType btnAceptar = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAceptar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej. Educacion Fisica");

        TextField txtPeso = new TextField();
        txtPeso.setPromptText("Ej. 30");

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Peso:"), 0, 1);
        grid.add(txtPeso, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(boton -> {
            if (boton == btnAceptar) {
                String nombre = txtNombre.getText().trim();
                if (nombre.isEmpty()) {
                    mostrarAlerta("El nombre no puede estar vacío.");
                    return null;
                }
                try {
                    double peso = Double.parseDouble(txtPeso.getText().trim());
                    return new Criterio(nombre, peso);
                } catch (NumberFormatException e) {
                    mostrarAlerta("Ingresa un número válido en peso.");
                    return null;
                }
            }
            return null;
        });

        Optional<Criterio> resultado = dialog.showAndWait();
        resultado.ifPresent(nuevoCriterio -> {
            criterioDao.insertar(nuevoCriterio.getNombre(), nuevoCriterio.getPeso());
            listaCriterios.setAll(criterioDao.listarTodos());
            criterios.setItems(listaCriterios);

            int indice = listaCriterios.size() - 1;
            if (indice >= 0) {
                criterios.getSelectionModel().select(indice);
                criterios.scrollTo(indice);
            }
        });
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Dato inválido");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void onEliminar() {
        Criterio seleccionado = criterios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un criterio para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Seguro que deseas eliminar el criterio \"" + seleccionado.getNombre() + "\"?"
        );

        Optional<ButtonType> opcion = confirmacion.showAndWait();
        if (opcion.isPresent() && opcion.get() == ButtonType.OK) {
            try {
                criterioDao.eliminar(seleccionado);
                criterios.setItems(getCriterios());
                mostrarAlerta("Criterio eliminado con éxito.");
            } catch (Exception e) {
                mostrarAlerta("No se pudo eliminar el criterio. Verifica si está en uso.");
            }
        }
    }
}