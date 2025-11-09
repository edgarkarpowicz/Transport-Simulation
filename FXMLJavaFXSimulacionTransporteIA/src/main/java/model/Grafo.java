package model;

import java.util.*;

/**
 * Grafo.java
 * -----------------------------------------------------------
 * Representa un grafo de transporte
 * donde los nodos son estaciones y las aristas son rutas entre ellas.
 * * Cada arista tiene un peso asociado (tiempo o costo energético).
 * Esta clase permite agregar nodos y aristas,
 * y obtener información sobre las estaciones y sus conexiones.
 * * Es utilizada por el optimizador A* para calcular rutas óptimas
 * entre estaciones.
 * * Implementa un grafo no dirigido (bidireccional) para representar
 * las conexiones entre estaciones de transporte.
 * * Cada estación es un nodo y las conexiones entre ellas son aristas
 * con un peso asociado (tiempo o costo energético).
 * Grafo dirigido/indirecto para rutas: mapa de adyacencias
 */
public class Grafo {
    // nombreNodo -> lista de aristas (vecino y peso)
    private final Map<String, List<Arista>> adyacencias = new HashMap<>();

    public void agregarNodo(String nombre) {
        adyacencias.putIfAbsent(nombre, new ArrayList<>());
    }
    
    /**
     * Agrega una arista bidireccional entre 'origen' y 'destino', 
     * con peso = tiempo o costo energético.
     * IMPORTANTE: 'origen' y 'destino' ya deben haber sido agregados 
     * antes con agregarNodo(nombre).
     */

    public void agregarArista(String origen, String destino, double peso) {
        // Verifica que existan las listas para ambos nodos:
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new IllegalArgumentException(
                "No existe alguno de los nodos: " + origen + " o " + destino +
                ". Debes haber llamado primero a agregarNodo(...) para cada estacion."
            );
        }
        // Agrega la arista de origen -> destino:
        adyacencias.get(origen).add(new Arista(destino, peso));
        // Como es bidireccional, agregamos también destino -> origen:
        adyacencias.get(destino).add(new Arista(origen, peso));
    }

     /**
     * Devuelve todas las estaciones (nombres) hoy en el grafo.
     */
    public Set<String> getNodos() {
        return adyacencias.keySet();
    }

   /**
     * Devuelve el mapa {vecino -> peso} para la estación dada.
     * (Convierte List<Arista> a Map<String,Double> para quien lo necesite.)
     */
    public Map<String, Double> getVecinos(String estacion) {
        Map<String, Double> resultado = new HashMap<>();
        List<Arista> listaDeAristas = adyacencias.get(estacion);
        if (listaDeAristas == null) {
            return Collections.emptyMap();
        }
        for (Arista ar : listaDeAristas) {
            resultado.put(ar.getDestino(), ar.getPeso());
        }
        return resultado;
    }
    
    /**
    * Devuelve la lista de Arista asociada a 'estacion', o una lista vacía si no existe.
    */
   public List<Arista> getAristas(String estacion) {
       List<Arista> lista = adyacencias.get(estacion);
       return (lista != null) ? lista : Collections.emptyList();
   }
    
    @Override
    public String toString() {
        return adyacencias.toString();
    }
}
