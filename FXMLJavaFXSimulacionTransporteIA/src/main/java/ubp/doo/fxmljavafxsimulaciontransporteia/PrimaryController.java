package ubp.doo.fxmljavafxsimulaciontransporteia;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.concurrent.ExecutorService;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import model.Estacion;
import service.ServiceRegistry;
import service.Simulador;

/**
 * PrimaryController.java
 * -----------------------------------------------------------
 * Controlador de la Interfaz principal de la Simulación de Transporte Inteligente.
 * Este controlador maneja la lógica de la interfaz de usuario,
 * inicializa las estaciones, gestiona el inicio y la detención de la simulación,
 * actualiza la tabla de estaciones y dibuja el grafo de la simulación.
 * Utiliza un ServiceRegistry para registrar y gestionar las estaciones,
 * y un Simulador para manejar la lógica de la simulación.
 * * Contiene métodos para iniciar y detener la simulación,
 * * actualizar la tabla de estaciones y dibujar el grafo de la simulación.
 * * También maneja la salida de texto en un área de texto para mostrar información de la simulación.
 * * Este controlador es responsable de la interacción entre la lógica de la simulación
 * y la interfaz de usuario.
 * -----------------------------------------------------------
 */

public class PrimaryController {
    // Controlador de la Interfaz principal de la Simulación de Transporte Inteligente.
    @FXML private Button startButton;
    @FXML private Button stopButton;
    @FXML private TextArea outputArea;
    @FXML private Canvas graphCanvas;
    @FXML private TableView<StationRow> stationTable;
    @FXML private TableColumn<StationRow, String> colEstacion;
    @FXML private TableColumn<StationRow, Number> colVehiculos;
    @FXML private TableColumn<StationRow, String> colEstado;

    private ExecutorService simExecutor;
    private Simulador simulador;
    private PrintStream originalOut;
    private ObservableList<StationRow> stationData = FXCollections.observableArrayList();
    private ServiceRegistry registry; // Registro que registra todas las estaciones y permite interacción entre ellas.

    // Inicializamos el Controlar y realizamos las Configuraciones Relevantes para el Display adecuado de la UI.
    @FXML
    private void initialize() {
        originalOut = System.out;
        System.setOut(new PrintStream(new OutputStream() {
            @FXML
            public void write(int b) {
                Platform.runLater(() -> outputArea.appendText(String.valueOf((char) b)));
            }
        }, true));
        colEstacion.setCellValueFactory(cellData -> cellData.getValue().estacionProperty());
        colVehiculos.setCellValueFactory(cellData -> cellData.getValue().vehiculosProperty());
        colEstado.setCellValueFactory(cellData -> cellData.getValue().estadoProperty());
        stationTable.setItems(stationData);

        registry = new service.ServiceRegistry();

        int numEstaciones = util.Configuracion.NUM_ESTACIONES;
        java.util.concurrent.CyclicBarrier dummyBarrier = new java.util.concurrent.CyclicBarrier(numEstaciones + 1);
        for (int i = 1; i <= numEstaciones; i++) {
            String nombreEstacion = "Estacion-" + i;
            model.Estacion estacion = new model.Estacion(nombreEstacion, dummyBarrier, registry);
            registry.registrarEstacion(estacion);
        }
        updateStationTable(registry.getEstaciones());
        Platform.runLater(() -> {
            drawGraph(registry);
        });
    }

    @FXML
    private void onStartSimulation() {
        startButton.setDisable(true);
        stopButton.setDisable(false);
        outputArea.clear();
        
        simulador = new Simulador();
        // Se inicializa la Simulación con el Registro de Estaciones y un Listener para la Finalización de la Simulación.
        simulador = new Simulador(registry, this::onSimulationEndUIUpdate);
        simulador.setOnStationUpdate(estaciones -> {
            updateStationTable(estaciones);
            Platform.runLater(() -> drawGraph(registry));
        });
        simExecutor = java.util.concurrent.Executors.newSingleThreadExecutor();
        simExecutor.submit(() -> {
            // Se espera que las Estaciones esten registradas antes de iniciar la simulación.
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            Platform.runLater(() -> drawGraph(registry));
            simulador.start();
        });
        // Iinicializar la Tabla de Estaciones con la Información de las Estaciones Registradas.
        updateStationTable(registry.getEstaciones());
        Platform.runLater(() -> drawGraph(registry));
    }

    @FXML
    private void onStopSimulation() {
        if (simulador != null) {
            simulador.stop();
        }
        // Detener todas las estaciones para evitar reintentos infinitos
        if (registry != null) {
            for (Estacion est : registry.getEstaciones()) {
                est.detener();
            }
        }
        startButton.setDisable(false);
        stopButton.setDisable(true);
        // outputArea.appendText("\n[INFO] Simulación detenida por el usuario.\n");
    }

    private void onSimulationEndUIUpdate() {
        Platform.runLater(() -> {
            startButton.setDisable(false);
            stopButton.setDisable(true);
            // outputArea.appendText("\n[INFO] Simulación finalizada.\n");
        });
    }

    // Actualiza la Tabla de Estaciones con la Información de la Simulación.
    public void updateStationTable(java.util.List<Estacion> estaciones) {
        Platform.runLater(() -> {
            stationData.clear();
            for (Estacion est : estaciones) {
                int vehiculos = est.getCantidadVehiculos();
                String estado = vehiculos > 0 ? "Ocupada" : "Libre";
                stationData.add(new StationRow(est.getNombre(), vehiculos, estado));
            }
        });
    }

    // Dibuja el Grafo de la Simulación en el Canvas.
    private void drawGraph(ServiceRegistry registry) {
        GraphicsContext gc = graphCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, graphCanvas.getWidth(), graphCanvas.getHeight());
        if (registry == null) {
            gc.setFill(javafx.scene.paint.Color.LIGHTGRAY);
            gc.fillRect(0, 0, graphCanvas.getWidth(), graphCanvas.getHeight());
            gc.setFill(javafx.scene.paint.Color.RED);
            gc.fillOval(200, 150, 100, 100);
            gc.setFill(javafx.scene.paint.Color.BLACK);
            gc.fillText("No graph data", 220, 210);
            return;
        }
        var estaciones = registry.getEstaciones();
        var grafo = registry.obtenerGrafo();
        if (estaciones.isEmpty() || grafo.getNodos().isEmpty()) {
            gc.setFill(javafx.scene.paint.Color.LIGHTGRAY);
            gc.fillRect(0, 0, graphCanvas.getWidth(), graphCanvas.getHeight());
            gc.setFill(javafx.scene.paint.Color.RED);
            gc.fillOval(200, 150, 100, 100);
            gc.setFill(javafx.scene.paint.Color.BLACK);
            gc.fillText("No estaciones", 220, 210);
            return;
        }
        java.util.Map<String, double[]> coords = new java.util.HashMap<>();
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;
        for (model.Estacion est : estaciones) {
            double[] c = registry.getCoordenadas(est.getNombre());
            if (c == null) continue;
            minX = Math.min(minX, c[0]);
            minY = Math.min(minY, c[1]);
            maxX = Math.max(maxX, c[0]);
            maxY = Math.max(maxY, c[1]);
        }
        double width = graphCanvas.getWidth() - 100;
        double height = graphCanvas.getHeight() - 100;
        double scaleX = (maxX - minX) == 0 ? 1 : width / (maxX - minX);
        double scaleY = (maxY - minY) == 0 ? 1 : height / (maxY - minY);
        for (model.Estacion est : estaciones) {
            double[] c = registry.getCoordenadas(est.getNombre());
            if (c == null) continue;
            double x = 50 + (c[0] - minX) * scaleX;
            double y = 50 + (c[1] - minY) * scaleY;
            coords.put(est.getNombre(), new double[]{x, y});
        }
        gc.setLineWidth(2);
        gc.setStroke(javafx.scene.paint.Color.GRAY);
        java.util.Set<String> drawnEdges = new java.util.HashSet<>();
        for (String origen : grafo.getNodos()) {
            double[] p1 = coords.get(origen);
            if (p1 == null) continue;
            for (var arista : grafo.getAristas(origen)) {
                String destino = arista.getDestino();
                String edgeKey = origen.compareTo(destino) < 0 ? origen+"-"+destino : destino+"-"+origen;
                double[] p2 = coords.get(destino);
                if (p2 != null && !drawnEdges.contains(edgeKey)) {
                    gc.strokeLine(p1[0], p1[1], p2[0], p2[1]);
                    drawnEdges.add(edgeKey);
                }
            }
        }
        // Se crea un mapa de estaciones y su cantidad de vehiculos.
        java.util.Map<String, Integer> vehiculoMap = new java.util.HashMap<>();
        for (StationRow row : stationData) {
            vehiculoMap.put(row.estacionProperty().get(), row.vehiculosProperty().get());
        }
        for (model.Estacion est : estaciones) {
            double[] pos = coords.get(est.getNombre());
            if (pos == null) continue;
            
            // Se dibuja el circulo de la estacion.
            gc.setFill(javafx.scene.paint.Color.DODGERBLUE);
            gc.fillOval(pos[0]-15, pos[1]-15, 30, 30);
            gc.setStroke(javafx.scene.paint.Color.BLACK);
            gc.strokeOval(pos[0]-15, pos[1]-15, 30, 30);
            
            // Se dibuja el nombre de la estacion.
            gc.setFill(javafx.scene.paint.Color.BLACK);
            gc.fillText(est.getNombre(), pos[0]-20, pos[1]-20);
            
            // Se dibuja el contador de vehiculos.
            int vehiculos = vehiculoMap.getOrDefault(est.getNombre(), 0);
            // Se posiciona el contador en la parte inferior derecha del circulo de la estacion.
            double counterX = pos[0] + 18;
            double counterY = pos[1] + 18;
            
            // Se dibuja el fondo del contador.
            gc.setFill(javafx.scene.paint.Color.ORANGE);
            gc.fillOval(counterX - 12, counterY - 12, 24, 24);
            gc.setStroke(javafx.scene.paint.Color.DARKORANGE);
            gc.setLineWidth(1);
            gc.strokeOval(counterX - 12, counterY - 12, 24, 24);
            
            // Se dibuja el texto del contador.
            gc.setFill(javafx.scene.paint.Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
            String countText = String.valueOf(vehiculos);
            // Se centra el texto en el circulo.
            double textWidth = gc.getFont().getSize() * countText.length() * 0.6;
            double textX = counterX - textWidth / 2;
            double textY = counterY + 4; // Se ajusta para la linea base del texto.
            gc.fillText(countText, textX, textY);
            
            // Se resetea el font a default.
            gc.setFont(javafx.scene.text.Font.font("System", 12));
        }
    }

    // Actualiza el Grafo en base al Registro.
    public void updateGraph() {
        drawGraph(registry);
    }

    // Clase Interna para representar una fila de la tabla de estaciones.
    public static class StationRow {
        private final StringProperty estacion;
        private final IntegerProperty vehiculos;
        private final StringProperty estado;
        public StationRow(String estacion, int vehiculos, String estado) {
            this.estacion = new SimpleStringProperty(estacion);
            this.vehiculos = new SimpleIntegerProperty(vehiculos);
            this.estado = new SimpleStringProperty(estado);
        }
        public StringProperty estacionProperty() { return estacion; }
        public IntegerProperty vehiculosProperty() { return vehiculos; }
        public StringProperty estadoProperty() { return estado; }
    }
}
