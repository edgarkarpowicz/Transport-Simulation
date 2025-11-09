package optimizacion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import model.Estacion;
import service.ServiceRegistry;

/**
 * ReinforcementLearningAgent.java
 * -----------------------------------------------------------
 * Agente de Aprendizaje por Refuerzo que mejora el algoritmo A*
 * aprendiendo de la experiencia de rutas previas.
 * 
 * Implementa Q-Learning para optimizar:
 * Q-Learning es una Tecnica de Aprendizaje por Refuerzo que aprende la función de valor Q,
 * que mide la calidad de una acción en un estado dado.
 * 
 * - Selección de rutas basada en rendimiento histórico
 * - Predicción de congestión
 * - Optimización de energía
 * - Tiempo de viaje
 * 
 * Este agente mantiene una tabla Q que almacena la calidad
 * de las acciones (selección de rutas) en diferentes estados
 * (condiciones de la red) y aprende continuamente de los resultados.
 * -----------------------------------------------------------
 */
public class ReinforcementLearningAgent {
    
    // Tabla Q: Estado -> (Acción -> Valor Q)
    private final Map<String, Map<String, Double>> qTable = new ConcurrentHashMap<>();
    
    // Parámetros de aprendizaje
    private static final double LEARNING_RATE = 0.1;    // Alpha
    private static final double DISCOUNT_FACTOR = 0.9;  // Gamma
    private static final double EPSILON = 0.1;          // Exploración vs explotación
    
    // Historial de experiencias para aprendizaje
    private final List<RouteExperience> experienceBuffer = new ArrayList<>();
    private static final int MAX_EXPERIENCE_BUFFER = 1000;
    
    // Métricas de rendimiento para recompensas
    private final Map<String, RouteMetrics> routeMetrics = new ConcurrentHashMap<>();
    
    private final ServiceRegistry registry;
    private final OptimizadorAEstrella baseOptimizer;
    
    public ReinforcementLearningAgent(ServiceRegistry registry) {
        this.registry = registry;
        this.baseOptimizer = new OptimizadorAEstrella(registry.obtenerGrafo(), registry);
    }
    
    /**
     * Calcula una ruta optimizada usando A* mejorado con RL
     */
    public List<String> calculateOptimizedRoute(String origin, String destination) {
        // 1. Obtener estado actual de la red
        String currentState = getCurrentNetworkState(origin, destination);
        
        // 2. Generar múltiples rutas candidatas usando A*
        List<List<String>> candidateRoutes = generateCandidateRoutes(origin, destination);
        
        // 3. Seleccionar la mejor ruta usando Q-Learning
        List<String> selectedRoute = selectBestRoute(currentState, candidateRoutes);
        
        // 4. Registrar la decisión para aprendizaje posterior
        registerRouteDecision(currentState, selectedRoute);
        
        return selectedRoute;
    }
    
    /**
     * Obtiene el estado actual de la red (congestión, tiempo, etc.)
     */
    private String getCurrentNetworkState(String origin, String destination) {
        StringBuilder state = new StringBuilder();
        state.append("O:").append(origin).append("_D:").append(destination);
        
        // Incluir información de congestión
        for (Estacion station : registry.getEstaciones()) {
            int vehicles = registry.getEstaciones().stream()
                .filter(e -> e.getNombre().equals(station))
                .findFirst()
                .map(e -> e.getCantidadVehiculos())
                .orElse(0);
            state.append("_").append(station).append(":").append(vehicles);
        }
        
        return state.toString();
    }
    
    /**
     * Genera múltiples rutas candidatas usando variaciones del A*
     */
    private List<List<String>> generateCandidateRoutes(String origin, String destination) {
        List<List<String>> routes = new ArrayList<>();
        
        // Ruta base A*
        List<String> baseRoute = baseOptimizer.calcularRutaAEstrella(origin, destination);
        if (!baseRoute.isEmpty()) {
            routes.add(baseRoute);
        }
        
        // Rutas alternativas con diferentes pesos
        routes.addAll(generateAlternativeRoutes(origin, destination));
        
        return routes;
    }
    
    /**
     * Genera rutas alternativas modificando pesos dinámicamente
     */
    private List<List<String>> generateAlternativeRoutes(String origin, String destination) {
        List<List<String>> alternatives = new ArrayList<>();
        
        // Estrategia 1: Priorizar energía
        alternatives.add(calculateEnergyOptimizedRoute(origin, destination));
        
        // Estrategia 2: Priorizar tiempo
        alternatives.add(calculateTimeOptimizedRoute(origin, destination));
        
        // Estrategia 3: Evitar congestión
        alternatives.add(calculateCongestionAvoidingRoute(origin, destination));
        
        return alternatives.stream()
            .filter(route -> !route.isEmpty())
            .collect(Collectors.toList());
    }
    
    /**
     * Ruta optimizada para energía
     */
    private List<String> calculateEnergyOptimizedRoute(String origin, String destination) {
        // Implementación simplificada - en un caso real usarías un optimizador específico
        return baseOptimizer.calcularRutaAEstrella(origin, destination);
    }
    
    /**
     * Ruta optimizada para tiempo
     */
    private List<String> calculateTimeOptimizedRoute(String origin, String destination) {
        // Implementación simplificada
        return baseOptimizer.calcularRutaAEstrella(origin, destination);
    }
    
    /**
     * Ruta que evita congestión
     */
    private List<String> calculateCongestionAvoidingRoute(String origin, String destination) {
        // Implementación simplificada
        return baseOptimizer.calcularRutaAEstrella(origin, destination);
    }
    
    /**
     * Selecciona la mejor ruta usando Q-Learning
     */
    private List<String> selectBestRoute(String state, List<List<String>> candidateRoutes) {
        if (candidateRoutes.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Exploración vs explotación
        if (Math.random() < EPSILON) {
            // Exploración: selección aleatoria
            return candidateRoutes.get(new Random().nextInt(candidateRoutes.size()));
        }
        
        // Explotación: selección basada en Q-values
        String bestAction = getBestAction(state, candidateRoutes);
        return candidateRoutes.stream()
            .filter(route -> route.toString().equals(bestAction))
            .findFirst()
            .orElse(candidateRoutes.get(0));
    }
    
    /**
     * Obtiene la mejor acción según la tabla Q
     */
    private String getBestAction(String state, List<List<String>> actions) {
        Map<String, Double> stateActions = qTable.getOrDefault(state, new HashMap<>());
        
        String bestAction = null;
        double bestValue = Double.NEGATIVE_INFINITY;
        
        for (List<String> action : actions) {
            String actionKey = action.toString();
            double qValue = stateActions.getOrDefault(actionKey, 0.0);
            
            if (qValue > bestValue) {
                bestValue = qValue;
                bestAction = actionKey;
            }
        }
        
        return bestAction != null ? bestAction : actions.get(0).toString();
    }
    
    /**
     * Registra una decisión de ruta para aprendizaje posterior
     */
    private void registerRouteDecision(String state, List<String> route) {
        String routeKey = route.toString();
        Map<String, Double> stateActions = qTable.computeIfAbsent(state, k -> new HashMap<>());
        stateActions.putIfAbsent(routeKey, 0.0);
    }
    
    /**
     * Actualiza la tabla Q con una nueva experiencia
     */
    public void updateQValue(String state, String action, double reward, String nextState) {
        Map<String, Double> stateActions = qTable.computeIfAbsent(state, k -> new HashMap<>());
        double currentQ = stateActions.getOrDefault(action, 0.0);
        
        // Q-Learning update formula: Q(s,a) = Q(s,a) + α[r + γ*max(Q(s',a')) - Q(s,a)]
        double maxNextQ = getMaxQValue(nextState);
        double newQ = currentQ + LEARNING_RATE * (reward + DISCOUNT_FACTOR * maxNextQ - currentQ);
        
        stateActions.put(action, newQ);
    }
    
    /**
     * Obtiene el máximo valor Q para un estado
     */
    private double getMaxQValue(String state) {
        Map<String, Double> stateActions = qTable.get(state);
        if (stateActions == null || stateActions.isEmpty()) {
            return 0.0;
        }
        return stateActions.values().stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }
    
    /**
     * Registra el resultado de una ruta para aprendizaje
     */
    public void recordRouteResult(String routeId, double travelTime, double energyConsumed, 
                                 double congestionLevel, boolean success) {
        RouteMetrics metrics = new RouteMetrics(travelTime, energyConsumed, congestionLevel, success);
        routeMetrics.put(routeId, metrics);
        
        // Calcular recompensa
        double reward = calculateReward(metrics);
        
        // Actualizar tabla Q si tenemos la experiencia correspondiente
        updateExperienceBuffer(routeId, reward);
    }
    
    /**
     * Calcula la recompensa basada en las métricas de la ruta
     */
    private double calculateReward(RouteMetrics metrics) {
        double reward = 0.0;
        
        // Recompensa por éxito
        if (metrics.success) {
            reward += 10.0;
        } else {
            reward -= 5.0;
        }
        
        // Recompensa por tiempo (menor es mejor)
        reward += 5.0 / (1.0 + metrics.travelTime);
        
        // Recompensa por energía (menor es mejor)
        reward += 3.0 / (1.0 + metrics.energyConsumed);
        
        // Penalización por congestión
        reward -= metrics.congestionLevel * 2.0;
        
        return reward;
    }
    
    /**
     * Actualiza el buffer de experiencias
     */
    private void updateExperienceBuffer(String routeId, double reward) {
        // En una implementación completa, aquí actualizarías la tabla Q
        // con la experiencia almacenada
        
        if (experienceBuffer.size() >= MAX_EXPERIENCE_BUFFER) {
            experienceBuffer.remove(0);
        }
        
        // Simulación de actualización de Q-value
        // En una implementación real, necesitarías almacenar el estado y acción originales
    }
    
    /**
     * Entrena el agente con datos históricos
     */
    public void trainOnHistoricalData(List<RouteExperience> historicalData) {
        for (RouteExperience experience : historicalData) {
            updateQValue(experience.state, experience.action, experience.reward, experience.nextState);
        }
    }
    
    /**
     * Obtiene estadísticas del aprendizaje
     */
    public Map<String, Object> getLearningStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("qTableSize", qTable.size());
        stats.put("totalExperiences", experienceBuffer.size());
        stats.put("averageQValue", calculateAverageQValue());
        return stats;
    }
    
    /**
     * Calcula el valor Q promedio
     */
    private double calculateAverageQValue() {
        return qTable.values().stream()
            .flatMapToDouble(actions -> actions.values().stream().mapToDouble(Double::doubleValue))
            .average()
            .orElse(0.0);
    }
    
    /**
     * Clase interna para almacenar métricas de ruta
     */
    public static class RouteMetrics {
        public final double travelTime;
        public final double energyConsumed;
        public final double congestionLevel;
        public final boolean success;
        
        public RouteMetrics(double travelTime, double energyConsumed, 
                          double congestionLevel, boolean success) {
            this.travelTime = travelTime;
            this.energyConsumed = energyConsumed;
            this.congestionLevel = congestionLevel;
            this.success = success;
        }
    }
    
    /**
     * Clase interna para almacenar experiencias de aprendizaje
     */
    public static class RouteExperience {
        public final String state;
        public final String action;
        public final double reward;
        public final String nextState;
        
        public RouteExperience(String state, String action, double reward, String nextState) {
            this.state = state;
            this.action = action;
            this.reward = reward;
            this.nextState = nextState;
        }
    }
} 