package com.fuzzyabs.core;

/**
 * Single condition in a rule (e.g., speed is high)
 */
public class Condition {
    private String variable;
    private String term;

    public Condition(String variable, String term) {
        this.variable = variable;
        this.term = term;
    }

    public String getVariable() {
        return variable;
    }

    public String getTerm() {
        return term;
    }
}
