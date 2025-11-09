package model;

import java.util.*;

/**
 * MapaRed.java
 * -----------------------------------------------------------
 * Mapa de la red: nodos con sus vecinos y pesos (distancias/tiempo estimado).
 * Esta clase representa un mapa de la red de transporte,
 * donde cada estación es un nodo y las conexiones entre ellas son aristas con un peso asociado.
 * Permite agregar estaciones, conectar estaciones con un peso específico,
 * y obtener los vecinos de una estación dada.
 * Es fundamental para simular el comportamiento de la red de transporte inteligente,
 * y es utilizada por el optimizador A* para calcular rutas óptimas.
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
