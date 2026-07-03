package me.pan_truskawka045.calculator.graph;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityIdAllocator;
import me.pan_truskawka045.calculator.entity.EntityTracker;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.math.EquationAst;
import me.pan_truskawka045.calculator.math.EquationEvaluator;
import me.pan_truskawka045.calculator.math.EquationParser;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public final class GraphRenderer {
    private static final int SURFACE_TEXT_OPACITY = 0xFF;
    private static final int SURFACE_TEXT_STYLE_FLAGS = 0x08;
    private static final String SURFACE_TEXT = " ";
    private static final int TRIANGLE_SIDES = 2;
    private static final int SURFACE_ALPHA = 0xFF;
    private static final int LOW_HEIGHT_RGB = 0x2E6FEA;
    private static final int MID_HEIGHT_RGB = 0x20C997;
    private static final int HIGH_HEIGHT_RGB = 0xFFD166;
    private static final Vector3d LIGHT_DIRECTION = new Vector3d(-0.35, 0.8, -0.45).normalize();
    private static final double AMBIENT_LIGHT = 0.45;
    private static final double DIFFUSE_LIGHT = 0.55;

    private final EntityIdAllocator ids;
    private final EntityTracker tracker;
    private final AxisRenderer axisRenderer;
    private final GraphSampler sampler;
    private final GraphMeshBuilder meshBuilder;
    private final TriangleTextDisplayRenderer triangleRenderer;

    public GraphRenderer(EntityIdAllocator ids, EntityTracker tracker) {
        this(ids, tracker, new AxisRenderer(), new GraphSampler(), new GraphMeshBuilder(), new TriangleTextDisplayRenderer());
    }

    public List<Entity> renderAxes(GraphState state, GraphSettings settings) {
        List<Entity> axes = axisRenderer.renderAxes(ids, settings);
        axes.forEach(tracker::add);
        state.setAxisEntityIds(axes.stream().map(Entity::entityId).toList());
        return axes;
    }

    public GraphMesh renderEquation(GraphState state, String expression, GraphSettings settings) {
        return renderEquation(state, expression, settings, state.graphColor());
    }

    public GraphMesh renderEquation(GraphState state, String expression, GraphSettings settings, GraphColor color) {
        EquationAst ast = EquationParser.parse(expression);
        EquationEvaluator evaluator = new EquationEvaluator(ast, settings.yMin(), settings.yMax());
        GraphGrid grid = sampler.sample(evaluator, settings);
        GraphMesh mesh = meshBuilder.build(grid, settings);
        List<TextDisplayEntity> displays = displaysFor(mesh.triangles(), settings, color);
        tracker.replaceSurface(displays, state.surfaceEntityIds());
        state.update(expression, settings.precision(), color);
        state.replaceSurfaceEntityIds(displays.stream().map(Entity::entityId).toList());
        return mesh;
    }

    public List<Entity> renderDebugTriangle(GraphState state, GraphSettings settings) {
        GraphTriangle triangle = GraphTriangle.of(
                new GraphPoint(-2.0, 10.0, 14.0, true),
                new GraphPoint(2.0, 10.0, 14.0, true),
                new GraphPoint(-1.0, 14.0, 14.0, true)
        );
        List<TextDisplayEntity> displays = displaysFor(List.of(triangle), settings, state.graphColor());
        tracker.replaceSurface(displays, state.surfaceEntityIds());
        state.replaceSurfaceEntityIds(displays.stream().map(Entity::entityId).toList());
        return List.copyOf(displays);
    }

    private List<TextDisplayEntity> displaysFor(List<GraphTriangle> triangles, GraphSettings settings, GraphColor color) {
        List<TextDisplayEntity> displays = new ArrayList<>();
        for (GraphTriangle triangle : triangles) {
            addTriangleDisplays(displays, triangle, settings, color);
            addTriangleDisplays(displays, triangle.reversed(), settings, color);
            if (displays.size() >= settings.maxDisplayEntities()) {
                break;
            }
        }
        return displays;
    }

    private void addTriangleDisplays(List<TextDisplayEntity> displays, GraphTriangle triangle, GraphSettings settings, GraphColor color) {
        for (TriangleTextDisplayTransform transform : triangleRenderer.rectangleTransformsFor(triangle)) {
            if (displays.size() >= settings.maxDisplayEntities()) {
                break;
            }
            displays.add(new TextDisplayEntity(
                    ids.next(),
                    UUID.randomUUID(),
                    new Vector3d(),
                    SURFACE_TEXT,
                    surfaceBackgroundForTriangle(triangle, color),
                    SURFACE_TEXT_OPACITY,
                    null,
                    SURFACE_TEXT_STYLE_FLAGS,
                    transform.transform()
            ));
        }
    }

    public static int displaysPerRenderedTriangle() {
        return TriangleTextDisplayRenderer.UNIT_TRIANGLE_SLICES * TRIANGLE_SIDES;
    }

    static int surfaceBackgroundForTriangle(GraphTriangle triangle, GraphSettings settings) {
        double averageY = (triangle.a().y() + triangle.b().y() + triangle.c().y()) / 3.0;
        double displayYMin = settings.yMin() * settings.scale();
        double displayYMax = settings.yMax() * settings.scale();
        double range = displayYMax - displayYMin;
        double t = Double.isFinite(range) && range > 0.0 ? (averageY - displayYMin) / range : 0.5;
        t = Math.clamp(t, 0.0, 1.0);
        int rgb = t < 0.5
                ? interpolateRgb(LOW_HEIGHT_RGB, MID_HEIGHT_RGB, t * 2.0)
                : interpolateRgb(MID_HEIGHT_RGB, HIGH_HEIGHT_RGB, (t - 0.5) * 2.0);
        rgb = shadeRgb(rgb, triangle);
        return (SURFACE_ALPHA << 24) | rgb;
    }

    static int surfaceBackgroundForTriangle(GraphTriangle triangle, GraphColor color) {
        return (SURFACE_ALPHA << 24) | shadeRgb(color.rgb(), triangle);
    }

    private static int shadeRgb(int rgb, GraphTriangle triangle) {
        double normalLight = Math.abs(triangle.normal().dot(LIGHT_DIRECTION));
        double shade = AMBIENT_LIGHT + DIFFUSE_LIGHT * Math.clamp(normalLight, 0.0, 1.0);
        int r = shadeChannel((rgb >> 16) & 0xFF, shade);
        int g = shadeChannel((rgb >> 8) & 0xFF, shade);
        int b = shadeChannel(rgb & 0xFF, shade);
        return (r << 16) | (g << 8) | b;
    }

    private static int shadeChannel(int value, double shade) {
        return Math.clamp((int) Math.round(value * shade), 0, 255);
    }

    private static int interpolateRgb(int from, int to, double t) {
        int r = interpolateChannel((from >> 16) & 0xFF, (to >> 16) & 0xFF, t);
        int g = interpolateChannel((from >> 8) & 0xFF, (to >> 8) & 0xFF, t);
        int b = interpolateChannel(from & 0xFF, to & 0xFF, t);
        return (r << 16) | (g << 8) | b;
    }

    private static int interpolateChannel(int from, int to, double t) {
        return (int) Math.round(from + (to - from) * t);
    }

    public void clearSurface(GraphState state) {
        tracker.replaceSurface(List.of(), state.surfaceEntityIds());
        state.replaceSurfaceEntityIds(List.of());
    }

    public List<Entity> rerenderForPlayer(GraphState state) {
        List<Integer> idsToSend = new ArrayList<>();
        idsToSend.addAll(state.axisEntityIds());
        idsToSend.addAll(state.surfaceEntityIds());
        return tracker.entities().stream()
                .filter(entity -> idsToSend.contains(entity.entityId()))
                .toList();
    }
}
