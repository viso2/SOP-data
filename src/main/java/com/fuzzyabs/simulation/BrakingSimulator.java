package com.fuzzyabs.simulation;

import com.fuzzyabs.controllers.*;
import java.util.*;

/**
 * Vehicle state for simulation
 */
class VehicleState {
    public double speed;        // m/s
    public double distance;     // m
    public double slip;         // 0-1
    public double grip;         // 0-1
    public double position;     // m
    public double acceleration; // m/s²

    public VehicleState(double speed, double distance, double slip,
                        double grip, double position, double acceleration) {
        this.speed = speed;
        this.distance = distance;
        this.slip = slip;
        this.grip = grip;
        this.position = position;
        this.acceleration = acceleration;
    }

    public VehicleState copy() {
        return new VehicleState(speed, distance, slip, grip, position, acceleration);
    }

    public String toCSVRow(double time, double brakeForce) {
        return String.format(Locale.US, "%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f",
                time, speed, distance, slip, grip, position, acceleration, brakeForce);
    }
}

/**
 * Simple braking simulation
 */
public class BrakingSimulator {
    private double dt;  // time step

    public BrakingSimulator(double dt) {
        this.dt = dt;
    }

    public BrakingSimulator() {
        this(0.01);
    }

    /**
     * Simulate braking scenario
     */
    public SimulationResult simulateBraking(
            Object controller,
            double initialSpeed,
            double roadFriction,
            double obstacleDistance,
            double maxTime) {

        // Initialize
        VehicleState state = new VehicleState(
                initialSpeed,
                obstacleDistance,
                0.0,
                roadFriction,
                0.0,
                0.0
        );

        List<VehicleState> history = new ArrayList<>();
        List<Double> times = new ArrayList<>();
        List<Double> accelerations = new ArrayList<>();
        List<Double> jerks = new ArrayList<>();
        List<Double> brakeForces = new ArrayList<>();

        history.add(state.copy());
        times.add(0.0);

        double time = 0.0;
        double prevAccel = 0.0;

        while (time < maxTime && state.speed > 0.1) {
            // Compute brake force based on controller type
            double brakeForce;
            if (controller instanceof FuzzyBrakeController) {
                FuzzyBrakeController fuzzyController = (FuzzyBrakeController) controller;
                brakeForce = fuzzyController.computeBrakeForce(
                        state.speed, state.distance, state.slip, state.grip
                );
            } else {  // ABSController
                ABSController absController = (ABSController) controller;
                brakeForce = absController.computeBrakeForce(state.slip);
            }

            brakeForces.add(brakeForce);

            // Physics simulation
            double maxDecel = roadFriction * 9.82;  // Maximum deceleration
            double decel = brakeForce * maxDecel;

            // Update slip (simplified model)
            state.slip = Math.min(brakeForce * 0.3, 0.9);

            // Update velocity and position
            state.acceleration = -decel;
            state.speed = Math.max(0, state.speed + state.acceleration * dt);
            state.position += state.speed * dt;
            state.distance = Math.max(0, obstacleDistance - state.position);

            // Record metrics
            accelerations.add(Math.abs(state.acceleration));
            if (accelerations.size() > 1) {
                double jerk = Math.abs(state.acceleration - prevAccel) / dt;
                jerks.add(jerk);
            }
            prevAccel = state.acceleration;

            time += dt;
            history.add(state.copy());
            times.add(time);
        }

        // Calculate metrics
        Map<String, Double> metrics = new HashMap<>();
        metrics.put("stopping_distance", state.position);
        metrics.put("stopping_time", time);
        metrics.put("max_jerk", jerks.isEmpty() ? 0.0 :
                jerks.stream().max(Double::compare).orElse(0.0));
        metrics.put("avg_jerk", jerks.isEmpty() ? 0.0 :
                jerks.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
        metrics.put("brake_force_variance", calculateVariance(brakeForces));
        metrics.put("rms_acceleration", calculateRMS(accelerations));

        int cycleCount = 0;
        if (controller instanceof ABSController) {
            cycleCount = ((ABSController) controller).getCycleCount();
        }
        metrics.put("cycle_count", (double) cycleCount);

        return new SimulationResult(history, times, brakeForces, metrics);
    }

    private double calculateVariance(List<Double> values) {
        if (values.isEmpty()) return 0.0;

        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0.0);
        return variance;
    }

    private double calculateRMS(List<Double> values) {
        if (values.isEmpty()) return 0.0;

        double sumSquares = values.stream()
                .mapToDouble(v -> v * v)
                .sum();
        return Math.sqrt(sumSquares / values.size());
    }
}