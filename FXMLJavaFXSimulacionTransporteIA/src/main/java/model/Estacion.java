package model;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import service.ServiceRegistry;

/**
 * Estacion.java
 * -----------------------------------------------------------
 * Simula una estación como hilo concurrente.
 * Cada estación procesa vehículos que llegan,
 * consumiendo energía y tiempo.
 * Cada estación espera a que todas
 * las estaciones y el coordinador
 * completen su tarea antes de continuar
 * con el siguiente ciclo.
 * Utiliza un CyclicBarrier para sincronizar
 * las estaciones
 * y un ServiceRegistry
 * para gestionar la entrega de vehículos
 * a la siguiente estación.
 */

public class Estacion implements Runnable {
    private final String nombre;
    private final CyclicBarrier barrera;
    private final ServiceRegistry registry;
    private final Queue<Vehiculo> vehiculosEnEstacion = new ConcurrentLinkedQueue<>();
    private volatile boolean running = true;

    public Estacion(String nombre, CyclicBarrier barrera, ServiceRegistry registry) {
        this.nombre = nombre;
        this.barrera = barrera;
        this.registry = registry;
    }

    /**
     * Se asigna un vehículo a esta estación cuando llega.
     */
    public synchronized void recibirVehiculo(Vehiculo v) {
        vehiculosEnEstacion.add(v);
        System.out.println("[" + nombre + "] Vehiculo " + v.getId() + " llego.");
    }

    public void detener() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running) {
                // --- 1) Espera a que todas las estaciones + coordinador llamen a await() ---
                barrera.await();

                // --- 2) Procesar todos los vehículos en la estación ---
                Vehiculo vehiculoActual;
                while ((vehiculoActual = vehiculosEnEstacion.poll()) != null) {
                    List<String> ruta = vehiculoActual.getRutaAsignada();
                    int idxActual = ruta.indexOf(nombre);
                    // Solo procesar si NO es la estación de origen (primer nodo de la ruta)
                    if (idxActual > 0) {
                        double tiempoEnEstacion = Math.random() * 2; // simula entre 0 y 2s
                        Thread.sleep((long) (tiempoEnEstacion * 1000));
                        vehiculoActual.addTiempo(tiempoEnEstacion);
                        double energiaConsumida = tiempoEnEstacion * 0.5;
                        vehiculoActual.addEnergia(energiaConsumida);
                        System.out.println("[" + nombre + "] Proceso vehiculo "
                            + vehiculoActual.getId()
                            + " en " + tiempoEnEstacion + "s. Energia consumida: "
                            + energiaConsumida);
                    } else {
                        System.out.println("[" + nombre + "] Vehiculo " + vehiculoActual.getId() + " inicia su viaje (sin procesamiento en estacion origen).");
                    }

                    // --- 3) Decidir si enviar a la próxima estación o finalizar ---
                    if (idxActual == -1) {
                        System.err.println("[" + nombre + "] ERROR: Estación no encontrada en la ruta del vehículo " + vehiculoActual.getId());
                    } else if (idxActual < ruta.size() - 1) {
                        String proxima = ruta.get(idxActual + 1);
                        registry.entregarVehiculoAEstacion(proxima, vehiculoActual);
                        System.out.println("[" + nombre + "] Vehiculo "
                                + vehiculoActual.getId()
                                + " puesto en " + proxima + ".");
                    } else {
                        // Ya llegó a su destino final:
                        System.out.println("[" + nombre + "] Vehiculo "
                                + vehiculoActual.getId()
                                + " completo su viaje.");
                    }
                }

                // --- 4) Segunda llamada a await(): fin de ciclo de esta estación ---
                barrera.await();
            }
        } catch (InterruptedException | BrokenBarrierException e) {
            Thread.currentThread().interrupt();
            System.err.println("[" + nombre + "] interrupcion en barrera: " + e);
            // NO volver a poner vehículos en la estación si ocurre una excepción de barrera
            // Solo limpiar la cola y salir
        } finally {
            vehiculosEnEstacion.clear();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setBarrier(CyclicBarrier barrier) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Vehiculo getVehiculoActual() {
        // Devuelve el primer vehículo en la cola, o null si no hay ninguno
        return vehiculosEnEstacion.peek();
    }

    public int getCantidadVehiculos() {
        return vehiculosEnEstacion.size();
    }
}

