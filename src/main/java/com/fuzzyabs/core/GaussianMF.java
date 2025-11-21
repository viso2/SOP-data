package com.fuzzyabs.core;

/**
 * Gaussian membership function
 */
public class GaussianMF extends MembershipFunction {
    private double mean;
    private double sigma;

    public GaussianMF(String name, double mean, double sigma) {
        super(name);
        this.mean = mean;
        this.sigma = sigma;
    }

    @Override
    public double membership(double x) {
        return Math.exp(-0.5 * Math.pow((x - mean) / sigma, 2));
    }
}
