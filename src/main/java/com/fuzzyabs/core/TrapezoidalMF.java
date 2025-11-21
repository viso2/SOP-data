package com.fuzzyabs.core;

/**
 * Trapezoidal membership function
 */
public class TrapezoidalMF extends MembershipFunction {
    private double a, b, c, d;

    public TrapezoidalMF(String name, double a, double b, double c, double d) {
        super(name);
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    @Override
    public double membership(double x) {
        if (x < a || d < x) {
            return 0.0;
        } else if (a <= x && x <= b) {
            return (x - a) / (b - a);
        } else if (b <= x && x <= c) {
            return 1.0;
        } else if (c <= x && x <= d) {
            return (d - x) / (d - c);
        }
        return 0.0;
    }
}
