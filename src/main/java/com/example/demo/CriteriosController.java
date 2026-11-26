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

// Controlador de la vista FXML encargada de gestionar los criterios en el TableView
public class CriteriosController {

    // Botón inyectado desde el FXML para agregar un nuevo criterio
    @FXML private Button agregar;

    // Botón inyectado desde el FXML para eliminar el criterio seleccionado
    @FXML private Button eliminar;

    // Tabla que muestra los criterios registrados
    @FXML private TableView<Criterio> criterios;

    // Columna que muestra el nombre del criterio o asignatura
    @FXML private TableColumn<Criterio, String> colNombre;

    // Columna que muestra el peso porcentual del criterio
    @FXML private TableColumn<Criterio, Double> colPeso;

    // Lista observable que respalda los datos mostrados en la tabla
    private final ObservableList<Criterio> listaCriterios = FXCollections.observableArrayList();

    // Objeto DAO para realizar operaciones en la base de datos
    private final CriterioDao criterioDao = new CriterioDao();

    // Se ejecuta automáticamente al cargar el FXML para configurar columnas, edición y datos
    @FXML
    public void initialize() {
        // Vincula la columna con la propiedad "nombre" de Criterio
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        // Permite editar el texto de la celda usando un campo de texto
        colNombre.setCellFactory(TextFieldTableCell.forTableColumn());

        // Vincula la columna con la propiedad "peso" de Criterio
        colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));

        // Permite editar el peso convirtiendo entre texto y Double
        colPeso.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));

        // Maneja lo que ocurre al confirmar la edición del nombre en una celda
        colNombre.setOnEditCommit(event -> {

            // Obtiene el objeto Criterio de la fila editada
            Criterio clase = event.getRowValue();

            // Obtiene el nuevo valor escrito por el usuario
            String nuevoNombre = event.getNewValue();

            if (clase != null && nuevoNombre != null) {
                // Elimina espacios en blanco al inicio y al final
                String limpio = nuevoNombre.trim();

                // Evita guardar un nombre vacío y recarga la tabla desde la base de datos
                if (limpio.isEmpty()) {
                    mostrarAlerta("El nombre no puede estar vacío.");
                    criterios.setItems(getCriterios());
                    return;
                }

                // Guarda el valor anterior por si falla la actualización en base de datos
                String anterior = clase.getNombre();

                // Actualiza el nombre en el objeto en memoria
                clase.setNombre(limpio);

                try {
                    // Guarda el cambio en PostgreSQL y refresca la tabla
                    criterioDao.actualizar(clase);
                    criterios.setItems(getCriterios());
                } catch (Exception e) {
                    // Revierte el cambio en memoria si hubo error y avisa al usuario
                    clase.setNombre(anterior);
                    criterios.setItems(getCriterios());
                    mostrarAlerta("No se pudo guardar el cambio en la base de datos.");
                }
            }
        });

        // Maneja lo que ocurre al confirmar la edición del peso en una celda
        colPeso.setOnEditCommit(event -> {
            // Obtiene el objeto Criterio de la fila editada
            Criterio clase = event.getRowValue();
            // Obtiene el nuevo valor numérico ingresado
            Double nuevoPeso = event.getNewValue();

            if (clase != null && nuevoPeso != null) {
                // Valida que el peso sea un número válido dentro del rango 0 a 100
                if (!Double.isFinite(nuevoPeso) || nuevoPeso < 0 || nuevoPeso > 100) {
                    mostrarAlerta("El peso debe estar entre 0 y 100.");
                    criterios.setItems(getCriterios());
                    return;
                }

                // Guarda el peso anterior por si ocurre un fallo al persistir
                double anterior = clase.getPeso();
                // Actualiza el peso en el objeto en memoria
                clase.setPeso(nuevoPeso);

                try {
                    // Guarda el cambio en PostgreSQL y refresca la tabla
                    criterioDao.actualizar(clase);
                    criterios.setItems(getCriterios());
                } catch (Exception e) {
                    // Revierte el valor en memoria si falla y muestra una alerta
                    clase.setPeso(anterior);
                    criterios.setItems(getCriterios());
                    mostrarAlerta("No se pudo guardar el cambio en la base de datos.");
                }
            }
        });

        // Carga los criterios iniciales desde la base de datos al TableView
        criterios.setItems(getCriterios());
    }

    // Consulta todos los criterios en la base de datos y los devuelve como ObservableList
    private ObservableList<Criterio> getCriterios() {
        return FXCollections.observableArrayList(criterioDao.listarTodos());
    }

    // Abre un diálogo para ingresar un nuevo criterio y guardarlo en la base de datos
    @FXML
    private void onAgregar() {
        // Crea la ventana de diálogo que devolverá un Criterio
        Dialog<Criterio> dialog = new Dialog<>();
        dialog.setTitle("Nueva Clase");
        dialog.setHeaderText("Ingrese los datos necesarios");

        // Define los botones Aceptar y Cancelar del diálogo
        ButtonType btnAceptar = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAceptar, ButtonType.CANCEL);

        // Crea una cuadrícula para organizar etiquetas y campos de entrada
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        // Campo para ingresar el nombre del criterio
        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej. Educacion Fisica");

        // Campo para ingresar el peso porcentual
        TextField txtPeso = new TextField();
        txtPeso.setPromptText("Ej. 30");

        // Agrega las etiquetas y campos de texto al GridPane
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Peso:"), 0, 1);
        grid.add(txtPeso, 1, 1);

        // Coloca el formulario dentro del diálogo
        dialog.getDialogPane().setContent(grid);

        // Valida y convierte los campos en un Criterio al pulsar Aceptar
        dialog.setResultConverter(boton -> {
            if (boton == btnAceptar) {
                String nombre = txtNombre.getText().trim();
                // Verifica que el nombre no esté vacío
                if (nombre.isEmpty()) {
                    mostrarAlerta("El nombre no puede estar vacío.");
                    return null;
                }
                try {
                    // Convierte el texto del peso a double y crea el objeto Criterio
                    double peso = Double.parseDouble(txtPeso.getText().trim());
                    return new Criterio(nombre, peso);
                } catch (NumberFormatException e) {
                    // Informa si el peso no es un número válido
                    mostrarAlerta("Ingresa un número válido en peso.");
                    return null;
                }
            }
            return null;
        });

        // Muestra el diálogo y espera la respuesta del usuario
        Optional<Criterio> resultado = dialog.showAndWait();

        // Si se creó un criterio válido, lo guarda en BD, actualiza la tabla y selecciona la fila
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

    // Muestra una ventana de advertencia modal con el mensaje indicado
    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Dato inválido");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Elimina el criterio seleccionado previa confirmación del usuario
    @FXML
    private void onEliminar() {
        // Obtiene la fila seleccionada actualmente en la tabla
        Criterio seleccionado = criterios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un criterio para eliminar.");
            return;
        }

        // Crea un diálogo de confirmación antes de borrar el registro
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Seguro que deseas eliminar el criterio \"" + seleccionado.getNombre() + "\"?"
        );

        // Ejecuta la eliminación solo si el usuario presiona OK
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