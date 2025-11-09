package model;

/**
 * Arista.java
 * -----------------------------------------------------------
 * Representa una arista en el grafo de la red de transporte.
 * Cada arista tiene un destino (nodo al que conecta) y un peso
 * (coste o distancia asociada a la arista).
 * Esta clase es utilizada por el grafo para definir las conexiones
 * entre nodos y por el optimizador A* para calcular rutas óptimas.
 */

public class Arista {
    private final String destino;
    private final double peso;

    public Arista(String destino, double peso) {
        this.destino = destino;
        this.peso = peso;
    }

    public String getDestino() {
        return destino;
    }

    public double getPeso() {
        return peso;
    }
}
