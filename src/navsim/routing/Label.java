package navsim.routing;

import navsim.model.City;
import navsim.model.Edge;

public class Label implements Comparable<Label> {
    private final City city;
    private final double distanceSoFar;
    private final double remainingRange;
    private final Label parent;
    private final Edge viaEdge;
    private final int chargingStops;

    public Label(City city, double distanceSoFar, double remainingRange, Label parent, Edge viaEdge, int chargingStops) {
        this.city = city;
        this.distanceSoFar = distanceSoFar;
        this.remainingRange = remainingRange;
        this.parent = parent;
        this.viaEdge = viaEdge;
        this.chargingStops = chargingStops;
    }

    public City getCity() { return city; }
    public double getDistanceSoFar() { return distanceSoFar; }
    public double getRemainingRange() { return remainingRange; }
    public Label getParent() { return parent; }
    public Edge getViaEdge() { return viaEdge; }
    public int getChargingStops() { return chargingStops; }

    @Override
    public int compareTo(Label o) {
        return Double.compare(this.distanceSoFar, o.distanceSoFar);
    }

    /**
     * Dominance rule. Label A dominates Label B if A is no worse than B in both
     * distance and range, and strictly better in at least one.
     */
    public boolean dominates(Label other) {
        return distanceSoFar <= other.distanceSoFar
            && remainingRange >= other.remainingRange
            && (distanceSoFar < other.distanceSoFar || remainingRange > other.remainingRange);
    }
}
