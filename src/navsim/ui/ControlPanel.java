package navsim.ui;
import navsim.model.City;
import navsim.model.Edge;
import navsim.model.Graph;
import navsim.routing.Label;
import navsim.routing.RoutePreference;
import navsim.routing.RoutingEngine;
import navsim.traffic.TrafficSimulator;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class ControlPanel extends JPanel {
    private final Graph graph;
    private final RoutingEngine routingEngine;
    private final TrafficSimulator trafficSimulator;
    private final MapPanel mapPanel;
    private final JComboBox<String> sourceCombo;
    private final JComboBox<String> destCombo;
    private final JTextField batteryField;
    private final JComboBox<RoutePreference> preferenceCombo;
    private final JTextArea logArea;
    private final JButton findRouteButton;
    private final JButton trafficButton;
    public ControlPanel(Graph graph, RoutingEngine routingEngine, TrafficSimulator trafficSimulator, MapPanel mapPanel) {
        this.graph = graph;
        this.routingEngine = routingEngine;
        this.trafficSimulator = trafficSimulator;
        this.mapPanel = mapPanel;
        setLayout(new BorderLayout());
        setBackground(new Color(0x27, 0x27, 0x2A)); // Zinc 800 dark gray
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(320, 650));
        // Form panel for dropdowns and input fields
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(new Color(0x27, 0x27, 0x2A));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.weightx = 1.0;
        // Fetch alphabetically sorted list of city names
        List<String> cityNames = new ArrayList<>();
        for (City city : graph.getAllCities()) {
            cityNames.add(city.getName());
        }
        Collections.sort(cityNames);
        String[] citiesArray = cityNames.toArray(new String[0]);
        // Input Styling
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color textColor = new Color(0xF4, 0xF4, 0xF5); // Zinc 100
        // Source selection
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel sourceLbl = new JLabel("Start Location:");
        sourceLbl.setFont(labelFont);
        sourceLbl.setForeground(textColor);
        formPanel.add(sourceLbl, gbc);
        gbc.gridy = 1;
        sourceCombo = new JComboBox<>(citiesArray);
        styleCombo(sourceCombo);
        formPanel.add(sourceCombo, gbc);
        // Destination selection
        gbc.gridy = 2;
        JLabel destLbl = new JLabel("Destination:");
        destLbl.setFont(labelFont);
        destLbl.setForeground(textColor);
        formPanel.add(destLbl, gbc);
        gbc.gridy = 3;
        destCombo = new JComboBox<>(citiesArray);
        if (citiesArray.length > 1) {
            destCombo.setSelectedIndex(1); // select another city by default
        }
        styleCombo(destCombo);
        formPanel.add(destCombo, gbc);
        // Battery limitation input
        gbc.gridy = 4;
        JLabel batteryLbl = new JLabel("EV Range limit (km):");
        batteryLbl.setFont(labelFont);
        batteryLbl.setForeground(textColor);
        formPanel.add(batteryLbl, gbc);
        gbc.gridy = 5;
        batteryField = new JTextField("150");
        styleField(batteryField);
        formPanel.add(batteryField, gbc);
        // Road preferences choice
        gbc.gridy = 6;
        JLabel prefLbl = new JLabel("Routing Preference:");
        prefLbl.setFont(labelFont);
        prefLbl.setForeground(textColor);
        formPanel.add(prefLbl, gbc);
        gbc.gridy = 7;
        preferenceCombo = new JComboBox<>(RoutePreference.values());
        styleCombo(preferenceCombo);
        formPanel.add(preferenceCombo, gbc);
        // Actions
        gbc.gridy = 8;
        gbc.insets = new Insets(12, 4, 6, 4);
        findRouteButton = new JButton("Calculate Shortest Route");
        styleBtn(findRouteButton, new Color(0x3B, 0x82, 0xF6), Color.WHITE);
        formPanel.add(findRouteButton, gbc);
        gbc.gridy = 9;
        gbc.insets = new Insets(6, 4, 6, 4);
        trafficButton = new JButton("Simulate Live Traffic");
        styleBtn(trafficButton, new Color(0x10, 0xB9, 0x81), Color.WHITE);
        formPanel.add(trafficButton, gbc);
        add(formPanel, BorderLayout.NORTH);
        // Output results console
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(0x18, 0x18, 0x1B)); // Zinc 900
        logArea.setForeground(new Color(0x34, 0xD3, 0x99)); // Emerald green text
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBackground(new Color(0x27, 0x27, 0x2A));
        scrollPane.getViewport().setBackground(new Color(0x18, 0x18, 0x1B));
        
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0x3F, 0x3F, 0x46)), 
                "Console Logs", 
                TitledBorder.LEADING, 
                TitledBorder.TOP, 
                labelFont, 
                textColor);
        scrollPane.setBorder(tb);
        
        add(scrollPane, BorderLayout.CENTER);
        // Listeners
        findRouteButton.addActionListener(e -> calculateAndRenderRoute());
        trafficButton.addActionListener(e -> perturbTraffic());
        logArea.setText("EV-Aware routing console initialized.\nChoose cities & range, then click 'Calculate Shortest Route'.");
    }
    private void calculateAndRenderRoute() {
        String fromName = (String) sourceCombo.getSelectedItem();
        String toName = (String) destCombo.getSelectedItem();
        if (fromName == null || toName == null || fromName.equals(toName)) {
            logArea.setText("Error: Source and Destination must be distinct cities.");
            mapPanel.setActiveRoute(null);
            return;
        }
        double batteryRange;
        try {
            batteryRange = Double.parseDouble(batteryField.getText().trim());
            if (batteryRange <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            logArea.setText("Error: EV range must be a valid positive float/integer.");
            mapPanel.setActiveRoute(null);
            return;
        }
        City start = getCityByName(fromName);
        City dest = getCityByName(toName);
        RoutePreference pref = (RoutePreference) preferenceCombo.getSelectedItem();
        logArea.setText("Invoking multi-label Dijkstra Engine...\n");
        long startMs = System.currentTimeMillis();
        Label route = routingEngine.findRoute(start, dest, batteryRange, pref);
        long endMs = System.currentTimeMillis();
        if (route == null) {
            logArea.append("\n❌ FEASIBLE ROUTE UNREACHABLE!");
            logArea.append("\nNo route exists that connects these cities without depleting your battery range (" + batteryRange + " km).");
            mapPanel.setActiveRoute(null);
        } else {
            mapPanel.setActiveRoute(route);
            logRouteDetails(route, batteryRange, (endMs - startMs));
        }
    }
    private void perturbTraffic() {
        trafficSimulator.simulateTrafficUpdate();
        logArea.setText("🚦 Simulated telemetry updated traffic speeds!\n");
        logArea.append("Weights are dynamically adjusted based on Deque sliding windows.\n");
        logArea.append("Red warning dots on the map mark congested segments.\n\n");
        logArea.append("Click 'Calculate Shortest Route' to run routing query again.");
    }
    private void logRouteDetails(Label destinationLabel, double range, long duration) {
        List<Label> path = new ArrayList<>();
        Label l = destinationLabel;
        while (l != null) {
            path.add(0, l); // reverse to start->end order
            l = l.getParent();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("✅ ROUTE FOUND IN ").append(duration).append(" ms\n");
        sb.append("===================================\n");
        sb.append("Total Route Weight: ").append(String.format("%.2f", destinationLabel.getDistanceSoFar())).append("\n");
        sb.append("Charging Stops: ").append(destinationLabel.getChargingStops()).append("\n");
        sb.append("Current Battery Limit: ").append(range).append(" km\n");
        sb.append("===================================\n\n");
        sb.append("STEPS & DIRECTIONS:\n");
        double totalDistance = 0.0;
        for (int i = 0; i < path.size(); i++) {
            Label step = path.get(i);
            sb.append(String.format("%d. %s", (i + 1), step.getCity().getName()));
            if (step.getCity().isChargingStation() && i > 0) {
                sb.append(" 🔌 [CHARGING STATION: Battery replenished to ").append(range).append(" km]");
            }
            sb.append("\n");
            if (step.getViaEdge() != null) {
                Edge edge = step.getViaEdge();
                totalDistance += edge.getBaseDistanceKm();
                double avgSpeed = edge.getRecentSpeeds().stream()
                        .mapToInt(Integer::intValue)
                        .average().orElse(60.0);
                sb.append("   ⤷ Road Type: ").append(edge.getRoadType()).append("\n")
                  .append("     Distance: ").append(edge.getBaseDistanceKm()).append(" km\n")
                  .append("     Traffic Factor: ").append(String.format("%.2f", edge.trafficMultiplier()))
                  .append(" (Rolling Avg: ").append(String.format("%.1f", avgSpeed)).append(" km/h)\n");
            }
        }
        sb.append("\nTotal Actual Road Distance: ").append(String.format("%.1f", totalDistance)).append(" km\n");
        logArea.setText(sb.toString());
    }
    private City getCityByName(String name) {
        for (City c : graph.getAllCities()) {
            if (c.getName().equalsIgnoreCase(name)) return c;
        }
        return null;
    }
    private void styleCombo(JComboBox<?> combo) {
        Color bg = new Color(0x18, 0x18, 0x1B);
        Color fg = new Color(0xF4, 0xF4, 0xF5);
        Color border = new Color(0x3F, 0x3F, 0x46);
        Color selectedBg = new Color(0x3B, 0x82, 0xF6);

        combo.setBackground(bg);
        combo.setForeground(fg);
        combo.setOpaque(true);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setMaximumRowCount(8);

        UIManager.put("ComboBox.background", bg);
        UIManager.put("ComboBox.foreground", fg);
        UIManager.put("ComboBox.selectionBackground", selectedBg);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.buttonBackground", bg);
        UIManager.put("ComboBox.buttonHighlight", border);
        UIManager.put("ComboBox.buttonShadow", border);
        UIManager.put("ComboBox.buttonDarkShadow", border);
        UIManager.put("ComboBox.disabledBackground", bg);
        UIManager.put("ComboBox.disabledForeground", fg);

        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setOpaque(true);
                setBackground(isSelected ? selectedBg : bg);
                setForeground(isSelected ? Color.WHITE : fg);
                setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                if (list != null) {
                    list.setBackground(bg);
                    list.setForeground(fg);
                    list.setSelectionBackground(selectedBg);
                    list.setSelectionForeground(Color.WHITE);
                }
                return this;
            }
        });

        Component editorComponent = combo.getEditor().getEditorComponent();
        if (editorComponent != null) {
            editorComponent.setBackground(bg);
            editorComponent.setForeground(fg);
            if (editorComponent instanceof JComponent) {
                ((JComponent) editorComponent).setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            }
            if (editorComponent instanceof JTextField) {
                ((JTextField) editorComponent).setCaretColor(fg);
            }
        }
    }
    private void styleField(JTextField field) {
        field.setBackground(new Color(0x18, 0x18, 0x1B));
        field.setForeground(new Color(0xF4, 0xF4, 0xF5));
        field.setCaretColor(new Color(0xF4, 0xF4, 0xF5));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3F, 0x3F, 0x46)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }
    private void styleBtn(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker()),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}