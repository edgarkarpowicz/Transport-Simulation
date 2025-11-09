package com.transporte.simulacion.service;

import com.transporte.simulacion.ai.heuristica.OptimizadorAEstrella;
import com.transporte.simulacion.ai.heuristica.OptimizadorDijkstra;
import com.transporte.simulacion.model.Vehiculo;
import java.util.List;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Programa la llegada periódica de vehículos.
 */
public class GeneradorVehiculos {
    private final ScheduledExecutorService scheduler;
    private final ServiceRegistry registry; // Punto para registrar estaciones

    // Contador de IDs de vehículos
    private final AtomicInteger contador = new AtomicInteger(1);
    
    private final OptimizadorAEstrella optimizadorAEstrella;

    public GeneradorVehiculos(ScheduledExecutorService scheduler,
                              ServiceRegistry registry) {
        this.scheduler = scheduler;
        this.registry = registry;
        // Creamos el optimizador A* con grafo y registry:
        this.optimizadorAEstrella = new OptimizadorAEstrella(registry.obtenerGrafo(), registry);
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

                // *** Usamos A* en lugar de Dijkstra ***
                List<String> rutaAStar = optimizadorAEstrella.calcularRutaAEstrella(origen, destino);
                if (rutaAStar.isEmpty()) {
                    System.err.println("[Generador] No se encontro ruta A* de " 
                            + origen + " a " + destino);
                    // Opcional: fallback a Dijkstra (no lo mostramos aquí)
                } else {
                    v.setRutaAsignada(rutaAStar);
                    System.out.println("[Generador] Ruta A* para " 
                            + v.getId() + ": " + rutaAStar);
                }

                // Entregamos el vehículo a la estación de origen
                registry.entregarVehiculoAEstacion(origen, v);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, intervaloSegundos, TimeUnit.SECONDS);
    }
}
