package com.transporte.simulacion.model;

import com.transporte.simulacion.service.ServiceRegistry;
import java.util.concurrent.BrokenBarrierException;
import com.transporte.simulacion.model.Vehiculo;
import java.util.concurrent.CyclicBarrier;
import java.util.List;

/**
 * Simula una estación como hilo concurrente.
 */
public class Estacion implements Runnable {
    private final String nombre;
    private final CyclicBarrier barrera;
    private final ServiceRegistry registry;
    private Vehiculo vehiculoActual;

    public Estacion(String nombre, CyclicBarrier barrera, ServiceRegistry registry) {
        this.nombre = nombre;
        this.barrera = barrera;
        this.registry = registry;
        this.vehiculoActual = null;
    }

    /**
     * Se asigna un vehículo a esta estación cuando llega.
     */
    public synchronized void recibirVehiculo(Vehiculo v) {
        this.vehiculoActual = v;
        System.out.println("[" + nombre + "] Vehiculo " + v.getId() + " llego.");
    }

    @Override
    public void run() {
        try {
            // --- 1) Espera a que todas las estaciones + coordinador llamen a await() ---
            barrera.await();

            // --- 2) Si hay vehículo en esta estación, lo procesamos ---
            if (vehiculoActual != null) {
                double tiempoEnEstacion = Math.random() * 2; // simula entre 0 y 2s
                Thread.sleep((long) (tiempoEnEstacion * 1000));
                vehiculoActual.addTiempo(tiempoEnEstacion);
                double energiaConsumida = tiempoEnEstacion * 0.5; 
                vehiculoActual.addEnergia(energiaConsumida);

                System.out.println("[" + nombre + "] Proceso vehiculo " 
                        + vehiculoActual.getId() 
                        + " en " + tiempoEnEstacion + "s. Energia consumida: " 
                        + energiaConsumida);

                // --- 3) Decidir si enviar a la próxima estación o finalizar ---
                List<String> ruta = vehiculoActual.getRutaAsignada();
                int idxActual = ruta.indexOf(nombre);
                if (idxActual + 1 < ruta.size()) {
                    String proxima = ruta.get(idxActual + 1);
                    registry.entregarVehiculoAEstacion(proxima, vehiculoActual);
                    System.out.println("[" + nombre + "] Reenvia vehiculo " 
                            + vehiculoActual.getId() 
                            + " a " + proxima + ".");
                } else {
                    // Ya llegó a su destino final:
                    System.out.println("[" + nombre + "] Vehiculo " 
                            + vehiculoActual.getId() 
                            + " completo su viaje.");
                }

                // Limpiamos la referencia para el próximo ciclo
                vehiculoActual = null;
            }

            // --- 4) Segunda llamada a await(): fin de ciclo de esta estación ---
            barrera.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            Thread.currentThread().interrupt();
            System.err.println("[" + nombre + "] interrupcion en barrera: " + e.getMessage());
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setBarrier(CyclicBarrier barrier) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

