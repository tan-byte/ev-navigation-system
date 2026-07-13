package navsim.routing;

import navsim.model.City;
import navsim.model.Edge;
import navsim.model.Graph;

import java.util.*;

public class RoutingEngine {
    private final Graph graph;

    public RoutingEngine(Graph graph) {
        this.graph = graph;
    }

    /**
     * Multi-label Dijkstra algorithm to find the optimal path satisfying the range constraint.
     */
    public Label findRoute(City start, City dest, double maxRange, RoutePreference pref) {
        PriorityQueue<Label> pq = new PriorityQueue<>();
        Map<String, List<Label>> frontier = new HashMap<>();

        Label seed = new Label(start, 0, maxRange, null, null, 0);
        pq.add(seed);
        tryAdmit(seed, frontier);

        while (!pq.isEmpty()) {
            Label cur = pq.poll();

            // Stale check: if this label was dominated after it was queued, ignore it
            List<Label> nodeLabels = frontier.get(cur.getCity().getId());
            if (nodeLabels == null || !nodeLabels.contains(cur)) {
                continue;
            }

            // Since priority queue extracts by distance, the first popped label for destination
            // is guaranteed to be the shortest feasible path.
            if (cur.getCity().equals(dest)) {
                return cur;
            }

            for (Edge e : graph.getEdges(cur.getCity().getId())) {
                double w = e.effectiveWeight(pref);
                if (w > cur.getRemainingRange()) {
                    continue; // Out of juice, can't traverse
                }

                // If target city is a charging station, we reset to maximum range
                double newRange = e.getTo().isChargingStation() ? maxRange : cur.getRemainingRange() - w;
                int stops = cur.getChargingStops() + (e.getTo().isChargingStation() ? 1 : 0);

                Label next = new Label(e.getTo(), cur.getDistanceSoFar() + w, newRange, cur, e, stops);
                if (tryAdmit(next, frontier)) {
                    pq.add(next);
                }
            }
        }
        return null; // Unreachable
    }

    private boolean tryAdmit(Label candidate, Map<String, List<Label>> frontier) {
        List<Label> existing = frontier.computeIfAbsent(candidate.getCity().getId(), k -> new ArrayList<>());
        
        // If an existing label dominates candidate, reject it
        for (Label l : existing) {
            if (l.dominates(candidate)) {
                return false;
            }
        }
        
        // Remove labels that are dominated by our candidate
        existing.removeIf(candidate::dominates);
        existing.add(candidate);
        return true;
    }
}
