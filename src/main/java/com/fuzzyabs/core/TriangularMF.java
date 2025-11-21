package com.fuzzyabs.core;

/**
 * Triangular membership function
 */
public class TriangularMF extends MembershipFunction {
    private double a, b, c;

    public TriangularMF(String name, double a, double b, double c) {
        super(name);
        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public double membership(double x) {
        if (x <= a || c <= x) {
            return 0.0;
        } else if (a <= x && x <= b) {
            return (x - a) / (b - a);
        } else if (b <= x && x <= c) {
            return (c - x) / (c - b);
        }
        return 0.0;
    }
}
