package service;

import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import model.Estacion;
import util.Configuracion;

/**
 * Simulador.java
 * -----------------------------------------------------------
 * Clase que simula el comportamiento de una red de transporte inteligente.
 * Esta clase se encarga de iniciar y gestionar las estaciones,
 * la generación de vehículos y la sincronización de eventos.
 * Utiliza un ScheduledExecutorService para programar tareas periódicas
 * y un CyclicBarrier para sincronizar las estaciones en cada ciclo de simulación.
 * Permite registrar callbacks para eventos de actualización de estaciones
 * y finalización de la simulación.
 * -----------------------------------------------------------
 */
public class Simulador {
    private ScheduledExecutorService scheduler;
    private CyclicBarrier barrier;
    private ServiceRegistry registry;
    private boolean running = false;
    private Runnable onSimulationEnd;
    private java.util.function.Consumer<List<Estacion>> onStationUpdate;

    public void setOnSimulationEnd(Runnable listener) {
        this.onSimulationEnd = listener;
    }

    public void setOnStationUpdate(java.util.function.Consumer<List<Estacion>> listener) {
        this.onStationUpdate = listener;
    }

    public Simulador() {
        // Constructor de Simulador sin parámetros
    }

    public Simulador(ServiceRegistry registry, Runnable onSimulationEnd) {
        this.registry = registry;
        this.onSimulationEnd = onSimulationEnd;
    }

    public void start() {
        if (running) return;
        running = true;
        int numEstaciones = Configuracion.NUM_ESTACIONES;
        scheduler = Executors.newScheduledThreadPool(numEstaciones + 2);
        registry = new ServiceRegistry();
        barrier = new CyclicBarrier(numEstaciones + 1, () -> {
            if (onStationUpdate != null) {
                onStationUpdate.accept(registry.getEstaciones());
            }
            System.out.println("----- Ciclo de Simulacion Completado -----");
        });
        for (int i = 1; i <= numEstaciones; i++) {
            String nombreEstacion = "Estacion-" + i;
            Estacion estacion = new Estacion(nombreEstacion, barrier, registry);
            registry.registrarEstacion(estacion);
            scheduler.scheduleAtFixedRate(
                estacion,
                0,
                2,
                TimeUnit.SECONDS
            );
        }
        try {
            GeneradorVehiculos generador = new GeneradorVehiculos(scheduler, registry);
            generador.iniciarGeneracion(Configuracion.INTERVALO_LLEGADA_SEGUNDOS);
        } catch (Exception e) {
            e.printStackTrace();
            stop();
            return;
        }
        scheduler.scheduleAtFixedRate(() -> {
            try {
                barrier.await();
                barrier.await();
            } catch (InterruptedException | BrokenBarrierException ex) {
                Thread.currentThread().interrupt();
                System.err.println("[Simulador] Error en barrera: " + ex.getMessage());
            }
        }, 0, 4, TimeUnit.SECONDS);
        long durTotal = (long) Configuracion.CICLOS_SIMULACION * 4 + 2;
        scheduler.schedule(() -> {
            System.out.println("#### Fin de Simulacion ####");
            stop();
        }, durTotal, TimeUnit.SECONDS);
    }

    public void stop() {
        if (!running) return;
        running = false;
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        System.out.println("#### Simulacion detenida por el Usuario ####");
        if (onSimulationEnd != null) {
            onSimulationEnd.run();
        }
    }
}
