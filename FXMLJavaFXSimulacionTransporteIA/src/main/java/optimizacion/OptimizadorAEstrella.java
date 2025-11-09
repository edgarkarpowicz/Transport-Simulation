package optimizacion;

import java.util.*;
import model.Arista;
import model.Grafo;
import service.ServiceRegistry;

/**
 * OptimizadorAEstrella.java
 * -----------------------------------------------------------
 * Clase que implementa el algoritmo A* para optimizar rutas
 * en un grafo de transporte.
 * Utiliza un grafo que representa las estaciones y aristas
 * entre ellas, junto con un ServiceRegistry
 * para obtener coordenadas y pesos dinámicos
 * de las aristas.
 * Esta clase es responsable de calcular la ruta óptima
 * entre dos nodos (estaciones) en el grafo,
 * minimizando el coste total
 * basado en la suma de un coste acumulado (g(n))
 * y una heurística (h(n)).
 * Requiere un grafo previamente construido
 * y un ServiceRegistry
 * para acceder a coordenadas y pesos dinámicos
 * de las aristas.
 * -----------------------------------------------------------
 * Optimización de rutas usando A* (Dijkstra + heurística).
 * Calcula la ruta desde 'origen' hasta 'destino' minimizando
 *  f(n) = g(n) + h(n),
 * donde g(n) es el coste acumulado (peso diná­mico si quieres) 
 * y h(n) es la heurística (distancia euclídea a destino).
 */
public class OptimizadorAEstrella {

    private final Grafo grafo;
    private final ServiceRegistry registry;

    public OptimizadorAEstrella(Grafo grafo, ServiceRegistry registry) {
        this.grafo = grafo;
        this.registry = registry;
    }

    /**
     * Estima (heurística) la distancia euclídea desde 'nodo' hasta 'destino'
     * usando las coordenadas de ServiceRegistry.
     */
    private double heuristicaEuclidea(String nodo, String destino) {
        double[] coordN = registry.getCoordenadas(nodo);
        double[] coordD = registry.getCoordenadas(destino);
        // sqrt((x2 - x1)^2 + (y2 - y1)^2)
        double dx = coordN[0] - coordD[0];
        double dy = coordN[1] - coordD[1];
        return Math.sqrt(dx*dx + dy*dy);
    }

    /**
     * Calcula la ruta óptima entre 'origen' y 'destino' usando A*.
     * @return La lista de estaciones en orden desde origen hasta destino.
     *         Si no existe ruta, devuelve lista vacía.
     */
    public List<String> calcularRutaAEstrella(String origen, String destino) {
        // 1) Mapas de costes g(n) y f(n) = g(n) + h(n)
        Map<String, Double> gScore = new HashMap<>();
        Map<String, Double> fScore = new HashMap<>();

        // 2) Inicializar todos los gScore a +∞ y fScore a +∞
        for (String nodo : grafo.getNodos()) {
            gScore.put(nodo, Double.POSITIVE_INFINITY);
            fScore.put(nodo, Double.POSITIVE_INFINITY);
        }
        gScore.put(origen, 0.0);
        fScore.put(origen, heuristicaEuclidea(origen, destino));

        // 3) Cola prioritaria (min-heap) ordenada por fScore
        PriorityQueue<String> openSet = new PriorityQueue<>(Comparator.comparing(fScore::get));
        openSet.add(origen);

        // 4) Map para reconstruir camino: cameFrom[vecino] = nodo desde el que llegamos
        Map<String, String> cameFrom = new HashMap<>();

        while (!openSet.isEmpty()) {
            String actual = openSet.poll();
            if (actual.equals(destino)) {
                // Hemos llegado; reconstruir ruta
                return reconstruirRuta(cameFrom, actual);
            }

            // Para cada vecino de 'actual'
            for (Arista ar : grafo.getAristas(actual)) {
                String vecino = ar.getDestino();

                // 5) Calculamos el coste “tentativo” gTentativo = gScore(actual) + coste(actual→vecino)
                //    Aquí puedes usar peso base o peso dinámico. Usamos peso base para comparación con A* puro.
                //    Si quisieras incluir congestión, reemplázalo por:
                //      double costeDinámico = registry.getPesoDinamico(actual, vecino);
                //      tentativeG = gScore.get(actual) + costeDinámico;
                double costeTramo = registry.getPesoDinamico(actual, vecino);

                double tentativeG = gScore.get(actual) + costeTramo;

                if (tentativeG < gScore.get(vecino)) {
                    // Este camino es mejor
                    cameFrom.put(vecino, actual);
                    gScore.put(vecino, tentativeG);
                    double tentativeF = tentativeG + heuristicaEuclidea(vecino, destino);
                    fScore.put(vecino, tentativeF);

                    // Si el vecino no está en openSet, agrégalo
                    if (!openSet.contains(vecino)) {
                        openSet.add(vecino);
                    }
                }
            }
        }

        // Si vaciamos openSet sin hallar destino, no existe ruta.
        return Collections.emptyList();
    }

    /**
     * Reconstruye la ruta final desde 'origen' (implícito) hasta 'current'.
     * Usa el mapa cameFrom para retroceder.
     */
    private List<String> reconstruirRuta(Map<String, String> cameFrom, String current) {
        LinkedList<String> ruta = new LinkedList<>();
        ruta.addFirst(current);
        while (cameFrom.containsKey(current)) {
            current = cameFrom.get(current);
            ruta.addFirst(current);
        }
        return ruta;
    }
}
