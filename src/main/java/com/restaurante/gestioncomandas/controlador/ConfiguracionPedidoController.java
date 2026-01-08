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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para la pantalla de configuración del pedido individual
 */
public class ConfiguracionPedidoController {
    
    @FXML
    private Label lblMesa;
    
    @FXML
    private Label lblComensal;
    
    @FXML
    private ComboBox<String> cmbComida;
    
    @FXML
    private Label lblPrecioComida;
    
    @FXML
    private ComboBox<String> cmbBebida;
    
    @FXML
    private Label lblPrecioBebida;
    
    @FXML
    private RadioButton rbEfectivo;
    
    @FXML
    private RadioButton rbTarjeta;
    
    @FXML
    private RadioButton rbMixto;
    
    @FXML
    private Label lblTotal;
    
    @FXML
    private Label lblError;
    
    @FXML
    private Button btnGuardar;
    
    private Comanda comanda;
    private int numeroComensal;
    
    // Mapas de precios
    private Map<String, Double> preciosComida;
    private Map<String, Double> preciosBebida;
    
    @FXML
    public void initialize() {
        inicializarMenus();
        configurarListeners();
    }
    
    /**
     * Inicializa los menús con opciones y precios
     */
    private void inicializarMenus() {
        // Comidas
        preciosComida = new HashMap<>();
        preciosComida.put("Hamburguesa Clásica", 8.50);
        preciosComida.put("Hamburguesa Doble", 11.00);
        preciosComida.put("Hamburguesa Vegetal", 9.00);
        preciosComida.put("Hot Dog", 6.50);
        preciosComida.put("Nuggets de Pollo (6 uds)", 7.00);
        preciosComida.put("Ensalada César", 8.00);
        preciosComida.put("Patatas Fritas", 3.50);
        preciosComida.put("Alitas de Pollo (8 uds)", 9.50);
        
        cmbComida.setItems(FXCollections.observableArrayList(preciosComida.keySet()));
        
        // Bebidas
        preciosBebida = new HashMap<>();
        preciosBebida.put("Agua Mineral", 1.50);
        preciosBebida.put("Refresco Cola", 2.50);
        preciosBebida.put("Refresco Naranja", 2.50);
        preciosBebida.put("Refresco Limón", 2.50);
        preciosBebida.put("Cerveza", 3.00);
        preciosBebida.put("Zumo Natural", 3.50);
        preciosBebida.put("Batido de Fresa", 4.00);
        preciosBebida.put("Batido de Chocolate", 4.00);
        preciosBebida.put("Café", 1.80);
        
        cmbBebida.setItems(FXCollections.observableArrayList(preciosBebida.keySet()));
    }
    
    /**
     * Configura listeners para actualizar precios
     */
    private void configurarListeners() {
        cmbComida.setOnAction(e -> {
            String seleccion = cmbComida.getValue();
            if (seleccion != null) {
                double precio = preciosComida.get(seleccion);
                lblPrecioComida.setText(String.format("Precio: %.2f€", precio));
                actualizarTotal();
            }
        });
        
        cmbBebida.setOnAction(e -> {
            String seleccion = cmbBebida.getValue();
            if (seleccion != null) {
                double precio = preciosBebida.get(seleccion);
                lblPrecioBebida.setText(String.format("Precio: %.2f€", precio));
                actualizarTotal();
            }
        });
    }
    
    /**
     * Actualiza el total del pedido
     */
    private void actualizarTotal() {
        double total = 0.0;
        
        String comida = cmbComida.getValue();
        if (comida != null) {
            total += preciosComida.get(comida);
        }
        
        String bebida = cmbBebida.getValue();
        if (bebida != null) {
            total += preciosBebida.get(bebida);
        }
        
        lblTotal.setText(String.format("%.2f€", total));
    }
    
    /**
     * Método para recibir datos del controlador anterior
     */
    public void initData(Comanda comanda, int numeroComensal) {
        this.comanda = comanda;
        this.numeroComensal = numeroComensal;
        
        lblMesa.setText("Mesa: " + comanda.getNumeroMesa() + 
                       " (" + comanda.getTipoMesa() + ")");
        lblComensal.setText("Comensal: " + numeroComensal);
    }
    
    @FXML
    private void handleGuardar(ActionEvent event) {
        // Validaciones
        if (cmbComida.getValue() == null) {
            mostrarError("Por favor, seleccione una comida");
            return;
        }
        
        if (cmbBebida.getValue() == null) {
            mostrarError("Por favor, seleccione una bebida");
            return;
        }
        
        // Obtener forma de pago
        String formaPago = obtenerFormaPago();
        
        // Crear pedido
        String comida = cmbComida.getValue();
        double precioComida = preciosComida.get(comida);
        
        String bebida = cmbBebida.getValue();
        double precioBebida = preciosBebida.get(bebida);
        
        Comanda.PedidoComensal pedido = new Comanda.PedidoComensal(
                comida, precioComida, bebida, precioBebida, formaPago);
        
        // Agregar a la comanda
        comanda.agregarPedidoComensal(numeroComensal, pedido);
        
        // Volver a selección de comensal
        navegarASeleccionComensal();
    }
    
    @FXML
    private void handleVolver(ActionEvent event) {
        navegarASeleccionComensal();
    }
    
    private String obtenerFormaPago() {
        if (rbEfectivo.isSelected()) {
            return "EFECTIVO";
        } else if (rbTarjeta.isSelected()) {
            return "TARJETA";
        } else if (rbMixto.isSelected()) {
            return "MIXTO";
        }
        return "EFECTIVO"; // Por defecto
    }
    
    private void navegarASeleccionComensal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionComensal.fxml"));
            Parent root = loader.load();
            
            // Pasar datos al controlador
            SeleccionComensalController controller = loader.getController();
            controller.initData(comanda);
            
            // Cambiar escena
            Stage stage = (Stage) btnGuardar.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Comensal");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
    }
}
