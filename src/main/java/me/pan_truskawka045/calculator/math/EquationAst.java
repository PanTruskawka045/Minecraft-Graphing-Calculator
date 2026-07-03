package me.pan_truskawka045.calculator.math;

import java.util.List;

public sealed interface EquationAst permits EquationAst.NumberNode, EquationAst.VariableNode, EquationAst.UnaryNode,
        EquationAst.BinaryNode, EquationAst.FunctionNode {
    int position();

    record NumberNode(double value, int position) implements EquationAst {
    }

    record VariableNode(String name, int position) implements EquationAst {
    }

    record UnaryNode(String operator, EquationAst operand, int position) implements EquationAst {
    }

    record BinaryNode(String operator, EquationAst left, EquationAst right, int position) implements EquationAst {
    }

    record FunctionNode(String name, List<EquationAst> arguments, int position) implements EquationAst {
    }
}
