package me.pan_truskawka045.calculator.graph;

import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriangleTextDisplayRendererTest {
    @Test
    void computesTransformForUnitRightTriangle() {
        GraphTriangle triangle = GraphTriangle.of(
            new GraphPoint(0, 0, 0, true),
            new GraphPoint(1, 0, 0, true),
            new GraphPoint(0, 1, 0, true)
        );
        TriangleTextDisplayTransform transform = new TriangleTextDisplayRenderer().transformFor(triangle);

        assertEquals(1.0, transform.width(), 1.0e-9);
        assertEquals(1.0, transform.height(), 1.0e-9);
        assertEquals(0.0, transform.shear(), 1.0e-9);
        assertTrue(Double.isFinite(transform.transform().m00()));
    }

    @Test
    void mapsShearedTriangleLocalCornersToGraphPoints() {
        GraphPoint b = new GraphPoint(1, 0, 0, true);
        GraphPoint c = new GraphPoint(0, 0, 1, true);
        GraphPoint d = new GraphPoint(1, 0, 1, true);
        GraphTriangle triangle = GraphTriangle.of(b, c, d);

        TriangleTextDisplayTransform transform = new TriangleTextDisplayRenderer().transformFor(triangle);

        assertVectorEquals(b.vector(), new Vector3d(0, 0, 0).mulPosition(transform.transform()));
        assertVectorEquals(c.vector(), new Vector3d(1, 0, 0).mulPosition(transform.transform()));
        assertVectorEquals(d.vector(), new Vector3d(0, 1, 0).mulPosition(transform.transform()));
    }

    @Test
    void splitsUnitTriangleIntoRectangleTransforms() {
        GraphTriangle triangle = GraphTriangle.of(
            new GraphPoint(0, 0, 0, true),
            new GraphPoint(1, 0, 0, true),
            new GraphPoint(0, 1, 0, true)
        );

        var rectangles = new TriangleTextDisplayRenderer().rectangleTransformsFor(triangle);

        assertEquals(TriangleTextDisplayRenderer.UNIT_TRIANGLE_SLICES, rectangles.size());
        assertTrue(rectangles.stream().allMatch(transform -> transform.width() > 0.0));
        assertTrue(rectangles.stream().allMatch(transform -> transform.height() > 0.0));
        assertTrue(rectangles.stream().allMatch(transform -> Double.isFinite(transform.transform().m00())));
        assertEquals(-2.0, rectangles.get(1).transform().m10(), 1.0e-9);
        assertEquals(0.0, rectangles.get(1).transform().m01(), 1.0e-9);
        assertEquals(0.0, rectangles.get(2).transform().m10(), 1.0e-9);
        assertEquals(-4.0, rectangles.get(2).transform().m01(), 1.0e-9);
    }

    private static void assertVectorEquals(Vector3d expected, Vector3d actual) {
        assertEquals(expected.x, actual.x, 1.0e-9);
        assertEquals(expected.y, actual.y, 1.0e-9);
        assertEquals(expected.z, actual.z, 1.0e-9);
    }
}
