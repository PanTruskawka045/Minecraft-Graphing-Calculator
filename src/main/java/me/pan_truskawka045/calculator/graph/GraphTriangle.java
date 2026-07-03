package me.pan_truskawka045.calculator.graph;

import org.joml.Vector3d;

public record GraphTriangle(GraphPoint a, GraphPoint b, GraphPoint c, Vector3d normal, double area) {
    public boolean valid() {
        return a.valid() && b.valid() && c.valid() && Double.isFinite(area) && area > 0.0;
    }

    public static GraphTriangle of(GraphPoint a, GraphPoint b, GraphPoint c) {
        Vector3d ab = b.vector().sub(a.vector(), new Vector3d());
        Vector3d ac = c.vector().sub(a.vector(), new Vector3d());
        Vector3d cross = ab.cross(ac, new Vector3d());
        double area = cross.length() * 0.5;
        Vector3d normal = area == 0.0 ? new Vector3d(0, 1, 0) : cross.normalize(new Vector3d());
        return new GraphTriangle(a, b, c, normal, area);
    }

    public GraphTriangle reversed() {
        return GraphTriangle.of(a, c, b);
    }
}
