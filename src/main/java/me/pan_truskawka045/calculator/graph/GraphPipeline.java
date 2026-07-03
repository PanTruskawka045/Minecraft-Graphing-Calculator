package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.math.EquationAst;
import me.pan_truskawka045.calculator.math.EquationEvaluator;
import me.pan_truskawka045.calculator.math.EquationParser;

public final class GraphPipeline {
    private final GraphSampler sampler = new GraphSampler();
    private final GraphMeshBuilder meshBuilder = new GraphMeshBuilder();

    public GraphMesh renderEquation(String expression, GraphSettings settings) {
        EquationAst ast = EquationParser.parse(expression);
        EquationEvaluator evaluator = new EquationEvaluator(ast, settings.yMin(), settings.yMax());
        GraphGrid grid = sampler.sample(evaluator, settings);
        return meshBuilder.build(grid, settings);
    }
}
