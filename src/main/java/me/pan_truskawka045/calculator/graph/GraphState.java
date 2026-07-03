package me.pan_truskawka045.calculator.graph;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import me.pan_truskawka045.calculator.math.EquationAst;
import me.pan_truskawka045.calculator.math.EquationParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class GraphState {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private String equation;
    private int precision;
    private GraphColor graphColor;
    private EquationAst lastValidAst;
    private final List<Integer> axisEntityIds = new ArrayList<>();
    private final List<Integer> surfaceEntityIds = new ArrayList<>();

    public GraphState(String equation, int precision) {
        this(equation, precision, GraphColor.defaultColor());
    }

    public GraphState(String equation, int precision, GraphColor graphColor) {
        this.equation = equation;
        this.precision = precision;
        this.graphColor = graphColor;
        this.lastValidAst = EquationParser.parse(equation);
    }

    public static GraphState load(Path path, String defaultEquation, int defaultPrecision) {
        if (!Files.exists(path)) {
            return new GraphState(defaultEquation, defaultPrecision);
        }
        try {
            StoredState stored = OBJECT_MAPPER.readValue(Files.readString(path), StoredState.class);
            String equation = value(stored.equation(), defaultEquation);
            int precision = value(stored.precision(), defaultPrecision);
            GraphColor graphColor = parseStoredColor(stored.color());
            return new GraphState(equation, precision, graphColor);
        } catch (IOException | RuntimeException e) {
            return new GraphState(defaultEquation, defaultPrecision);
        }
    }

    public synchronized void save(Path path) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        OBJECT_MAPPER.writeValue(path.toFile(), new StoredState(equation, precision, graphColor.hex()));
    }

    public synchronized void update(String equation, int precision) {
        update(equation, precision, graphColor);
    }

    public synchronized void update(String equation, int precision, GraphColor graphColor) {
        EquationAst ast = EquationParser.parse(equation);
        this.equation = equation;
        this.precision = precision;
        this.graphColor = graphColor;
        this.lastValidAst = ast;
    }

    public synchronized String equation() {
        return equation;
    }

    public synchronized int precision() {
        return precision;
    }

    public synchronized GraphColor graphColor() {
        return graphColor;
    }

    public synchronized EquationAst lastValidAst() {
        return lastValidAst;
    }

    public synchronized List<Integer> axisEntityIds() {
        return List.copyOf(axisEntityIds);
    }

    public synchronized List<Integer> surfaceEntityIds() {
        return List.copyOf(surfaceEntityIds);
    }

    public synchronized void replaceSurfaceEntityIds(List<Integer> ids) {
        surfaceEntityIds.clear();
        surfaceEntityIds.addAll(ids);
    }

    public synchronized void setAxisEntityIds(List<Integer> ids) {
        axisEntityIds.clear();
        axisEntityIds.addAll(ids);
    }

    private static <T> T value(T configured, T fallback) {
        return configured != null ? configured : fallback;
    }

    private static GraphColor parseStoredColor(String color) {
        if (color == null) {
            return GraphColor.defaultColor();
        }
        try {
            return GraphColor.fromHex(color);
        } catch (IllegalArgumentException e) {
            return GraphColor.defaultColor();
        }
    }

    private record StoredState(String equation, Integer precision, String color) {
    }
}
