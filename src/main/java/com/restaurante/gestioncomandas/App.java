/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.restaurante.gestioncomandas;


import javafx.application.Application;
import javafx.stage.Stage;
import  com.restaurante.gestioncomandas.util.SceneManager;

public class AppPedidos extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        SceneManager.cambiarEscena("mesa.fxml", "Elegir mesa");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
