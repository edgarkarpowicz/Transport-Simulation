package model;

/**
 * Nodo.java
 * -----------------------------------------------------------
 * Representa un nodo en el grafo de la red de transporte.
 * Cada nodo tiene un nombre, una distancia acumulada desde el origen
 * y un nodo previo en la ruta más corta.
 * * Implementa Comparable para ordenar nodos por distancia.
 * Esta clase es utilizada por el optimizador A* para calcular rutas óptimas
 */

public class Nodo implements Comparable<Nodo> {
    private final String nombre;
    private double distancia; // distancia acumulada desde origen
    private String previo;    // nodo previo en la ruta corta

    public Nodo(String nombre) {
        this.nombre = nombre;
        this.distancia = Double.POSITIVE_INFINITY;
        this.previo = null;
    }

    public String getNombre() {
        return nombre;
    }

    public double getDistancia() {
        return distancia;
    }

    public void setDistancia(double distancia) {
        this.distancia = distancia;
    }

    public String getPrevio() {
        return previo;
    }

    public void setPrevio(String previo) {
        this.previo = previo;
    }

    @Override
    public int compareTo(Nodo o) {
        return Double.compare(this.distancia, o.distancia);
    }

    @Override
    public String toString() {
        return nombre + "(" + distancia + ")";
    }
}
