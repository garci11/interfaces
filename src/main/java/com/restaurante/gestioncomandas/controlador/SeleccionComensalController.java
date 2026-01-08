/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurante.gestioncomandas.controlador;

/**
 *
 * @author User
 */
import com.restaurante.gestioncomandas.modelo.Comanda;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import javafx.scene.control.ButtonType;

/**
 * Controlador para la pantalla de selección de comensal
 */
public class SeleccionComensalController {

    @FXML
    private Label lblMesa;

    @FXML
    private Label lblComensales;

    @FXML
    private ListView<String> listComensales;

    @FXML
    private Button btnSiguiente;

    private Comanda comanda;
    private ObservableList<String> comensalesItems;

    @FXML
    public void initialize() {
        comensalesItems = FXCollections.observableArrayList();
        listComensales.setItems(comensalesItems);
    }

    /**
     * Método para recibir datos del controlador anterior
     */
    public void initData(Comanda comanda) {
        this.comanda = comanda;
        actualizarVista();
    }

    private void actualizarVista() {
        lblMesa.setText("Mesa: " + comanda.getNumeroMesa()
                + " (" + comanda.getTipoMesa() + ")");
        lblComensales.setText("Comensales configurados: "
                + comanda.getCantidadComensales() + "/4");

        // Llenar lista de comensales
        comensalesItems.clear();
        for (int i = 1; i <= 4; i++) {
            String estado = comanda.tienePedido(i) ? " ✓ (Configurado)" : "";
            comensalesItems.add("Comensal " + i + estado);
        }
    }

    @FXML
    private void handleSiguiente(ActionEvent event) {
        int selectedIndex = listComensales.getSelectionModel().getSelectedIndex();

        if (selectedIndex == -1) {
            mostrarAlerta("Selección requerida",
                    "Por favor, seleccione un comensal de la lista.");
            return;
        }

        int numeroComensal = selectedIndex + 1;

        // Verificar si ya tiene pedido configurado
        if (comanda.tienePedido(numeroComensal)) {
            mostrarAlerta("Comensal ya configurado",
                    "Este comensal ya tiene su pedido configurado. "
                    + "No es posible editarlo.");
            return;
        }

        // Navegar a configuración de pedido
        navegarAConfiguracionPedido(numeroComensal);
    }

    @FXML
    private void handleVerResumen(ActionEvent event) {
        if (comanda.getCantidadComensales() == 0) {
            mostrarAlerta("Sin pedidos",
                    "Debe configurar al menos un pedido antes de ver el resumen.");
            return;
        }

        navegarAResumen();
    }

    @FXML
    private void handleCancelar(ActionEvent event) {
        // 1. Crear la alerta de confirmación
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancelar Pedido");
        alert.setHeaderText("¿Está seguro?");
        alert.setContentText("Se cancelará toda la comanda y volverá a la selección de mesa.");

        // 2. Usar ButtonType para una comparación segura
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // 3. Limpiar datos de la comanda actual
                String camarero = comanda.getCamarero();
                comanda.limpiar();
                comanda.setCamarero(camarero);

                // 4. Ejecutar la navegación
                navegarASeleccionMesaDesdeCancelar();
            }
        });
    }

    private void navegarASeleccionMesaDesdeCancelar() {
        try {
            // Cargar el FXML de la pantalla de mesas
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionMesa.fxml"));
            Parent root = loader.load();

            // Pasar la comanda (ya limpia) al controlador de mesas
            SeleccionMesaController controller = loader.getController();
            controller.initData(comanda);

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) listComensales.getScene().getWindow();

            // Cambiar la escena en la misma ventana
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Mesa");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error crítico al volver: " + e.getMessage());
        }
    }

    private void navegarAConfiguracionPedido(int numeroComensal) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/ConfiguracionPedido.fxml"));
            Parent root = loader.load();

            // Pasar datos al siguiente controlador
            ConfiguracionPedidoController controller = loader.getController();
            controller.initData(comanda, numeroComensal);

            // Cambiar escena
            Stage stage = (Stage) btnSiguiente.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Configuración del Pedido");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navegarAResumen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/ResumenComanda.fxml"));
            Parent root = loader.load();

            // Pasar datos al siguiente controlador
            ResumenComandaController controller = loader.getController();
            controller.initData(comanda);

            // Cambiar escena
            Stage stage = (Stage) btnSiguiente.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Resumen de Comanda");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navegarASeleccionMesa() {
        navegarASeleccionMesaDesdeCancelar();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
