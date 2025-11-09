package ubp.doo.fxmljavafxsimulaciontransporteia;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Final - Programación Concurrente
 * Simulación Concurrente de una Red de Transporte Inteligente
 * -----------------------------------------------------------
 * Consignas: Simulación Concurrente de una Red de Transporte Inteligente

    Descripción: Crea una simulación de una red de transporte urbano utilizando ScheduledExecutorService para manejar la llegada y salida de vehículos.

    Requerimientos:

        1. Modela las estaciones como hilos concurrentes.

        2. Utiliza ScheduledExecutorService para simular la llegada de vehículos en intervalos regulares.

        3. Implementa CyclicBarrier para sincronizar el movimiento de los vehículos entre estaciones.

        4. (Aplicación de IA): Optimiza las rutas y tiempos de llegada utilizando IA:

        o Minimizando el tiempo de viaje.

        o Mejorando la eficiencia energética.

    Pistas para aplicar IA:

        · Utiliza Algoritmos de Optimización Heurística (como A* o Dijkstra con IA).

        · Aplica Aprendizaje por Refuerzo Profundo para ajustar rutas en tiempo real.
        
    ------------------------------------------------------------------------------------------------
    RESUMEN PROYECTO:
    ------------------------------------------------------------------------------------------------
    
            1 - Estaciones como Hilos Concurrentes
                - Las Estaciones implementan Runnable.
                - Cada estación actua como un Hilo Independiente usando ScheduledExecutorService.
                - Las Estaciones procesan vehiculos concurentemente con sincronización apropiada.

            2 - ScheduledExecutorService para la llegada de Vehículos
                - Simulador.java usa ScheduledExecutorService para hacer schedule a las Operaciones de las Estaciones.
                - GeneradorVehiculos.java usa scheduleAtFixedRate para generar vehiculos en intervalos regulares.

            3 - CyclicBarrier para Sincronización de Movimiento de Vehiculos
                - Estación.java usa CyclicBarrier para sincronizar Estaciones.
                - Asegura que todas las Estaciones completen procesamiento antes de saltar al siguiente ciclo.

            4 - Optimización de IA
                - OptimizadorAEstrellaConIA.java implementa A* + Reinforcement Learning para optimización avanzada de rutas.
                - ReinforcementLearningAgent.java implementa Q-Learning para aprendizaje continuo de la experiencia.
                - Sirve para minimizar el tiempo de viaje, mejorar la eficiencia energética, y optimizar rutas dinámicamente basándose en datos históricos.

            - Componentes:
            * App.java: JavaFX punto de entrada
            * PrimaryController.java: Controlador de UI para visualización en tiempo real.
            * Simulador.java: Clase que se encarga de la Simulación entera
            * Estación.java: Hilos Concurrentes de Estaciones
            * GeneradorVehiculos.java: Servicio de Generación de Vehiculos
            * OptimizadorAEstrella.java: Optimización mediante IA de las Rutas.
            * ReinforcementLearningAgent.java: Agente de Aprendizaje por Refuerzo
            * ServiceRegistry.java: Clase de Coordinación Central

            - Implementación IA:
            A* + Reinforcement Learning: Optimiza Rutas usando:
            * A* Algoritmo: f(n) = g(n) + h(n) donde g(n) es el costo acumulado y h(n) heurística (distancia euclidiana)
            * Q-Learning: Aprende de la experiencia de rutas previas para mejorar decisiones futuras
            * Múltiples Criterios: Evalúa tiempo, energía y congestión simultáneamente
            * Adaptación Dinámica: Se adapta en base a congestión de la Red y aprende de resultados históricos

            - Se configura el Sistema entero mediante Configuracion.java

 * -----------------------------------------------------------
 * Clase App.java
 * -----------------------------------------------------------
 * Clase que inicializa la aplicación JavaFX y carga la interfaz principal.
 * Esta clase es el punto de entrada de la aplicación
 * y se encarga de configurar la escena y el escenario.
 * Permite cambiar la raíz de la escena
 * mediante el método setRoot,
 * lo que facilita la navegación entre diferentes vistas.
 * * Utiliza FXMLLoader para cargar los archivos FXML
 * y crear la interfaz gráfica de usuario.
 * -----------------------------------------------------------
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 1000, 700);
        stage.setScene(scene);
        stage.setTitle("Simulación Red de Transporte Inteligente");
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}