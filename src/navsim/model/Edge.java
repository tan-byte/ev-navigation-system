package navsim.model;

import java.util.ArrayDeque;
import java.util.Deque;
import navsim.routing.RoutePreference;

public class Edge {
    private final City from;
    private final City to;
    private final double baseDistanceKm;
    private final RoadType roadType;
    private final Deque<Integer> recentSpeeds = new ArrayDeque<>();

    public Edge(City from, City to, double baseDistanceKm, RoadType roadType) {
        this.from = from;
        this.to = to;
        this.baseDistanceKm = baseDistanceKm;
        this.roadType = roadType;
        
        // Initialize recent speeds with free-flow speeds for the road classification
        int defaultSpeed = getDefaultSpeed(roadType);
        for (int i = 0; i < 5; i++) {
            recentSpeeds.add(defaultSpeed);
        }
    }

    private int getDefaultSpeed(RoadType type) {
        switch (type) {
            case HIGHWAY: return 80;
            case BYPASS: return 60;
            case LOCAL_STREET: return 40;
            default: return 50;
        }
    }

    public City getFrom() { return from; }
    public City getTo() { return to; }
    public double getBaseDistanceKm() { return baseDistanceKm; }
    public RoadType getRoadType() { return roadType; }
    
    public synchronized Deque<Integer> getRecentSpeeds() { 
        return new ArrayDeque<>(recentSpeeds); 
    }

    public synchronized void recordSpeed(int speed) {
        if (recentSpeeds.size() >= 5) {
            recentSpeeds.removeLast();
        }
        recentSpeeds.addFirst(speed);
    }

    public synchronized double trafficMultiplier() {
        if (recentSpeeds.isEmpty()) return 1.0;
        double sum = 0;
        for (int s : recentSpeeds) {
            sum += s;
        }
        double avg = sum / recentSpeeds.size();
        double freeFlow = getDefaultSpeed(roadType);
        // Slower avg speed -> higher multiplier -> costs more time/energy
        return freeFlow / avg;
    }

    public double effectiveWeight(RoutePreference pref) {
        return baseDistanceKm * trafficMultiplier() * pref.penaltyFor(roadType);
    }
}
