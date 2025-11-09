package com.transporte.simulacion.model;

import java.util.*;

/**
 * Mapa de la red: nodos con sus vecinos y pesos (distancias/tiempo estimado).
 */
public class MapaRed {
    // Mapa: nombreEstacion -> (vecino -> peso)
    private final Map<String, Map<String, Double>> adyacencias = new HashMap<>();

    public void agregarEstacion(String nombre) {
        adyacencias.putIfAbsent(nombre, new HashMap<>());
    }

    public void conectarEstaciones(String a, String b, double peso) {
        adyacencias.get(a).put(b, peso);
        adyacencias.get(b).put(a, peso);
    }

    public Set<String> getEstaciones() {
        return adyacencias.keySet();
    }

    public Map<String, Double> getVecinos(String estacion) {
        return adyacencias.getOrDefault(estacion, Collections.emptyMap());
    }

    @Override
    public String toString() {
        return adyacencias.toString();
    }
}
