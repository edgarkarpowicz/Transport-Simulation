package service;

import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import model.Vehiculo;
import optimizacion.OptimizadorAEstrellaConIA;

/**
 * GeneradorVehiculos.java
 * -----------------------------------------------------------
 * Clase que se encarga de generar vehículos
 * de forma periódica en la simulación.
 * Esta clase utiliza un ScheduledExecutorService
 * para programar la llegada de vehículos
 * a las estaciones de forma aleatoria.
 * * Utiliza un ServiceRegistry para acceder
 * a las estaciones y al grafo de transporte.
 * * Cada vehículo generado tiene un ID único,
 * un origen y un destino aleatorios
 * dentro de las estaciones registradas.
 * * Además, calcula la ruta óptima entre origen y destino
 * usando el algoritmo A*.
 * * Los vehículos se entregan a la estación de origen
 * Programa la llegada periódica de vehículos.
 */
public class GeneradorVehiculos {
    private final ScheduledExecutorService scheduler;
    private final ServiceRegistry registry; // Punto para Registry de Servicios

    // Contador de IDs de vehículos
    private final AtomicInteger contador = new AtomicInteger(1);
    
    private final OptimizadorAEstrellaConIA optimizadorIA;

    public GeneradorVehiculos(ScheduledExecutorService scheduler,
                              ServiceRegistry registry) {
        this.scheduler = scheduler;
        this.registry = registry;
        // Usar el optimizador IA con RL:
        this.optimizadorIA = new OptimizadorAEstrellaConIA(registry);
    }

    /**
     * Comienza a generar vehículos cada 'intervalo' segundos.
     */
    public void iniciarGeneracion(int intervaloSegundos) {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int id = contador.getAndIncrement();

                // Elegimos origen y destino distintos aleatorios
                String origen = registry.obtenerEstacionAleatoria();
                String destino;
                do {
                    destino = registry.obtenerEstacionAleatoria();
                } while (destino.equals(origen));

                Vehiculo v = new Vehiculo("V-" + id, origen, destino);

                List<String> rutaOptima = optimizadorIA.calcularRutaOptimaConIA(origen, destino);
                if (rutaOptima.isEmpty()) {
                    System.err.println("[Generador] No se encontro ruta IA de " 
                            + origen + " a " + destino);
                } else {
                    v.setRutaAsignada(rutaOptima);
                    System.out.println("[Generador] Ruta IA para " 
                            + v.getId() + ": " + rutaOptima);
                }

                // Entregamos el vehículo a la estación de origen
                registry.entregarVehiculoAEstacion(origen, v);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, intervaloSegundos, TimeUnit.SECONDS);
    }
}
