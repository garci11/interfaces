/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.restaurante.gestioncomandas.modelo;
/**
 *
 * @author User
 */

import java.util.HashMap;
import java.util.Map;

/**
 * Clase modelo que representa una comanda completa del restaurante.
 * Almacena información del camarero, mesa y pedidos de hasta 4 comensales.
 */
public class Comanda {

    private String camarero;
    private int numeroMesa;
    private String tipoMesa; // "SALA" o "TERRAZA"
    private Map<Integer, PedidoComensal> pedidos; // Key: número de comensal (1-4)

    public Comanda() {
        this.pedidos = new HashMap<>();
    }

    // Getters y Setters
    public String getCamarero() {
        return camarero;
    }

    public void setCamarero(String camarero) {
        this.camarero = camarero;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public String getTipoMesa() {
        return tipoMesa;
    }

    public void setTipoMesa(String tipoMesa) {
        this.tipoMesa = tipoMesa;
    }

    public Map<Integer, PedidoComensal> getPedidos() {
        return pedidos;
    }

    /**
     * Agrega o actualiza el pedido de un comensal específico
     */
    public void agregarPedidoComensal(int numeroComensal, PedidoComensal pedido) {
        if (numeroComensal >= 1 && numeroComensal <= 4) {
            pedidos.put(numeroComensal, pedido);
        }
    }

    /**
     * Obtiene el pedido de un comensal específico
     */
    public PedidoComensal getPedidoComensal(int numeroComensal) {
        return pedidos.get(numeroComensal);
    }

    /**
     * Verifica si un comensal ya tiene pedido configurado
     */
    public boolean tienePedido(int numeroComensal) {
        return pedidos.containsKey(numeroComensal);
    }

    /**
     * Retorna la cantidad de comensales que ya tienen pedido
     */
    public int getCantidadComensales() {
        return pedidos.size();
    }

    /**
     * Verifica si ya se completaron los 4 comensales
     */
    public boolean estaCompleta() {
        return pedidos.size() == 4;
    }

    /**
     * Limpia todos los datos de la comanda
     */
    public void limpiar() {
        pedidos.clear();
        camarero = null;
        numeroMesa = 0;
        tipoMesa = null;
    }

    /**
     * Calcula el total de la comanda
     */
    public double calcularTotal() {
        return pedidos.values().stream()
                .mapToDouble(PedidoComensal::calcularTotal)
                .sum();
    }

    @Override
    public String toString() {
        return "Comanda{" +
                "camarero='" + camarero + '\'' +
                ", mesa=" + numeroMesa +
                ", tipo=" + tipoMesa +
                ", comensales=" + pedidos.size() +
                '}';
    }

    /**
     * Clase interna que representa el pedido individual de un comensal
     */
    public static class PedidoComensal {
        private String comida;
        private double precioComida;
        private String bebida;
        private double precioBebida;
        private String formaPago; // "EFECTIVO", "TARJETA", "MIXTO"

        public PedidoComensal() {
        }

        public PedidoComensal(String comida, double precioComida,
                            String bebida, double precioBebida, String formaPago) {
            this.comida = comida;
            this.precioComida = precioComida;
            this.bebida = bebida;
            this.precioBebida = precioBebida;
            this.formaPago = formaPago;
        }

        // Getters y Setters
        public String getComida() {
            return comida;
        }

        public void setComida(String comida) {
            this.comida = comida;
        }

        public double getPrecioComida() {
            return precioComida;
        }

        public void setPrecioComida(double precioComida) {
            this.precioComida = precioComida;
        }

        public String getBebida() {
            return bebida;
        }

        public void setBebida(String bebida) {
            this.bebida = bebida;
        }

        public double getPrecioBebida() {
            return precioBebida;
        }

        public void setPrecioBebida(double precioBebida) {
            this.precioBebida = precioBebida;
        }

        public String getFormaPago() {
            return formaPago;
        }

        public void setFormaPago(String formaPago) {
            this.formaPago = formaPago;
        }

        public double calcularTotal() {
            return precioComida + precioBebida;
        }

        @Override
        public String toString() {
            return String.format("Comida: %s (%.2f€) | Bebida: %s (%.2f€) | Pago: %s | Total: %.2f€",
                    comida, precioComida, bebida, precioBebida, formaPago, calcularTotal());
        }
    }
}