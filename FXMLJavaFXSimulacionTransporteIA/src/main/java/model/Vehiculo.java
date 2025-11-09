package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Vehiculo.java
 * -----------------------------------------------------------
 * Representa un vehículo que transita por la red.
 * Esta clase es fundamental
 * para simular el comportamiento de los vehículos
 * en la red de transporte inteligente.
 * Permite asignar una ruta específica
 * y acumular métricas de rendimiento
 * como tiempo y energía consumida.
 * Esta información es crucial
 * para optimizar la eficiencia del sistema
 * y mejorar la experiencia del usuario.
 */
public class Vehiculo {
    private final String id;
    private final String estacionOrigen;
    private String estacionDestino;
    private double tiempoRecorrido;      // Acumula tiempo real o estimado
    private double energiaConsumida;     // Para medir eficiencia energética
    private List<String> rutaAsignada = new ArrayList<>();

    public Vehiculo(String id, String origen, String destino) {
        this.id = id;
        this.estacionOrigen = origen;
        this.estacionDestino = destino;
        this.tiempoRecorrido = 0.0;
        this.energiaConsumida = 0.0;
    }
    
    public void setRutaAsignada(List<String> ruta) {
        this.rutaAsignada = ruta;
    }
    
    public List<String> getRutaAsignada() {
        return rutaAsignada;
    }

    public String getId() {
        return id;
    }

    public String getEstacionOrigen() {
        return estacionOrigen;
    }

    public String getEstacionDestino() {
        return estacionDestino;
    }

    public void setEstacionDestino(String destino) {
        this.estacionDestino = destino;
    }

    public double getTiempoRecorrido() {
        return tiempoRecorrido;
    }

    public void addTiempo(double delta) {
        this.tiempoRecorrido += delta;
    }

    public double getEnergiaConsumida() {
        return energiaConsumida;
    }

    public void addEnergia(double delta) {
        this.energiaConsumida += delta;
    }

    @Override
    public String toString() {
        return String.format("Vehiculo[%s -> %s]", estacionOrigen, estacionDestino);
    }
}
