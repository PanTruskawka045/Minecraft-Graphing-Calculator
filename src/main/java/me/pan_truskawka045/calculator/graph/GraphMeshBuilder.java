package me.pan_truskawka045.calculator.graph;

import java.util.ArrayList;
import java.util.List;

public final class GraphMeshBuilder {
    private static final double MIN_AREA = 1.0e-8;

    public GraphMesh build(GraphGrid grid, GraphSettings settings) {
        List<GraphTriangle> triangles = new ArrayList<>();
        int n = grid.precision();
        for (int x = 0; x < n - 1; x++) {
            for (int z = 0; z < n - 1; z++) {
                addIfValid(triangles, GraphTriangle.of(grid.point(x, z), grid.point(x + 1, z), grid.point(x, z + 1)), settings);
                addIfValid(triangles, GraphTriangle.of(grid.point(x + 1, z), grid.point(x, z + 1), grid.point(x + 1, z + 1)), settings);
            }
        }
        return new GraphMesh(List.copyOf(triangles));
    }

    private static void addIfValid(List<GraphTriangle> triangles, GraphTriangle triangle, GraphSettings settings) {
        if (triangles.size() >= settings.maxTriangles()) {
            return;
        }
        if (!triangle.a().valid() || !triangle.b().valid() || !triangle.c().valid()) {
            return;
        }
        if (triangle.area() < MIN_AREA || !Double.isFinite(triangle.area())) {
            return;
        }
        triangles.add(triangle);
    }
}
