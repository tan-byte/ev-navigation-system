package navsim.model;

import java.util.Objects;

public class City {
    private final String id;
    private final String name;
    private final int x; // pixel X coordinate for UI representation
    private final int y; // pixel Y coordinate for UI representation
    private final boolean isChargingStation;

    public City(String id, String name, int x, int y, boolean isChargingStation) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.isChargingStation = isChargingStation;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isChargingStation() { return isChargingStation; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        City city = (City) o;
        return Objects.equals(id, city.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + (isChargingStation ? " [EV Charging]" : "");
    }
}
