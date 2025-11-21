package com.fuzzyabs.controllers;

import com.fuzzyabs.core.*;
import java.util.*;

/**
 * Fuzzy logic-based braking controller
 */
public class FuzzyBrakeController {
    private FuzzyInferenceSystem fis;

    public FuzzyBrakeController() {
        this.fis = new FuzzyInferenceSystem();
        setupVariables();
        setupRules();
    }

    /**
     * Define input and output variables with membership functions
     */
    private void setupVariables() {
        // Input: Speed (m/s)
        FuzzyVariable speed = new FuzzyVariable("speed", 0, 40);
        speed.addTerm(new TrapezoidalMF("low", 0, 0.0001, 5, 15));
        speed.addTerm(new TriangularMF("medium", 10, 20, 30));
        speed.addTerm(new TrapezoidalMF("high", 25, 35, 39.99, 40));
        fis.addInputVariable(speed);

        // Input: Distance to obstacle (m)
        FuzzyVariable distance = new FuzzyVariable("distance", 0, 100);
        distance.addTerm(new TrapezoidalMF("short", 0, 1, 10, 30));
        distance.addTerm(new TriangularMF("medium", 20, 40, 60));
        distance.addTerm(new TrapezoidalMF("long", 50, 70, 99.99, 100));
        fis.addInputVariable(distance);

        // Input: Wheel slip (0-1)
        FuzzyVariable slip = new FuzzyVariable("slip", 0, 1);
        slip.addTerm(new TrapezoidalMF("low", 0, 0.001, 0.05, 0.15));
        slip.addTerm(new TriangularMF("medium", 0.10, 0.25, 0.40));
        slip.addTerm(new TrapezoidalMF("high", 0.35, 0.50, 0.999, 1.0));
        fis.addInputVariable(slip);

        // Input: Road grip (0-1)
        FuzzyVariable grip = new FuzzyVariable("grip", 0, 1);
        grip.addTerm(new GaussianMF("poor", 0.2, 0.1));
        grip.addTerm(new GaussianMF("medium", 0.5, 0.1));
        grip.addTerm(new GaussianMF("good", 0.8, 0.1));
        fis.addInputVariable(grip);

        // Output: Brake force (0-1)
        FuzzyVariable brakeForce = new FuzzyVariable("brake_force", 0, 1);
        brakeForce.addTerm(new TrapezoidalMF("very_low", 0.0, 0.001, 0.1, 0.2));
        brakeForce.addTerm(new TriangularMF("low", 0.15, 0.3, 0.45));
        brakeForce.addTerm(new TriangularMF("medium", 0.40, 0.55, 0.70));
        brakeForce.addTerm(new TriangularMF("high", 0.65, 0.80, 0.95));
        brakeForce.addTerm(new TrapezoidalMF("very_high", 0.90, 0.95, 0.999, 1.0));
        fis.addOutputVariable(brakeForce);
    }

    /**
     * Define fuzzy rules
     */
    private void setupRules() {
        // Low speed short distance rules
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "short"),
                        new Condition("slip", "low")
                ),
                "brake_force", "high"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "short"),
                        new Condition("slip", "medium")
                ),
                "brake_force", "high"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "short"),
                        new Condition("slip", "high")
                ),
                "brake_force", "medium"
        ));

        // Low speed medium distance
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "medium"),
                        new Condition("slip", "low")
                ),
                "brake_force", "medium"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "medium"),
                        new Condition("slip", "medium")
                ),
                "brake_force", "medium"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "medium"),
                        new Condition("slip", "high")
                ),
                "brake_force", "low"
        ));

        // Low speed and long distance
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "long"),
                        new Condition("slip", "low")
                ),
                "brake_force", "low"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "long"),
                        new Condition("slip", "medium")
                ),
                "brake_force", "low"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "long"),
                        new Condition("slip", "high")
                ),
                "brake_force", "very_low"
        ));

        // Medium speed
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "medium"),
                        new Condition("distance", "short"),
                        new Condition("slip", "low")
                ),
                "brake_force", "high"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "medium"),
                        new Condition("distance", "medium")
                ),
                "brake_force", "high"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "medium"),
                        new Condition("distance", "long")
                ),
                "brake_force", "high"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "short")
                ),
                "brake_force", "high"
        ));

        // Emergency braking rules
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "high"),
                        new Condition("distance", "short"),
                        new Condition("grip", "good")
                ),
                "brake_force", "very_high"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "high"),
                        new Condition("distance", "short"),
                        new Condition("grip", "poor")
                ),
                "brake_force", "high"
        ));

        // Slip prevention rules
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("slip", "high"),
                        new Condition("grip", "poor")
                ),
                "brake_force", "low"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("slip", "high"),
                        new Condition("grip", "good")
                ),
                "brake_force", "medium"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("slip", "medium"),
                        new Condition("speed", "high")
                ),
                "brake_force", "medium"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "low"),
                        new Condition("distance", "long")
                ),
                "brake_force", "very_low"
        ));

        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "high"),
                        new Condition("distance", "long"),
                        new Condition("grip", "good")
                ),
                "brake_force", "low"
        ));

        // Additional safety rules
        fis.addRule(new FuzzyRule(
                Arrays.asList(
                        new Condition("speed", "medium"),
                        new Condition("distance", "short")
                ),
                "brake_force", "high"
        ));
    }

    /**
     * Compute brake force using fuzzy inference
     */
    public double computeBrakeForce(double speed, double distance,
                                    double slip, double grip) {
        Map<String, Double> inputs = new HashMap<>();
        inputs.put("speed", speed);
        inputs.put("distance", distance);
        inputs.put("slip", slip);
        inputs.put("grip", grip);

        Map<String, Double> results = fis.infer(inputs);
        return results.get("brake_force");
    }
}