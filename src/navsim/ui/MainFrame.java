package navsim.ui;

import navsim.model.Graph;
import navsim.routing.RoutingEngine;
import navsim.traffic.TrafficSimulator;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame(Graph graph, RoutingEngine routingEngine, TrafficSimulator trafficSimulator) {
        setTitle("EV-Aware Constrained Shortest Path Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        MapPanel mapPanel = new MapPanel(graph);
        ControlPanel controlPanel = new ControlPanel(graph, routingEngine, trafficSimulator, mapPanel);

        add(mapPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null); // Center on screen
    }
}
