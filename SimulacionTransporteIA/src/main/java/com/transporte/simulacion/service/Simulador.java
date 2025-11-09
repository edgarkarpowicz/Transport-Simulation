package com.transporte.simulacion.service;

import com.transporte.simulacion.ai.heuristica.Grafo;
import com.transporte.simulacion.ai.heuristica.OptimizadorDijkstra;
import com.transporte.simulacion.model.Estacion;
import com.transporte.simulacion.util.Configuracion;

import java.util.concurrent.*;

/**
 * Simulador.java
 * Versión final que integra la heurística (Dijkstra) para asignar rutas a cada vehículo.
 */
public class Simulador {

    public static void main(String[] args) {
        // 1. Crear un ScheduledExecutorService con suficientes hilos:
        //    - Uno por estación
        //    - +1 hilo para el Generador de Vehículos
        //    - +1 hilo para el Coordinador de la barrera
        int numEstaciones = Configuracion.NUM_ESTACIONES;
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(numEstaciones + 2);

        // 2. Instanciar ServiceRegistry (que dentro construye el Grafo)
        ServiceRegistry registry = new ServiceRegistry();

        // Ya no necesitamos optimizadorDijkstra ni RL aquí:
        CyclicBarrier barrier = new CyclicBarrier(numEstaciones + 1, () ->
            System.out.println("----- Ciclo de simulacion completado -----")
        );

        // 5. Inicializar y registrar cada Estación:
        //    - Cada estación ejecuta su run() cada 2 segundos
        for (int i = 1; i <= numEstaciones; i++) {
            String nombreEstacion = "Estacion-" + i;
            Estacion estacion = new Estacion(nombreEstacion, barrier, registry);
            registry.registrarEstacion(estacion);

            scheduler.scheduleAtFixedRate(
                estacion,
                0,                // inicio inmediato
                2,                // cada 2 segundos
                TimeUnit.SECONDS
            );
        }

        // 2) Iniciar GeneradorVehiculos con A*
        try {
            GeneradorVehiculos generador = new GeneradorVehiculos(scheduler, registry);
            generador.iniciarGeneracion(Configuracion.INTERVALO_LLEGADA_SEGUNDOS);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }

        // 3) Coordinador de barrera
        scheduler.scheduleAtFixedRate(() -> {
            try {
                barrier.await(); // libera llegada
                barrier.await(); // libera fin de procesamiento
            } catch (InterruptedException | BrokenBarrierException ex) {
                Thread.currentThread().interrupt();
                System.err.println("[Simulador] Error en barrera: " + ex.getMessage());
            }
        }, 0, 4, TimeUnit.SECONDS);

        // 4) Fin de simulación tras X ciclos
        long durTotal = (long) Configuracion.CICLOS_SIMULACION * 4 + 2;
        scheduler.schedule(() -> {
            System.out.println("#### Fin de simulacion ####");
            scheduler.shutdownNow();
        }, durTotal, TimeUnit.SECONDS);
    }
}
