package navsim.routing;

import navsim.model.RoadType;

public enum RoutePreference {
    FASTEST,
    HIGHWAY_PREFERRED,
    ECO;

    public double penaltyFor(RoadType type) {
        switch (this) {
            case HIGHWAY_PREFERRED:
                switch (type) {
                    case HIGHWAY: return 1.0;
                    case BYPASS: return 1.3;
                    case LOCAL_STREET: return 2.5; // Heavy penalty to avoid cities/narrow roads
                }
                break;
            case ECO:
                switch (type) {
                    case HIGHWAY: return 1.2;      // Higher speed increases air resistance / EV consumption
                    case BYPASS: return 1.0;       // Steady moderate speed is ideal for range
                    case LOCAL_STREET: return 1.5; // Heavy stop-and-go is inefficient
                }
                break;
            case FASTEST:
            default:
                return 1.0; // Simple base distance modifier
        }
        return 1.0;
    }
}
