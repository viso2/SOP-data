package com.fuzzyabs.controllers;

/**
 * Classical ABS controller with threshold-based control
 */
public class ABSController {
    private double slipThreshold;
    private double releaseThreshold;
    private boolean brakeActive;
    private int cycleCount;

    public ABSController() {
        this.slipThreshold = 0.15;  // 15% slip
        this.releaseThreshold = 0.10;  // 10% to re-engage
        this.brakeActive = true;
        this.cycleCount = 0;
    }

    /**
     * Compute brake force using threshold logic
     */
    public double computeBrakeForce(double slip) {
        // Threshold-based control with hysteresis
        if (slip > slipThreshold && brakeActive) {
            brakeActive = false;
            cycleCount++;
        } else if (slip < releaseThreshold && !brakeActive) {
            brakeActive = true;
        }

        // Return force
        if (brakeActive) {
            return 1.0;  // Full brake
        } else {
            return 0.3;  // Partial release
        }
    }

    /**
     * Reset controller state
     */
    public void reset() {
        brakeActive = true;
        cycleCount = 0;
    }

    public int getCycleCount() {
        return cycleCount;
    }
}