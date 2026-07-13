package navsim.traffic;

import navsim.model.Edge;
import navsim.model.Graph;
import navsim.model.RoadType;

import java.util.List;
import java.util.Random;

public class TrafficSimulator {
    private final Graph graph;
    private final Random random = new Random();

    public TrafficSimulator(Graph graph) {
        this.graph = graph;
    }

    /**
     * Simulates live telemetry updating the sliding window of traffic speeds.
     * Selects a few random edges and appends a new speed reading.
     */
    public void simulateTrafficUpdate() {
        List<Edge> edges = graph.getAllEdges();
        if (edges.isEmpty()) return;

        // Randomly select 4 to 8 edges to receive new telemetry
        int updatesCount = 4 + random.nextInt(5);
        for (int i = 0; i < updatesCount; i++) {
            Edge e = edges.get(random.nextInt(edges.size()));
            int normalSpeed = getNormalSpeed(e.getRoadType());
            
            double roll = random.nextDouble();
            int simulatedSpeed;
            
            if (roll < 0.60) {
                // 60% chance of standard flow variations (normal traffic)
                simulatedSpeed = normalSpeed - 10 + random.nextInt(16);
            } else if (roll < 0.85) {
                // 25% chance of congestion or jam (low speed)
                simulatedSpeed = 10 + random.nextInt(20);
            } else {
                // 15% chance of clear road (slightly higher speed)
                simulatedSpeed = normalSpeed + random.nextInt(15);
            }
            
            simulatedSpeed = Math.max(10, simulatedSpeed); // Clamp minimum speed
            e.recordSpeed(simulatedSpeed);
        }
    }

    private int getNormalSpeed(RoadType type) {
        switch (type) {
            case HIGHWAY: return 80;
            case BYPASS: return 60;
            case LOCAL_STREET: return 40;
            default: return 50;
        }
    }
}
