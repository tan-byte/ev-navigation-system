package navsim.ui;

import navsim.model.City;
import navsim.model.Edge;
import navsim.model.Graph;
import navsim.model.RoadType;
import navsim.routing.Label;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapPanel extends JPanel {
    private final Graph graph;
    private Label activeRouteLabel;
    
    // Slate/Zinc modern colors
    private static final Color COLOR_BG = new Color(0x18, 0x18, 0x1B);      // Zinc 900
    private static final Color COLOR_CARD = new Color(0x27, 0x27, 0x2A);    // Zinc 800
    private static final Color COLOR_BORDER = new Color(0x3F, 0x3F, 0x46);  // Zinc 700
    private static final Color COLOR_TEXT = new Color(0xF4, 0xF4, 0xF5);    // Zinc 100
    private static final Color COLOR_MUTED = new Color(0xA1, 0xA1, 0xAA);   // Zinc 400
    
    private static final Color COLOR_HIGHWAY = new Color(0x3B, 0x82, 0xF6); // Blue 500
    private static final Color COLOR_BYPASS = new Color(0x14, 0xB8, 0xA6);  // Teal 500
    private static final Color COLOR_LOCAL = new Color(0x71, 0x71, 0x7A);   // Zinc 500
    
    private static final Color COLOR_CHARGER = new Color(0x10, 0xB9, 0x81);  // Emerald 500
    private static final Color COLOR_ROUTE = new Color(0xF5, 0x9E, 0x0B);    // Amber 500

    public MapPanel(Graph graph) {
        this.graph = graph;
        setBackground(COLOR_BG);
        setPreferredSize(new Dimension(800, 650));
    }

    public void setActiveRoute(Label label) {
        this.activeRouteLabel = label;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        
        // Anti-aliasing for premium feel
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Draw background grid lines
        drawGrid(g2);

        // Parse path details from the label
        Set<String> routeCityIds = new HashSet<>();
        Set<String> routeEdgeKeys = new HashSet<>();
        List<City> chargingStops = new ArrayList<>();

        if (activeRouteLabel != null) {
            Label temp = activeRouteLabel;
            while (temp != null) {
                routeCityIds.add(temp.getCity().getId());
                if (temp.getViaEdge() != null) {
                    Edge e = temp.getViaEdge();
                    routeEdgeKeys.add(getEdgeKey(e.getFrom().getId(), e.getTo().getId()));
                }
                
                // If it is a charging station AND has a parent (i.e. we actually stopped/arrived here), record it
                if (temp.getCity().isChargingStation() && temp.getParent() != null) {
                    chargingStops.add(temp.getCity());
                }
                temp = temp.getParent();
            }
        }

        // 1. Draw Edges
        drawEdges(g2, routeEdgeKeys);

        // 2. Draw Cities (Nodes)
        drawCities(g2, routeCityIds, chargingStops);
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(new Color(0x27, 0x27, 0x2A, 70));
        int gap = 50;
        for (int x = 0; x < getWidth(); x += gap) {
            g2.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += gap) {
            g2.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawEdges(Graphics2D g2, Set<String> routeEdgeKeys) {
        Set<String> drawn = new HashSet<>();
        for (City city : graph.getAllCities()) {
            for (Edge edge : graph.getEdges(city.getId())) {
                String key = getEdgeKey(edge.getFrom().getId(), edge.getTo().getId());
                if (drawn.contains(key)) continue;
                drawn.add(key);

                City from = edge.getFrom();
                City to = edge.getTo();
                boolean isRoute = routeEdgeKeys.contains(key);

                // Draw edge line
                if (isRoute) {
                    // Glow effect
                    g2.setColor(new Color(0xF5, 0x9E, 0x0B, 50));
                    g2.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(from.getX(), from.getY(), to.getX(), to.getY());

                    // Solid path line
                    g2.setColor(COLOR_ROUTE);
                    g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(from.getX(), from.getY(), to.getX(), to.getY());
                } else {
                    g2.setColor(getColorForRoad(edge.getRoadType()));
                    g2.setStroke(getStrokeForRoad(edge.getRoadType()));
                    g2.drawLine(from.getX(), from.getY(), to.getX(), to.getY());
                }

                // Live traffic multiplier indicator (small warning marker for heavy traffic)
                double multiplier = edge.trafficMultiplier();
                if (multiplier > 1.5) {
                    int midX = (from.getX() + to.getX()) / 2;
                    int midY = (from.getY() + to.getY()) / 2;
                    g2.setColor(new Color(0xEF, 0x44, 0x44)); // Red warning indicator
                    g2.fillOval(midX - 4, midY - 4, 8, 8);
                }
            }
        }
    }

    private void drawCities(Graphics2D g2, Set<String> routeCityIds, List<City> chargingStops) {
        int radius = 10;
        Font font = new Font("Segoe UI", Font.BOLD, 12);
        g2.setFont(font);

        for (City city : graph.getAllCities()) {
            int cx = city.getX();
            int cy = city.getY();
            boolean isRoute = routeCityIds.contains(city.getId());
            boolean isCharger = city.isChargingStation();

            // Inner circle fill
            if (isCharger) {
                g2.setColor(COLOR_CHARGER);
            } else {
                g2.setColor(COLOR_CARD);
            }
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Draw outer border
            if (isRoute) {
                g2.setColor(COLOR_ROUTE);
                g2.setStroke(new BasicStroke(3.0f));
            } else {
                g2.setColor(COLOR_BORDER);
                g2.setStroke(new BasicStroke(1.5f));
            }
            g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Inner charging icon decoration (simple lightning bolt)
            if (isCharger) {
                g2.setColor(COLOR_BG);
                g2.fillRect(cx - 3, cy - 3, 6, 6);
                g2.setColor(COLOR_TEXT);
                g2.drawLine(cx - 1, cy - 4, cx - 1, cy + 3);
                g2.drawLine(cx - 2, cy - 1, cx + 2, cy - 1);
            }

            // Draw special dashed ring if the vehicle stopped here to charge on route
            if (chargingStops.contains(city)) {
                g2.setColor(COLOR_CHARGER);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{3.0f, 3.0f}, 0));
                g2.drawOval(cx - radius - 5, cy - radius - 5, (radius + 5) * 2, (radius + 5) * 2);
            }

            // Draw label with translucent backing box for high readability
            String label = city.getName();
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(label);
            int tx = cx - textWidth / 2;
            int ty = cy - radius - 6;

            g2.setColor(new Color(0x18, 0x18, 0x1B, 220));
            g2.fillRect(tx - 4, ty - fm.getAscent(), textWidth + 8, fm.getHeight());
            
            g2.setColor(isRoute ? COLOR_ROUTE : COLOR_TEXT);
            g2.drawString(label, tx, ty);
        }
    }

    private String getEdgeKey(String c1, String c2) {
        return c1.compareTo(c2) < 0 ? c1 + ":" + c2 : c2 + ":" + c1;
    }

    private Color getColorForRoad(RoadType type) {
        switch (type) {
            case HIGHWAY: return COLOR_HIGHWAY;
            case BYPASS: return COLOR_BYPASS;
            case LOCAL_STREET:
            default: return COLOR_LOCAL;
        }
    }

    private Stroke getStrokeForRoad(RoadType type) {
        switch (type) {
            case HIGHWAY:
                return new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
            case BYPASS:
                return new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0.0f, new float[]{5.0f, 4.0f}, 0.0f);
            case LOCAL_STREET:
            default:
                return new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        }
    }
}
