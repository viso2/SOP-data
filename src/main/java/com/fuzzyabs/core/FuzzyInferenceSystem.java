package com.fuzzyabs.core;

import java.util.*;

/**
 * Complete fuzzy inference system using Mamdani method
 */
public class FuzzyInferenceSystem {
    private Map<String, FuzzyVariable> inputVariables;
    private Map<String, FuzzyVariable> outputVariables;
    private List<FuzzyRule> rules;

    public FuzzyInferenceSystem() {
        this.inputVariables = new HashMap<>();
        this.outputVariables = new HashMap<>();
        this.rules = new ArrayList<>();
    }

    public void addInputVariable(FuzzyVariable variable) {
        inputVariables.put(variable.getName(), variable);
    }

    public void addOutputVariable(FuzzyVariable variable) {
        outputVariables.put(variable.getName(), variable);
    }

    public void addRule(FuzzyRule rule) {
        rules.add(rule);
    }

    /**
     * Perform fuzzy inference
     */
    public Map<String, Double> infer(Map<String, Double> inputs) {
        // Step 1: Fuzzification
        Map<String, Map<String, Double>> fuzzified = new HashMap<>();
        for (Map.Entry<String, Double> entry : inputs.entrySet()) {
            String varName = entry.getKey();
            double crispValue = entry.getValue();
            fuzzified.put(varName, inputVariables.get(varName).fuzzify(crispValue));
        }

        // Step 2: Rule evaluation and aggregation
        Map<String, Map<String, List<Double>>> outputAggregations = new HashMap<>();
        for (String outputVarName : outputVariables.keySet()) {
            outputAggregations.put(outputVarName, new HashMap<>());
        }

        for (FuzzyRule rule : rules) {
            double firingStrength = rule.evaluate(fuzzified);

            String outputVar = rule.getOutputVariable();
            String outputTerm = rule.getOutputTerm();

            outputAggregations.get(outputVar)
                    .computeIfAbsent(outputTerm, k -> new ArrayList<>())
                    .add(firingStrength);
        }

        // Step 3: Defuzzification (Centroid method)
        Map<String, Double> results = new HashMap<>();
        for (Map.Entry<String, Map<String, List<Double>>> entry : outputAggregations.entrySet()) {
            String outputVarName = entry.getKey();
            Map<String, List<Double>> aggregatedTerms = entry.getValue();
            results.put(outputVarName,
                    defuzzifyCentroid(outputVariables.get(outputVarName), aggregatedTerms));
        }

        return results;
    }

    /**
     * Defuzzify using centroid (center of gravity) method
     */
    private double defuzzifyCentroid(FuzzyVariable outputVar,
                                     Map<String, List<Double>> aggregatedTerms) {
        int numPoints = 1000;
        double minVal = outputVar.getMinVal();
        double maxVal = outputVar.getMaxVal();
        double step = (maxVal - minVal) / (numPoints - 1);

        double[] universe = new double[numPoints];
        double[] aggregatedMembership = new double[numPoints];

        // Create universe of discourse
        for (int i = 0; i < numPoints; i++) {
            universe[i] = minVal + i * step;
        }

        // Aggregate membership functions
        for (Map.Entry<String, List<Double>> entry : aggregatedTerms.entrySet()) {
            String termName = entry.getKey();
            List<Double> firingStrengths = entry.getValue();

            MembershipFunction mf = outputVar.getTerms().get(termName);
            double maxFiring = firingStrengths.stream()
                    .max(Double::compare).orElse(0.0);

            for (int i = 0; i < numPoints; i++) {
                double x = universe[i];
                double impliedMembership = Math.min(maxFiring, mf.membership(x));
                aggregatedMembership[i] = Math.max(
                        aggregatedMembership[i],
                        impliedMembership
                );
            }
        }

        // Calculate centroid
        double numerator = 0.0;
        double denominator = 0.0;

        for (int i = 0; i < numPoints; i++) {
            numerator += universe[i] * aggregatedMembership[i];
            denominator += aggregatedMembership[i];
        }

        if (denominator == 0) {
            return (minVal + maxVal) / 2.0;
        }

        return numerator / denominator;
    }
}