package navsim;

import navsim.model.*;
import navsim.routing.*;

import java.util.*;

public class TestRunner {
    public static void main(String[] args) {
        Graph graph = createSampleGraph();
        RoutingEngine engine = new RoutingEngine(graph);

        List<City> cities = new ArrayList<>(graph.getAllCities());
        
        System.out.println("--- SEARCHING FOR ECO MODE DEMO CASES ---");
        
        boolean foundEcoCase = false;
        for (int i = 0; i < cities.size(); i++) {
            for (int j = 0; j < cities.size(); j++) {
                if (i == j) continue;
                City src = cities.get(i);
                City dest = cities.get(j);
                
                // Use a large battery range so range doesn't block routes
                Label routeFast = engine.findRoute(src, dest, 1000.0, RoutePreference.FASTEST);
                Label routeEco = engine.findRoute(src, dest, 1000.0, RoutePreference.ECO);
                
                if (routeFast != null && routeEco != null) {
                    List<String> pathFast = getPathList(routeFast);
                    List<String> pathEco = getPathList(routeEco);
                    
                    if (!pathFast.equals(pathEco)) {
                        System.out.println("FOUND ECO MODE PATH SHIFT CASE!");
                        System.out.println("Source: " + src.getName() + " -> Dest: " + dest.getName());
                        System.out.println("  FASTEST:  " + String.join(" -> ", pathFast) + " (Cost: " + routeFast.getDistanceSoFar() + ")");
                        System.out.println("  ECO Mode: " + String.join(" -> ", pathEco) + " (Cost: " + routeEco.getDistanceSoFar() + ")");
                        System.out.println();
                        foundEcoCase = true;
                        break;
                    }
                }
            }
            if (foundEcoCase) break;
        }
        
        if (!foundEcoCase) System.out.println("No ECO mode path shift case found.");
    }

    private static List<String> getPathList(Label l) {
        List<String> path = new ArrayList<>();
        Label temp = l;
        while (temp != null) {
            path.add(0, temp.getCity().getName());
            temp = temp.getParent();
        }
        return path;
    }

    private static Graph createSampleGraph() {
        Graph graph = new Graph();

        graph.addCity(new City("MUM", "Mumbai", 60, 310, false));
        graph.addCity(new City("THA", "Thane", 110, 260, false));
        graph.addCity(new City("PAN", "Panvel", 100, 370, false));
        graph.addCity(new City("LON", "Lonavala", 180, 390, true));
        graph.addCity(new City("PUN", "Pune", 260, 410, true));
        graph.addCity(new City("NAS", "Nashik", 200, 160, true));
        graph.addCity(new City("DHU", "Dhule", 320, 80, false));
        graph.addCity(new City("AHM", "Ahmednagar", 360, 320, false));
        graph.addCity(new City("SAT", "Satara", 240, 500, false));
        graph.addCity(new City("KOL", "Kolhapur", 250, 590, true));
        graph.addCity(new City("SAN", "Sangli", 340, 570, false));
        graph.addCity(new City("SOL", "Solapur", 490, 510, true));
        graph.addCity(new City("BEE", "Beed", 450, 340, false));
        graph.addCity(new City("AUR", "Aurangabad", 430, 210, true));
        graph.addCity(new City("JAL", "Jalna", 510, 210, false));
        graph.addCity(new City("LAT", "Latur", 530, 420, false));
        graph.addCity(new City("NAN", "Nanded", 600, 350, true));
        graph.addCity(new City("AMR", "Amravati", 620, 150, false));
        graph.addCity(new City("NAG", "Nagpur", 730, 130, true));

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

        graph.addEdge("THA", "PAN", 30, RoadType.BYPASS);
        graph.addEdge("PUN", "AHM", 120, RoadType.BYPASS);
        graph.addEdge("DHU", "AUR", 150, RoadType.BYPASS);
        graph.addEdge("SAN", "SOL", 185, RoadType.BYPASS);
        graph.addEdge("LAT", "NAN", 140, RoadType.BYPASS);
        graph.addEdge("NAN", "JAL", 165, RoadType.BYPASS);
        graph.addEdge("NAN", "NAG", 270, RoadType.BYPASS);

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
