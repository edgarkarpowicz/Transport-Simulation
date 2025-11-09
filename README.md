# Intelligent Transport Network Simulation

A concurrent Java application that simulates an intelligent urban transport network using JavaFX for visualization and AI algorithms for route optimization.

## 📋 Overview

This project implements a real-time simulation of an urban transport network where multiple stations operate concurrently, vehicles move between stations, and AI-powered algorithms optimize routes based on travel time, energy efficiency, and network congestion.

## ✨ Features

- **Concurrent Station Management**: Each station operates as an independent thread using `ScheduledExecutorService`
- **Synchronized Vehicle Movement**: Uses `CyclicBarrier` to synchronize vehicle movements between stations
- **AI-Powered Route Optimization**: Combines A* algorithm with Reinforcement Learning (Q-Learning) for intelligent routing
- **Real-time Visualization**: JavaFX-based UI displaying live station status and vehicle movements
- **Dynamic Adaptation**: System learns from historical data to improve future routing decisions

## 🏗️ Architecture

### Core Components

- **App.java**: JavaFX application entry point
- **PrimaryController.java**: UI controller for real-time visualization
- **Simulador.java**: Main simulation orchestrator
- **Estacion.java**: Concurrent station threads
- **GeneradorVehiculos.java**: Vehicle generation service
- **ServiceRegistry.java**: Central coordination service

### AI Implementation

#### A* Algorithm
- Cost function: `f(n) = g(n) + h(n)`
  - `g(n)`: Accumulated cost from start to current node
  - `h(n)`: Heuristic (Euclidean distance to destination)

#### Q-Learning (Reinforcement Learning)
- Learns from previous route experiences
- Updates decision-making based on:
  - Travel time
  - Energy efficiency
  - Network congestion
- Continuous improvement through historical data analysis

### Model Classes

- **Grafo.java**: Graph data structure for network representation
- **Nodo.java**: Node (station) representation
- **Arista.java**: Edge (connection) between stations
- **Vehiculo.java**: Vehicle entity with routing information
- **MapaRed.java**: Network map manager

## 🚀 Getting Started

### Prerequisites

- Java JDK 11 or higher
- Maven 3.6+
- JavaFX 13

### Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/intelligent-transport-simulation.git
cd intelligent-transport-simulation
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn javafx:run
```

## ⚙️ Configuration

The simulation can be configured through `Configuracion.java`:

- `NUM_ESTACIONES`: Number of stations in the network (default: 5)
- `INTERVALO_LLEGADA_SEGUNDOS`: Vehicle arrival interval in seconds (default: 3)
- `CICLOS_SIMULACION`: Number of simulation cycles (default: 10)

## 🧠 AI Optimization Features

### Multi-Criteria Evaluation
The system evaluates routes based on:
- **Travel Time**: Minimizes total journey duration
- **Energy Efficiency**: Optimizes for fuel/energy consumption
- **Congestion**: Considers current network load

### Adaptive Learning
- Tracks historical route performance
- Adjusts routing strategies based on outcomes
- Improves decision-making over time

## 🛠️ Technologies Used

- **Java 11**: Core programming language
- **JavaFX 13**: GUI framework
- **Maven**: Build and dependency management
- **ScheduledExecutorService**: Concurrent task scheduling
- **CyclicBarrier**: Thread synchronization
- **A* Algorithm**: Pathfinding optimization
- **Q-Learning**: Reinforcement learning implementation

## 📊 Project Structure

```
FXMLJavaFXSimulacionTransporteIA/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── model/           # Data models (Graph, Station, Vehicle)
│   │   │   ├── optimizacion/    # AI optimization algorithms
│   │   │   ├── service/         # Core services (Simulator, Registry)
│   │   │   ├── ubp/doo/         # UI and controllers
│   │   │   └── util/            # Configuration utilities
│   │   └── resources/           # FXML files and resources
│   └── test/                    # Unit tests
├── pom.xml                      # Maven configuration
└── README.md                    # This file
```

## 🎯 Use Cases

This simulation demonstrates:
- Concurrent programming patterns in Java
- Real-time system synchronization
- AI-based optimization in dynamic environments
- Visual representation of complex systems

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📝 License

This project is available for educational purposes.

## 👥 Authors

- Edgar Karpowicz & Tomas Molina

## 🙏 Acknowledgments

- Concurrent Programming Course
- JavaFX Community
- AI and Machine Learning references

---

**Note**: This is an educational project demonstrating concurrent programming and AI optimization techniques in a transport simulation context.
