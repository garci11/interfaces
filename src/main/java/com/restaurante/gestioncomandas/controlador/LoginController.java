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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador para la pantalla de login/identificación del camarero
 */
public class LoginController {
    
    @FXML
    private TextField txtCamarero;
    
    @FXML
    private Button btnIniciarSesion;
    
    @FXML
    private Label lblError;
    
    private Comanda comanda;
    
    @FXML
    public void initialize() {
        // Inicializar la comanda
        comanda = new Comanda();
        
        // Listener para limpiar error al escribir
        txtCamarero.textProperty().addListener((obs, oldVal, newVal) -> {
            lblError.setVisible(false);
        });
        
        // Enter para iniciar sesión
        txtCamarero.setOnAction(e -> handleIniciarSesion(null));
    }
    
    @FXML
    private void handleIniciarSesion(ActionEvent event) {
        String nombreCamarero = txtCamarero.getText().trim();
        
        // Validación
        if (nombreCamarero.isEmpty()) {
            mostrarError("Por favor, ingrese su nombre o identificador");
            return;
        }
        
        if (nombreCamarero.length() < 3) {
            mostrarError("El identificador debe tener al menos 3 caracteres");
            return;
        }
        
        // Guardar camarero en la comanda
        comanda.setCamarero(nombreCamarero);
        
        // Navegar a selección de mesa
        navegarASeleccionMesa();
    }
    
    private void navegarASeleccionMesa() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionMesa.fxml"));
            Parent root = loader.load();
            
            // Pasar la comanda al siguiente controlador
            SeleccionMesaController controller = loader.getController();
            controller.initData(comanda);
            
            // Cambiar escena
            Stage stage = (Stage) btnIniciarSesion.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Mesa");
            
        } catch (IOException e) {
            e.printStackTrace();
            mostrarError("Error al cargar la pantalla de selección de mesa");
        }
    }
    
    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
    }
}