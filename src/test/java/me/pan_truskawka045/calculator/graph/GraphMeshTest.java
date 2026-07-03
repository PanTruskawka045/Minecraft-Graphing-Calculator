package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.math.EquationEvaluator;
import me.pan_truskawka045.calculator.math.EquationParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphMeshTest {
    @Test
    void meshForNxNGridHasExpectedMaximumTriangleCount() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 4, 96, 1000);
        GraphMesh mesh = new GraphPipeline().renderEquation("x + z", settings);
        assertEquals((4 - 1) * (4 - 1) * 2, mesh.triangles().size());
    }

    @Test
    void eachGridCellUsesAbcAndBcdTriangles() {
        GraphPoint a = new GraphPoint(0.0, 0.0, 0.0, true);
        GraphPoint b = new GraphPoint(1.0, 0.0, 0.0, true);
        GraphPoint c = new GraphPoint(0.0, 0.0, 1.0, true);
        GraphPoint d = new GraphPoint(1.0, 0.0, 1.0, true);
        GraphGrid grid = new GraphGrid(new GraphPoint[][] {
            {a, c},
            {b, d}
        }, 2);

        GraphMesh mesh = new GraphMeshBuilder().build(grid, new GraphSettings(0, 1, 0, 1, -10, 10, 2, 96, 1000));

        assertEquals(2, mesh.triangles().size());
        assertSameTriangle(a, b, c, mesh.triangles().get(0));
        assertSameTriangle(b, c, d, mesh.triangles().get(1));
    }

    @Test
    void invalidValuesAreSkipped() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 4, 96, 1000);
        GraphMesh mesh = new GraphPipeline().renderEquation("sqrt(x)", settings);
        assertTrue(mesh.triangles().size() < (4 - 1) * (4 - 1) * 2);
        assertTrue(mesh.triangles().stream().allMatch(GraphTriangle::valid));
    }

    @Test
    void clampsPrecisionAndTriangleLimit() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 999, 8, 10);
        GraphMesh mesh = new GraphPipeline().renderEquation("x + z", settings);
        assertEquals(8, settings.precision());
        assertEquals(10, mesh.triangles().size());
    }

    @Test
    void triangleStoresUnitNormalAndArea() {
        GraphTriangle triangle = GraphTriangle.of(
            new GraphPoint(0.0, 0.0, 0.0, true),
            new GraphPoint(1.0, 0.0, 0.0, true),
            new GraphPoint(0.0, 0.0, 1.0, true)
        );

        assertEquals(0.5, triangle.area(), 1.0e-9);
        assertEquals(1.0, triangle.normal().length(), 1.0e-9);
        assertTrue(triangle.valid());
    }

    @Test
    void samplerAppliesConfiguredDisplayScale() {
        GraphSettings settings = new GraphSettings(0, 1, 0, 1, -10, 10, 2.0, 2, 96, 1000);

        GraphGrid grid = new GraphSampler().sample(new EquationEvaluator(EquationParser.parse("x + z"), -10, 10), settings);

        GraphPoint point = grid.point(1, 1);
        assertEquals(2.0, point.x(), 1.0e-9);
        assertEquals(4.0, point.y(), 1.0e-9);
        assertEquals(2.0, point.z(), 1.0e-9);
    }

    private static void assertSameTriangle(GraphPoint a, GraphPoint b, GraphPoint c, GraphTriangle triangle) {
        assertEquals(a, triangle.a());
        assertEquals(b, triangle.b());
        assertEquals(c, triangle.c());
    }
}
