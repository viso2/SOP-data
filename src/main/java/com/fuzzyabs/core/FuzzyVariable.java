package com.fuzzyabs.core;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a fuzzy input or output variable
 */
public class FuzzyVariable {
    private String name;
    private double minVal;
    private double maxVal;
    private Map<String, MembershipFunction> terms;

    public FuzzyVariable(String name, double minVal, double maxVal) {
        this.name = name;
        this.minVal = minVal;
        this.maxVal = maxVal;
        this.terms = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public double getMinVal() {
        return minVal;
    }

    public double getMaxVal() {
        return maxVal;
    }

    public Map<String, MembershipFunction> getTerms() {
        return terms;
    }

    /**
     * Add a linguistic term (membership function)
     */
    public void addTerm(MembershipFunction mf) {
        terms.put(mf.getName(), mf);
    }

    /**
     * Convert crisp value to fuzzy set
     */
    public Map<String, Double> fuzzify(double crispValue) {
        // Clip value to range
        crispValue = Math.max(minVal, Math.min(maxVal, crispValue));

        Map<String, Double> result = new HashMap<>();
        for (Map.Entry<String, MembershipFunction> entry : terms.entrySet()) {
            result.put(entry.getKey(), entry.getValue().membership(crispValue));
        }
        return result;
    }
}