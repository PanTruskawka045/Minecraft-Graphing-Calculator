package me.pan_truskawka045.calculator.graph;

import org.joml.Vector3d;

public record GraphPoint(double x, double y, double z, boolean valid) {
    public Vector3d vector() {
        return new Vector3d(x, y, z);
    }
}
