package com.fuzzyabs.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Operator for combining conditions
 */
enum Operator {
    AND, OR
}

/**
 * Fuzzy if-then rule
 */
public class FuzzyRule {
    private List<Condition> conditions;
    private String outputVariable;
    private String outputTerm;
    private Operator operator;

    public FuzzyRule(List<Condition> conditions, String outputVariable,
                     String outputTerm, Operator operator) {
        this.conditions = conditions;
        this.outputVariable = outputVariable;
        this.outputTerm = outputTerm;
        this.operator = operator;
    }

    public FuzzyRule(List<Condition> conditions, String outputVariable, String outputTerm) {
        this(conditions, outputVariable, outputTerm, Operator.AND);
    }

    public String getOutputVariable() {
        return outputVariable;
    }

    public String getOutputTerm() {
        return outputTerm;
    }

    /**
     * Evaluate rule and return firing strength
     */
    public double evaluate(Map<String, Map<String, Double>> fuzzifiedInputs) {
        List<Double> degrees = new ArrayList<>();

        for (Condition condition : conditions) {
            String varName = condition.getVariable();
            String termName = condition.getTerm();

            if (!fuzzifiedInputs.containsKey(varName)) {
                throw new IllegalArgumentException(
                        "Variable '" + varName + "' not found in fuzzified inputs"
                );
            }

            Map<String, Double> varTerms = fuzzifiedInputs.get(varName);
            if (!varTerms.containsKey(termName)) {
                throw new IllegalArgumentException(
                        "Term '" + termName + "' not found for variable '" + varName + "'"
                );
            }

            Double degree = varTerms.get(termName);
            if (degree == null) {
                throw new IllegalArgumentException(
                        "Degree for (" + varName + ", " + termName + ") is null"
                );
            }
            degrees.add(degree);
        }

        if (operator == Operator.AND) {
            return degrees.stream().min(Double::compare).orElse(0.0);
        } else {
            return degrees.stream().max(Double::compare).orElse(0.0);
        }
    }
}