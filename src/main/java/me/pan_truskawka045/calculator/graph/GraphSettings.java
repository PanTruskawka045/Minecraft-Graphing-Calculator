package me.pan_truskawka045.calculator.graph;

public record GraphSettings(
        double xMin,
        double xMax,
        double zMin,
        double zMax,
        double yMin,
        double yMax,
        double scale,
        int precision,
        int maxPrecision,
        int maxTriangles,
        int maxDisplayEntities
) {
    public static GraphSettings defaults() {
        return new GraphSettings(-10.0, 10.0, -10.0, 10.0, -10.0, 10.0, 1.0, 32, 96, 20_000);
    }

    public GraphSettings(
            double xMin,
            double xMax,
            double zMin,
            double zMax,
            double yMin,
            double yMax,
            int precision,
            int maxPrecision,
            int maxTriangles,
            int maxDisplayEntities
    ) {
        this(xMin, xMax, zMin, zMax, yMin, yMax, 1.0, precision, maxPrecision, maxTriangles, maxDisplayEntities);
    }

    public GraphSettings(
            double xMin,
            double xMax,
            double zMin,
            double zMax,
            double yMin,
            double yMax,
            double scale,
            int precision,
            int maxPrecision,
            int maxTriangles
    ) {
        this(xMin, xMax, zMin, zMax, yMin, yMax, scale, precision, maxPrecision, maxTriangles,
                Math.multiplyExact(maxTriangles, GraphRenderer.displaysPerRenderedTriangle()));
    }

    public GraphSettings(
            double xMin,
            double xMax,
            double zMin,
            double zMax,
            double yMin,
            double yMax,
            int precision,
            int maxPrecision,
            int maxTriangles
    ) {
        this(xMin, xMax, zMin, zMax, yMin, yMax, 1.0, precision, maxPrecision, maxTriangles);
    }

    public GraphSettings {
        validateRange("x", xMin, xMax);
        validateRange("z", zMin, zMax);
        validateRange("y", yMin, yMax);
        if (!Double.isFinite(scale) || scale <= 0.0) {
            throw new IllegalArgumentException("scale must be positive");
        }
        if (maxPrecision < 2) {
            throw new IllegalArgumentException("maxPrecision must be at least 2");
        }
        if (precision < 2) {
            throw new IllegalArgumentException("precision must be at least 2");
        }
        if (precision > maxPrecision) {
            precision = maxPrecision;
        }
        if (maxTriangles < 1) {
            throw new IllegalArgumentException("maxTriangles must be positive");
        }
        if (maxDisplayEntities < 1) {
            throw new IllegalArgumentException("maxDisplayEntities must be positive");
        }
    }

    private static void validateRange(String axis, double min, double max) {
        if (!Double.isFinite(min) || !Double.isFinite(max)) {
            throw new IllegalArgumentException(axis + " range values must be finite");
        }
        if (min >= max) {
            throw new IllegalArgumentException(axis + " range min must be less than max");
        }
    }
}
