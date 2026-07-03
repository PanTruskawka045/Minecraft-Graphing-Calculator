package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.math.EquationEvaluator;

public final class GraphSampler {
    public GraphGrid sample(EquationEvaluator evaluator, GraphSettings settings) {
        int n = settings.precision();
        GraphPoint[][] points = new GraphPoint[n][n];
        double xStep = (settings.xMax() - settings.xMin()) / (n - 1);
        double zStep = (settings.zMax() - settings.zMin()) / (n - 1);
        for (int xi = 0; xi < n; xi++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new IllegalStateException("Graph sampling interrupted");
            }
            double x = settings.xMin() + xi * xStep;
            for (int zi = 0; zi < n; zi++) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new IllegalStateException("Graph sampling interrupted");
                }
                double z = settings.zMin() + zi * zStep;
                double y = evaluator.evaluate(x, z);
                boolean valid = Double.isFinite(y) && y >= settings.yMin() && y <= settings.yMax();
                points[xi][zi] = new GraphPoint(x * settings.scale(), valid ? y * settings.scale() : 0.0, z * settings.scale(), valid);
            }
        }
        return new GraphGrid(points, n);
    }
}
