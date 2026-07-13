package navsim;

import navsim.model.*;
import navsim.routing.RoutingEngine;
import navsim.traffic.TrafficSimulator;
import navsim.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Apply clean platform look and feel if available
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // 1. Initialize our Maharashtra map graph structure
        Graph graph = createSampleGraph();

        // 2. Instantiate helper services
        RoutingEngine routingEngine = new RoutingEngine(graph);
        TrafficSimulator trafficSimulator = new TrafficSimulator(graph);

        // 3. Start Java Swing frame on the dispatch queue
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(graph, routingEngine, trafficSimulator);
            frame.setVisible(true);
        });
    }

    private static Graph createSampleGraph() {
        Graph graph = new Graph();

        // Define cities with custom (X, Y) layout for rendering on visual map
        // Format: City(id, name, pixelX, pixelY, isChargingStation)
        graph.addCity(new City("MUM", "Mumbai", 60, 310, false));
        graph.addCity(new City("THA", "Thane", 110, 260, false));
        graph.addCity(new City("PAN", "Panvel", 100, 370, false));
        
        // Charging stops on western/central corridors
        graph.addCity(new City("LON", "Lonavala", 180, 390, true));
        graph.addCity(new City("PUN", "Pune", 260, 410, true));
        graph.addCity(new City("NAS", "Nashik", 200, 160, true));
        
        graph.addCity(new City("DHU", "Dhule", 320, 80, false));
        graph.addCity(new City("AHM", "Ahmednagar", 360, 320, false));
        graph.addCity(new City("SAT", "Satara", 240, 500, false));
        
        // Charging stops on southern/eastern corridors
        graph.addCity(new City("KOL", "Kolhapur", 250, 590, true));
        graph.addCity(new City("SAN", "Sangli", 340, 570, false));
        graph.addCity(new City("SOL", "Solapur", 490, 510, true));
        
        graph.addCity(new City("BEE", "Beed", 450, 340, false));
        graph.addCity(new City("AUR", "Aurangabad", 430, 210, true));
        graph.addCity(new City("JAL", "Jalna", 510, 210, false));
        graph.addCity(new City("LAT", "Latur", 530, 420, false));
        
        // Charging stops on outer eastern corridors
        graph.addCity(new City("NAN", "Nanded", 600, 350, true));
        graph.addCity(new City("AMR", "Amravati", 620, 150, false));
        graph.addCity(new City("NAG", "Nagpur", 730, 130, true));

        // Connect road network (base distances in km)
        // 1. Highways (thick solid blue lines)
        graph.addEdge("THA", "NAS", 140, RoadType.HIGHWAY);
        graph.addEdge("PAN", "LON", 55, RoadType.HIGHWAY);
        graph.addEdge("LON", "PUN", 65, RoadType.HIGHWAY);
        graph.addEdge("PUN", "SAT", 110, RoadType.HIGHWAY);
        graph.addEdge("SAT", "KOL", 120, RoadType.HIGHWAY);
        graph.addEdge("NAS", "DHU", 160, RoadType.HIGHWAY);
        graph.addEdge("AHM", "AUR", 115, RoadType.HIGHWAY);
        graph.addEdge("PUN", "SOL", 250, RoadType.HIGHWAY);
        graph.addEdge("JAL", "AMR", 270, RoadType.HIGHWAY);
        graph.addEdge("AMR", "NAG", 150, RoadType.HIGHWAY);

        // 2. Bypass Roads (dashed teal lines)
        graph.addEdge("THA", "PAN", 30, RoadType.BYPASS);
        graph.addEdge("PUN", "AHM", 120, RoadType.BYPASS);
        graph.addEdge("DHU", "AUR", 150, RoadType.BYPASS);
        graph.addEdge("SAN", "SOL", 185, RoadType.BYPASS);
        graph.addEdge("LAT", "NAN", 140, RoadType.BYPASS);
        graph.addEdge("NAN", "JAL", 165, RoadType.BYPASS);
        graph.addEdge("NAN", "NAG", 270, RoadType.BYPASS);

        // 3. Local Streets (thin gray lines)
        graph.addEdge("MUM", "THA", 35, RoadType.LOCAL_STREET);
        graph.addEdge("MUM", "PAN", 45, RoadType.LOCAL_STREET);
        graph.addEdge("KOL", "SAN", 50, RoadType.LOCAL_STREET);
        graph.addEdge("BEE", "AHM", 125, RoadType.LOCAL_STREET);
        graph.addEdge("AUR", "BEE", 130, RoadType.LOCAL_STREET);
        graph.addEdge("AUR", "JAL", 60, RoadType.LOCAL_STREET);
        graph.addEdge("BEE", "LAT", 130, RoadType.LOCAL_STREET);
        graph.addEdge("LAT", "SOL", 120, RoadType.LOCAL_STREET);

        return graph;
    }
}
