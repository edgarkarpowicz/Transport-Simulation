package service;

import java.util.*;
import model.Arista;
import model.Estacion;
import model.Grafo;
import model.Vehiculo;
import util.Configuracion;

/**
 * ServiceRegistry.java
 * -----------------------------------------------------------
 * Clase que actúa como registro de servicios
 * para gestionar las estaciones y sus interacciones.
 * * Permite registrar estaciones, entregar vehículos,
 * y calcular pesos dinámicos de aristas.
 * * Utiliza un grafo para representar las conexiones
 * entre estaciones y un mapa para gestionar la congestión.
 * Registra todas las estaciones y permite interacción entre ellas.
 */
public class ServiceRegistry {
    private final List<Estacion> estaciones = new ArrayList<>();
    private final Random random = new Random();
    
    private final Grafo grafo = new Grafo();
    
     // Congestión por arista (origen -> (destino -> número de vehículos en ese tramo))
    private final Map<String, Map<String, Integer>> congestiones = new HashMap<>();

    // Coordenadas (x,y) de cada estación, necesarias para la heurística A*
    private final Map<String, double[]> coordenadas = new HashMap<>();

    // Factor que ajusta cuánto la congestión incrementa el peso
    private static final double ALPHA_CONGESTION = 0.5;

    public void registrarEstacion(Estacion e) {
        estaciones.add(e);
    }

    public String obtenerEstacionAleatoria() {
        int idx = random.nextInt(estaciones.size());
        return estaciones.get(idx).getNombre();
    }

    public void entregarVehiculoAEstacion(String nombreEstacion, Vehiculo v) {
        for (Estacion e : estaciones) {
            if (e.getNombre().equals(nombreEstacion)) {
                e.recibirVehiculo(v);
                return;
            }
        }
        System.err.println("[ServiceRegistry] ¡No encontro la estacion '" + nombreEstacion + "'!");
    }

    /**
     * Notificar que un vehículo inicia el tramo (origen→destino): incrementa el contador.
     */
    public synchronized void notificarInicioTramo(String origen, String destino) {
        Map<String, Integer> vecinos = congestiones.get(origen);
        if (vecinos != null && vecinos.containsKey(destino)) {
            vecinos.put(destino, vecinos.get(destino) + 1);
        }
    }

    /**
     * Notificar que un vehículo termina el tramo (origen→destino): decrementa el contador.
     */
    public synchronized void notificarFinTramo(String origen, String destino) {
        Map<String, Integer> vecinos = congestiones.get(origen);
        if (vecinos != null && vecinos.containsKey(destino)) {
            int antes = vecinos.get(destino);
            vecinos.put(destino, Math.max(0, antes - 1));
        }
    }

    /**
     * Calcula el peso dinámico de la arista (origen→destino):
     * pesoDinámico = pesoBase * (1 + ALPHA_CONGESTION * nVehículos).
     */
    public double getPesoDinamico(String origen, String destino) {
        double pesoBase = 0.0;
        for (Arista ar : grafo.getAristas(origen)) {
            if (ar.getDestino().equals(destino)) {
                pesoBase = ar.getPeso();
                break;
            }
        }
        int conteo = congestiones.get(origen).getOrDefault(destino, 0);
        return pesoBase * (1 + ALPHA_CONGESTION * conteo);
    }

    /**
     * Devuelve la lista inmutable de instancias de Estacion (para iterar).
     */
    public List<Estacion> getEstaciones() {
        return Collections.unmodifiableList(estaciones);
    }
    
    
    // En el constructor de ServiceRegistry, o en un método de inicialización:
    public ServiceRegistry() {
        // Construye el grafo con las mismas estaciones registradas:
        // Por cada estacion que registres, haz grafo.agregarNodo(nombre)
        // Y luego conecta con su nodo adyacente con peso (distancia).
        // Por simplicidad, vamos a hacerlo “a mano” aquí, pero podrías cargar desde un archivo:

        for (int i = 1; i <= Configuracion.NUM_ESTACIONES; i++) {
            String nombre = "Estacion-" + i;
            grafo.agregarNodo(nombre);
            
            // Asignamos coordenadas “artificiales” para que A* calcule distancias
            // (en un caso real serían posiciones reales en el mapa)
            switch (i) {
                case 1:  coordenadas.put(nombre, new double[]{0.0, 0.0});  break;
                case 2:  coordenadas.put(nombre, new double[]{5.0, 0.0});  break;
                case 3:  coordenadas.put(nombre, new double[]{0.0, 7.0});  break;
                case 4:  coordenadas.put(nombre, new double[]{5.0, 7.0});  break;
                case 5:  coordenadas.put(nombre, new double[]{10.0, 3.0}); break;
                default: coordenadas.put(nombre, new double[]{i*2.0, i*2.0}); break;
            }

            congestiones.put(nombre, new HashMap<>());
        }
        // Ejemplo de conexiones:
        grafo.agregarArista("Estacion-1", "Estacion-2", 5.0);
        grafo.agregarArista("Estacion-1", "Estacion-3", 7.2);
        grafo.agregarArista("Estacion-2", "Estacion-4", 3.5);
        grafo.agregarArista("Estacion-3", "Estacion-4", 2.4);
        grafo.agregarArista("Estacion-4", "Estacion-5", 4.1);
        // Ajusta pesos según tu topología real.
    }
    
    /**
     * Inserta una arista en el grafo y además inicializa su contador de congestión en 0.
     */
    private void insertarAristaBase(String a, String b, double pesoBase) {
        grafo.agregarArista(a, b, pesoBase);
        congestiones.get(a).put(b, 0);
        congestiones.get(b).put(a, 0);
    }
    
    /**
     * Devuelve las coordenadas (x,y) de la estación solicitada.
     */
    public double[] getCoordenadas(String estacion) {
        return coordenadas.get(estacion);
    }

    public Grafo obtenerGrafo() {
        return grafo;
    }
}
