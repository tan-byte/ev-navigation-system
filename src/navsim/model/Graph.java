package navsim.model;

import java.util.*;

public class Graph {
    private final Map<String, City> cities = new HashMap<>();
    private final Map<String, List<Edge>> adjacency = new HashMap<>();

    public void addCity(City city) {
        cities.put(city.getId(), city);
        adjacency.putIfAbsent(city.getId(), new ArrayList<>());
    }

    public void addEdge(String fromId, String toId, double distanceKm, RoadType type) {
        City from = cities.get(fromId);
        City to = cities.get(toId);
        if (from == null || to == null) {
            throw new IllegalArgumentException("City not found for edge: " + fromId + " -> " + toId);
        }
        
        // Navigation routes are generally bi-directional
        Edge edge1 = new Edge(from, to, distanceKm, type);
        Edge edge2 = new Edge(to, from, distanceKm, type);
        
        adjacency.get(fromId).add(edge1);
        adjacency.get(toId).add(edge2);
    }

    public City getCity(String id) {
        return cities.get(id);
    }

    public Collection<City> getAllCities() {
        return cities.values();
    }

    public List<Edge> getEdges(String cityId) {
        return adjacency.getOrDefault(cityId, Collections.emptyList());
    }

    public List<Edge> getAllEdges() {
        List<Edge> allEdges = new ArrayList<>();
        for (List<Edge> edges : adjacency.values()) {
            allEdges.addAll(edges);
        }
        return allEdges;
    }
}
