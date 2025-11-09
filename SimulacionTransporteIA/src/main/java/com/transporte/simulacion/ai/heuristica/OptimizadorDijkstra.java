/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.transporte.simulacion.ai.heuristica;

import java.util.*;

/**
 * Implementación de Dijkstra para ruta más corta.
 */
public class OptimizadorDijkstra {

    /**
     * Calcula la ruta más corta desde 'origen' hasta 'destino' en el grafo dado.
     * @param grafo Grafo de estaciones.
     * @param origen Nombre de estación de origen.
     * @param destino Nombre de estación destino.
     * @return Lista ordenada de nodos (estaciones) que conforman la ruta.
     */
    public List<String> calcularRutaCorta(Grafo grafo, String origen, String destino) {
        // 1) Inicializar nodos
        Map<String, Nodo> nodos = new HashMap<>();
        for (String nombre : grafo.getNodos()) {
            Nodo n = new Nodo(nombre);
            if (nombre.equals(origen)) {
                n.setDistancia(0.0);
            }
            nodos.put(nombre, n);
        }

        // 2) Cola de prioridad
        PriorityQueue<Nodo> pq = new PriorityQueue<>();
        pq.add(nodos.get(origen));

        while (!pq.isEmpty()) {
            Nodo actual = pq.poll();
            if (actual.getNombre().equals(destino)) {
                break; // llegamos al destino
            }

            // Aquí usamos el nuevo método getAristas()
            for (Arista ar : grafo.getAristas(actual.getNombre())) {
                Nodo vecino = nodos.get(ar.getDestino());
                double nuevaDist = actual.getDistancia() + ar.getPeso();
                if (nuevaDist < vecino.getDistancia()) {
                    vecino.setDistancia(nuevaDist);
                    vecino.setPrevio(actual.getNombre());
                    // Reinsertar para actualizar prioridad
                    pq.remove(vecino);
                    pq.add(vecino);
                }
            }
        }

        // 3) Reconstruir ruta
        LinkedList<String> ruta = new LinkedList<>();
        Nodo paso = nodos.get(destino);
        if (paso.getPrevio() == null && !destino.equals(origen)) {
            return Collections.emptyList(); // No hay camino
        }
        while (paso != null) {
            ruta.addFirst(paso.getNombre());
            String prev = paso.getPrevio();
            paso = (prev != null) ? nodos.get(prev) : null;
        }
        return ruta;
    }
}
