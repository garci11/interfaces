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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Map;
import javafx.scene.control.ButtonType;

/**
 * Controlador para la pantalla de resumen final de la comanda
 */
public class ResumenComandaController {

    @FXML
    private Label lblCamarero;

    @FXML
    private Label lblMesa;

    @FXML
    private Label lblNumComensales;

    @FXML
    private VBox vboxPedidos;

    @FXML
    private Label lblTotal;

    @FXML
    private Button btnAnadirComensal;

    private Comanda comanda;

    @FXML
    public void initialize() {
        // La inicialización se completa en initData
    }

    /**
     * Método para recibir datos del controlador anterior
     */
    public void initData(Comanda comanda) {
        this.comanda = comanda;
        actualizarResumen();
    }

    /**
     * Actualiza toda la información del resumen
     */
    private void actualizarResumen() {
        // Información general
        lblCamarero.setText(comanda.getCamarero());
        lblMesa.setText(comanda.getNumeroMesa() + " (" + comanda.getTipoMesa() + ")");
        lblNumComensales.setText(String.valueOf(comanda.getCantidadComensales()));

        // Limpiar pedidos anteriores
        vboxPedidos.getChildren().clear();

        // Mostrar cada pedido
        Map<Integer, Comanda.PedidoComensal> pedidos = comanda.getPedidos();
        for (Map.Entry<Integer, Comanda.PedidoComensal> entry : pedidos.entrySet()) {
            int numComensal = entry.getKey();
            Comanda.PedidoComensal pedido = entry.getValue();

            VBox pedidoBox = crearVistaPedido(numComensal, pedido);
            vboxPedidos.getChildren().add(pedidoBox);
        }

        // Total
        lblTotal.setText(String.format("%.2f€", comanda.calcularTotal()));

        // Bloquear botón si ya hay 4 comensales
        btnAnadirComensal.setDisable(comanda.estaCompleta());
    }

    /**
     * Crea la vista de un pedido individual
     */
    private VBox crearVistaPedido(int numeroComensal, Comanda.PedidoComensal pedido) {
        VBox box = new VBox(8);
        box.setStyle("-fx-background-color: #F5F5F5; -fx-padding: 15; -fx-background-radius: 5;");

        // Título del comensal
        Label titulo = new Label("Comensal " + numeroComensal);
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        // Comida
        Label comidaLabel = new Label("🍔 Comida: " + pedido.getComida());
        Label precioComida = new Label(String.format("   Precio: %.2f€", pedido.getPrecioComida()));
        precioComida.setStyle("-fx-text-fill: #666;");

        // Bebida
        Label bebidaLabel = new Label("🥤 Bebida: " + pedido.getBebida());
        Label precioBebida = new Label(String.format("   Precio: %.2f€", pedido.getPrecioBebida()));
        precioBebida.setStyle("-fx-text-fill: #666;");

        // Forma de pago
        Label pagoLabel = new Label("💳 Forma de Pago: " + pedido.getFormaPago());

        // Subtotal
        Separator separator = new Separator();
        Label subtotalLabel = new Label(String.format("Subtotal: %.2f€", pedido.calcularTotal()));
        subtotalLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        subtotalLabel.setStyle("-fx-text-fill: #4CAF50;");

        box.getChildren().addAll(
                titulo,
                comidaLabel,
                precioComida,
                bebidaLabel,
                precioBebida,
                pagoLabel,
                separator,
                subtotalLabel
        );

        return box;
    }

    @FXML
    private void handleAnadirComensal(ActionEvent event) {
        if (comanda.estaCompleta()) {
            mostrarAlerta("Comanda completa",
                    "Ya se han configurado los 4 comensales máximos.");
            return;
        }

        // Volver a selección de comensal
        navegarASeleccionComensal();
    }

    @FXML
    private void handleProcesar(ActionEvent event) {
        // 1. Configurar la alerta
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Procesar Pedido");
        alert.setHeaderText("¿Desea procesar este pedido?");
        alert.setContentText(String.format(
                "Mesa: %d (%s)\nComensales: %d\nTotal: %.2f€\n\n"
                + "El pedido será enviado a cocina.",
                comanda.getNumeroMesa(),
                comanda.getTipoMesa(),
                comanda.getCantidadComensales(),
                comanda.calcularTotal()));

        // 2. Comparar con ButtonType.OK
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) { // <--- CAMBIO CLAVE
                // 3. Limpiar comanda para el siguiente cliente
                String camarero = comanda.getCamarero();
                comanda.limpiar();
                comanda.setCamarero(camarero);

                // 4. Ejecutar la navegación de vuelta
                navegarASeleccionMesaDesdeProcesar();
            }
        });
    }

    private void navegarASeleccionMesaDesdeProcesar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionMesa.fxml"));
            Parent root = loader.load();

            SeleccionMesaController controller = loader.getController();
            controller.initData(comanda);

            // Obtener Stage desde el VBox principal
            Stage stage = (Stage) vboxPedidos.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Mesa");

            // Mostrar mensaje de éxito DESPUÉS de cambiar la escena
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Pedido Procesado");
            success.setHeaderText("¡Pedido enviado a cocina!");
            success.setContentText("El pedido ha sido procesado correctamente.");
            success.show(); // Usar show() en lugar de showAndWait()

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error al navegar: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar(ActionEvent event) {
        // 1. Crear alerta de advertencia
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Cancelar Comanda");
        alert.setHeaderText("¿Está seguro?");
        alert.setContentText("Se cancelará toda la comanda y se perderán los datos.");

        // 2. CORRECCIÓN: Comparar con ButtonType.OK
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) { // <--- Aquí estaba el fallo
                // 3. Limpiar datos
                String camarero = comanda.getCamarero();
                comanda.limpiar();
                comanda.setCamarero(camarero);

                // 4. Navegar a la pantalla de mesas
                navegarASeleccionMesa();
            }
        });
    }

    private void navegarASeleccionComensal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionComensal.fxml"));
            Parent root = loader.load();

            SeleccionComensalController controller = loader.getController();
            controller.initData(comanda);

            Stage stage = (Stage) lblCamarero.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Comensal");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void navegarASeleccionMesa() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionMesa.fxml"));
            Parent root = loader.load();

            SeleccionMesaController controller = loader.getController();
            controller.initData(comanda);

            // Obtener el Stage desde cualquier nodo de la escena
            Stage stage = (Stage) vboxPedidos.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Mesa");

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error al navegar a Selección de Mesa: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
