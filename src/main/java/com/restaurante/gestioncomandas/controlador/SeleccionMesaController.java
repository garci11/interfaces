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
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador para la pantalla de selección de mesa
 */
public class SeleccionMesaController {
    
    @FXML
    private Label lblCamarero;
    
    @FXML
    private GridPane gridSala;
    
    @FXML
    private GridPane gridTerraza;
    
    private Comanda comanda;
    
    private static final int MESAS_SALA = 12;
    private static final int MESAS_TERRAZA = 6;
    private static final int COLUMNAS = 4;
    
    @FXML
    public void initialize() {
        // La inicialización se completa en initData
    }
    
    /**
     * Método para recibir datos del controlador anterior
     */
    public void initData(Comanda comanda) {
        this.comanda = comanda;
        lblCamarero.setText("Camarero: " + comanda.getCamarero());
        
        // Crear botones de mesas
        crearMesasSala();
        crearMesasTerraza();
    }
    
    private void crearMesasSala() {
        int fila = 0;
        int columna = 0;
        
        for (int i = 1; i <= MESAS_SALA; i++) {
            Button btnMesa = crearBotonMesa(i, "SALA");
            gridSala.add(btnMesa, columna, fila);
            
            columna++;
            if (columna >= COLUMNAS) {
                columna = 0;
                fila++;
            }
        }
    }
    
    private void crearMesasTerraza() {
        int fila = 0;
        int columna = 0;
        
        for (int i = 1; i <= MESAS_TERRAZA; i++) {
            Button btnMesa = crearBotonMesa(i, "TERRAZA");
            gridTerraza.add(btnMesa, columna, fila);
            
            columna++;
            if (columna >= COLUMNAS) {
                columna = 0;
                fila++;
            }
        }
    }
    
    private Button crearBotonMesa(int numero, String tipo) {
        Button btn = new Button("Mesa " + numero);
        btn.setPrefSize(120, 80);
        btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-font-weight: bold; " +
                    "-fx-background-radius: 5;");
        
        // Efecto hover
        btn.setOnMouseEntered(e -> 
            btn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-background-radius: 5;"));
        btn.setOnMouseExited(e -> 
            btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-background-radius: 5;"));
        
        // Acción al seleccionar mesa
        btn.setOnAction(e -> seleccionarMesa(numero, tipo));
        
        return btn;
    }
    
    private void seleccionarMesa(int numero, String tipo) {
        // Limpiar datos anteriores si se vuelve a esta pantalla
        comanda.getPedidos().clear();
        comanda.setNumeroMesa(numero);
        comanda.setTipoMesa(tipo);
        
        // Navegar a selección de comensal
        navegarASeleccionComensal();
    }
    
    private void navegarASeleccionComensal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/SeleccionComensal.fxml"));
            Parent root = loader.load();
            
            // Pasar la comanda al siguiente controlador
            SeleccionComensalController controller = loader.getController();
            controller.initData(comanda);
            
            // Cambiar escena
            Stage stage = (Stage) lblCamarero.getScene().getWindow();
            Scene scene = new Scene(root, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Selección de Comensal");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCerrarSesion(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/restaurante/gestioncomandas/Login.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) lblCamarero.getScene().getWindow();
            Scene scene = new Scene(root, 600, 500);
            stage.setScene(scene);
            stage.setTitle("Inicio de Sesión");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}