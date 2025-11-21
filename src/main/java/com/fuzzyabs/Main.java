package com.fuzzyabs;

import com.fuzzyabs.controllers.*;
import com.fuzzyabs.simulation.*;
import java.io.IOException;

/**
 * Main demo application
 */
public class Main {
    public static void main(String[] args) {
        // Create simulator
        BrakingSimulator simulator = new BrakingSimulator(0.01);

        // Test scenario parameters
        double initialSpeed = 30.0;      // m/s (~108 km/h)
        double roadFriction = 0.8;       // Good road conditions
        double obstacleDistance = 100;  // m
        double maxTime = 10.0;           // seconds

        System.out.println("=== ABS Braking Simulation ===");
        System.out.println("Initial Speed: " + initialSpeed + " m/s");
        System.out.println("Road Friction: " + roadFriction);
        System.out.println("Obstacle Distance: " + obstacleDistance + " m");
        System.out.println();

        // Test Classical ABS Controller
        System.out.println("--- Classical ABS Controller ---");
        ABSController absController = new ABSController();
        SimulationResult absResult = simulator.simulateBraking(
                absController, initialSpeed, roadFriction, obstacleDistance, maxTime
        );
        printMetrics(absResult.metrics);

        // Export ABS results to CSV
        try {
            absResult.exportToCSV("abs_simulation.csv");
            absResult.exportMetricsToCSV("abs_metrics.csv");
            System.out.println("✓ Exported ABS data to abs_simulation.csv and abs_metrics.csv");
        } catch (IOException e) {
            System.err.println("Error exporting ABS data: " + e.getMessage());
        }

        // Test Fuzzy Logic Controller
        System.out.println("\n--- Fuzzy Logic Controller ---");
        FuzzyBrakeController fuzzyController = new FuzzyBrakeController();
        SimulationResult fuzzyResult = simulator.simulateBraking(
                fuzzyController, initialSpeed, roadFriction, obstacleDistance, maxTime
        );
        printMetrics(fuzzyResult.metrics);

        // Export Fuzzy results to CSV
        try {
            fuzzyResult.exportToCSV("fuzzy_simulation.csv");
            fuzzyResult.exportMetricsToCSV("fuzzy_metrics.csv");
            System.out.println("✓ Exported Fuzzy data to fuzzy_simulation.csv and fuzzy_metrics.csv");
        } catch (IOException e) {
            System.err.println("Error exporting Fuzzy data: " + e.getMessage());
        }

        // Compare results
        System.out.println("\n=== Comparison ===");
        compareMetrics("Stopping Distance",
                absResult.metrics.get("stopping_distance"),
                fuzzyResult.metrics.get("stopping_distance"), "m");
        compareMetrics("Stopping Time",
                absResult.metrics.get("stopping_time"),
                fuzzyResult.metrics.get("stopping_time"), "s");
        compareMetrics("Max Jerk",
                absResult.metrics.get("max_jerk"),
                fuzzyResult.metrics.get("max_jerk"), "m/s³");
        compareMetrics("RMS Acceleration",
                absResult.metrics.get("rms_acceleration"),
                fuzzyResult.metrics.get("rms_acceleration"), "m/s²");

        System.out.println("\n=== CSV Files Generated ===");
        System.out.println("• abs_simulation.csv - Timestep data for ABS controller");
        System.out.println("• abs_metrics.csv - Summary metrics for ABS controller");
        System.out.println("• fuzzy_simulation.csv - Timestep data for Fuzzy controller");
        System.out.println("• fuzzy_metrics.csv - Summary metrics for Fuzzy controller");
    }

    private static void printMetrics(java.util.Map<String, Double> metrics) {
        System.out.printf("Stopping Distance: %.2f m%n", metrics.get("stopping_distance"));
        System.out.printf("Stopping Time: %.2f s%n", metrics.get("stopping_time"));
        System.out.printf("Max Jerk: %.2f m/s³%n", metrics.get("max_jerk"));
        System.out.printf("Average Jerk: %.2f m/s³%n", metrics.get("avg_jerk"));
        System.out.printf("RMS Acceleration: %.2f m/s²%n", metrics.get("rms_acceleration"));
        System.out.printf("Brake Force Variance: %.4f%n", metrics.get("brake_force_variance"));
        System.out.printf("ABS Cycles: %.0f%n", metrics.get("cycle_count"));
    }

    private static void compareMetrics(String name, double abs, double fuzzy, String unit) {
        double diff = fuzzy - abs;
        double percentDiff = (diff / abs) * 100;
        String better = diff < 0 ? "Fuzzy" : "ABS";

        System.out.printf("%s: ABS=%.2f %s, Fuzzy=%.2f %s (%.1f%% diff, %s better)%n",
                name, abs, unit, fuzzy, unit, Math.abs(percentDiff), better);
    }
}