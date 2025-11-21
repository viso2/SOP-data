package com.fuzzyabs.simulation;


import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

public class SimulationResult {
    public List<VehicleState> history;
    public List<Double> times;
    public List<Double> brakeForces;
    public Map<String, Double> metrics;

    public SimulationResult(List<VehicleState> history, List<Double> times,
                            List<Double> brakeForces, Map<String, Double> metrics) {
        this.history = history;
        this.times = times;
        this.brakeForces = brakeForces;
        this.metrics = metrics;
    }

    /**
     * Export simulation history to CSV file
     */
    public void exportToCSV(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write header
            writer.println("time,speed,distance,slip,grip,position,acceleration,brake_force");

            // Write data rows
            for (int i = 0; i < history.size() && i < times.size(); i++) {
                double brakeForce = i < brakeForces.size() ? brakeForces.get(i) : 0.0;
                writer.println(history.get(i).toCSVRow(times.get(i), brakeForce));
            }
        }
    }

    /**
     * Export metrics to CSV file
     */
    public void exportMetricsToCSV(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write header
            writer.println("metric,value");

            // Write metrics
            for (Map.Entry<String, Double> entry : metrics.entrySet()) {
                writer.printf("%s,%.6f%n", entry.getKey(), entry.getValue());
            }
        }
    }
}