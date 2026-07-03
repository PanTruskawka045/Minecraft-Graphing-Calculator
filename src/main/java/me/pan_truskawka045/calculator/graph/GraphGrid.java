package me.pan_truskawka045.calculator.graph;

public record GraphGrid(GraphPoint[][] points, int precision) {
    public GraphPoint point(int x, int z) {
        return points[x][z];
    }
}
