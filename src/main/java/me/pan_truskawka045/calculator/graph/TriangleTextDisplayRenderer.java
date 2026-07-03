package me.pan_truskawka045.calculator.graph;

import org.joml.Matrix4d;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

public final class TriangleTextDisplayRenderer {
    public static final int UNIT_TRIANGLE_SLICES = 3;

    public TriangleTextDisplayTransform transformFor(GraphTriangle triangle) {
        return triangleTransform(triangle);
    }

    public List<TriangleTextDisplayTransform> rectangleTransformsFor(GraphTriangle triangle) {
        TriangleTextDisplayTransform triangleTransform = triangleTransform(triangle);
        List<Matrix4d> unitTriangle = unitTriangleTransforms();
        List<TriangleTextDisplayTransform> rectangles = new ArrayList<>(unitTriangle.size());
        for (Matrix4d unitTransform : unitTriangle) {
            Matrix4d transform = new Matrix4d(triangleTransform.transform()).mul(unitTransform);
            rectangles.add(new TriangleTextDisplayTransform(transform, triangleTransform.width(), triangleTransform.height(), triangleTransform.shear()));
        }
        return List.copyOf(rectangles);
    }

    private static List<Matrix4d> unitTriangleTransforms() {
        Matrix4d square = textDisplayUnitSquare();
        return List.of(
                new Matrix4d().scale(0.5, 0.5, 1.0).mul(square),
                new Matrix4d().scale(0.5, 0.5, 1.0).translate(1.0, 0.0, 0.0).mul(shearYByX(-1.0)).mul(square),
                new Matrix4d().scale(0.5, 0.5, 1.0).translate(0.0, 1.0, 0.0).mul(shearXByY(-1.0)).mul(square)
        );
    }

    private static Matrix4d textDisplayUnitSquare() {
        return new Matrix4d().translate(0.4, 0.0, 0.0).scale(8.0, 4.0, 1.0);
    }

    private static Matrix4d shearYByX(double value) {
        return new Matrix4d().m10(value);
    }

    private static Matrix4d shearXByY(double value) {
        return new Matrix4d().m01(value);
    }

    private static TriangleTextDisplayTransform triangleTransform(GraphTriangle triangle) {
        Vector3d p1 = triangle.a().vector();
        Vector3d p2 = triangle.b().vector();
        Vector3d p3 = triangle.c().vector();
        Vector3d edge12 = p2.sub(p1, new Vector3d());
        Vector3d edge13 = p3.sub(p1, new Vector3d());
        double width = edge12.length();
        if (width == 0.0) {
            throw new IllegalArgumentException("Triangle base width is zero");
        }
        Vector3d normal = edge12.cross(edge13, new Vector3d());
        if (normal.lengthSquared() == 0.0) {
            throw new IllegalArgumentException("Triangle area is zero");
        }
        Vector3d xAxis = edge12.normalize(new Vector3d());
        Vector3d zAxis = normal.normalize();
        Vector3d yAxis = zAxis.cross(xAxis, new Vector3d()).normalize();
        double p3Width = edge13.dot(xAxis);
        double height = edge13.dot(yAxis);
        double shear = p3Width / width;

        Matrix4d basis = new Matrix4d(
                xAxis.x, xAxis.y, xAxis.z, 0.0,
                yAxis.x, yAxis.y, yAxis.z, 0.0,
                zAxis.x, zAxis.y, zAxis.z, 0.0,
                p1.x, p1.y, p1.z, 1.0
        );
        Matrix4d local = new Matrix4d()
                .scale(width, height, 1.0)
                .mul(shearYByX(shear));
        return new TriangleTextDisplayTransform(basis.mul(local), width, height, shear);
    }
}
