package me.pan_truskawka045.calculator.math;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class EquationEvaluator {
    private final EquationAst ast;
    private final double minY;
    private final double maxY;

    public double evaluate(double x, double z) {
        double value = eval(ast, x, z);
        if (!Double.isFinite(value)) {
            return Double.NaN;
        }
        return Math.max(minY, Math.min(maxY, value));
    }

    private double eval(EquationAst node, double x, double z) {
        return switch (node) {
            case EquationAst.NumberNode n -> n.value();
            case EquationAst.VariableNode v -> switch (v.name()) {
                case "x" -> x;
                case "z" -> z;
                case "pi" -> Math.PI;
                case "e" -> Math.E;
                default -> throw new EquationException("Unknown variable '" + v.name() + "'", v.position());
            };
            case EquationAst.UnaryNode u -> -eval(u.operand(), x, z);
            case EquationAst.BinaryNode b -> binary(b.operator(), eval(b.left(), x, z), eval(b.right(), x, z));
            case EquationAst.FunctionNode f -> function(f, x, z);
        };
    }

    private static double binary(String operator, double left, double right) {
        return switch (operator) {
            case "+" -> left + right;
            case "-" -> left - right;
            case "*" -> left * right;
            case "/" -> right == 0.0 ? Double.NaN : left / right;
            case "^" -> Math.pow(left, right);
            default -> throw new IllegalArgumentException("Unknown operator " + operator);
        };
    }

    private double function(EquationAst.FunctionNode f, double x, double z) {
        double a = eval(f.arguments().get(0), x, z);
        return switch (f.name()) {
            case "sin" -> Math.sin(a);
            case "cos" -> Math.cos(a);
            case "tan" -> Math.tan(a);
            case "sqrt" -> a < 0 ? Double.NaN : Math.sqrt(a);
            case "abs" -> Math.abs(a);
            case "log", "ln" -> a <= 0 ? Double.NaN : Math.log(a);
            case "floor" -> Math.floor(a);
            case "ceil" -> Math.ceil(a);
            case "min" -> Math.min(a, eval(f.arguments().get(1), x, z));
            case "max" -> Math.max(a, eval(f.arguments().get(1), x, z));
            case "pow" -> Math.pow(a, eval(f.arguments().get(1), x, z));
            case "clamp" -> {
                double min = eval(f.arguments().get(1), x, z);
                double max = eval(f.arguments().get(2), x, z);
                yield Math.max(min, Math.min(max, a));
            }
            default -> throw new EquationException("Unknown function '" + f.name() + "'", f.position());
        };
    }
}
