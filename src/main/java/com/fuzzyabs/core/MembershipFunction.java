package com.fuzzyabs.core;

/**
 * Base class for fuzzy membership functions
 */
public abstract class MembershipFunction {
    protected String name;

    public MembershipFunction(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /**
     * Calculate membership degree for value x
     */
    public abstract double membership(double x);
}

