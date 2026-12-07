package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.entity.BlockDisplayEntity;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityIdAllocator;
import me.pan_truskawka045.calculator.entity.EntityTracker;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphRendererTest {
    @ParameterizedTest
    @ValueSource(ints = {72, 96})
    void defaultLimitsRenderTheCompleteSurfaceAtHighPrecision(int precision) {
        GraphSettings defaults = GraphSettings.defaults();
        GraphSettings settings = new GraphSettings(defaults.xMin(), defaults.xMax(), defaults.zMin(), defaults.zMax(),
                defaults.yMin(), defaults.yMax(), defaults.scale(), precision, defaults.maxPrecision(),
                defaults.maxTriangles(), defaults.maxDisplayEntities());
        String equation = "e^-sqrt(x^2+z^2)";
        GraphState state = new GraphState(equation, precision);
        EntityTracker tracker = new EntityTracker();
        GraphRenderer renderer = new GraphRenderer(new EntityIdAllocator(), tracker);

        GraphMesh mesh = renderer.renderEquation(state, equation, settings);

        int expectedTriangles = 2 * (precision - 1) * (precision - 1);
        assertEquals(expectedTriangles, mesh.triangles().size());
        assertEquals(expectedTriangles * GraphRenderer.displaysPerRenderedTriangle(), state.surfaceEntityIds().size());
    }

    @Test
    void rendersAxesAndLabelsAsDisplayEntities() {
        GraphState state = new GraphState("x + z", 4);
        EntityTracker tracker = new EntityTracker();
        GraphRenderer renderer = new GraphRenderer(new EntityIdAllocator(), tracker);
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -1, 1, 4, 16, 100);

        var axes = renderer.renderAxes(state, settings);

        assertFalse(axes.isEmpty());
        assertTrue(axes.stream().anyMatch(BlockDisplayEntity.class::isInstance));
        assertTrue(axes.stream().anyMatch(TextDisplayEntity.class::isInstance));
        assertEquals(axes.size(), state.axisEntityIds().size());
    }

    @Test
    void renderEquationCreatesSurfaceTextDisplaysAndClearKeepsAxes() {
        GraphState state = new GraphState("x + z", 4);
        EntityTracker tracker = new EntityTracker();
        GraphRenderer renderer = new GraphRenderer(new EntityIdAllocator(), tracker);
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 4, 16, 100);

        renderer.renderAxes(state, settings);
        GraphMesh mesh = renderer.renderEquation(state, "x + z", settings);

        assertEquals(mesh.triangles().size() * GraphRenderer.displaysPerRenderedTriangle(), state.surfaceEntityIds().size());
        int axisCount = state.axisEntityIds().size();
        assertTrue(tracker.entities().stream().anyMatch(TextDisplayEntity.class::isInstance));
        TextDisplayEntity surfaceDisplay = tracker.entities().stream()
            .filter(entity -> state.surfaceEntityIds().contains(entity.entityId()))
            .map(Entity.class::cast)
            .filter(TextDisplayEntity.class::isInstance)
            .map(TextDisplayEntity.class::cast)
            .findFirst()
            .orElseThrow();
        assertEquals(" ", surfaceDisplay.text());
        assertEquals(255, surfaceDisplay.textOpacity());
        assertEquals(null, surfaceDisplay.textColorRgb());
        assertEquals(0x08, surfaceDisplay.styleFlags());
        assertEquals(0xFF000000, surfaceDisplay.backgroundArgb() & 0xFF000000);

        renderer.clearSurface(state);

        assertEquals(axisCount, state.axisEntityIds().size());
        assertEquals(0, state.surfaceEntityIds().size());
        assertEquals(axisCount, tracker.entities().size());
    }

    @Test
    void renderEquationUsesSelectedGraphColorForSurface() {
        GraphState state = new GraphState("x + z", 4);
        EntityTracker tracker = new EntityTracker();
        GraphRenderer renderer = new GraphRenderer(new EntityIdAllocator(), tracker);
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 4, 16, 100);

        renderer.renderEquation(state, "x + z", settings, GraphColor.BLUE);

        TextDisplayEntity surfaceDisplay = tracker.entities().stream()
            .filter(entity -> state.surfaceEntityIds().contains(entity.entityId()))
            .filter(TextDisplayEntity.class::isInstance)
            .map(TextDisplayEntity.class::cast)
            .findFirst()
            .orElseThrow();
        int rgb = surfaceDisplay.backgroundArgb() & 0xFFFFFF;
        assertEquals(GraphColor.BLUE, state.graphColor());
        assertTrue((rgb & 0xFF) > ((rgb >> 8) & 0xFF));
        assertTrue((rgb & 0xFF) > ((rgb >> 16) & 0xFF));
    }

    @Test
    void selectedSurfaceBackgroundKeepsOneRgbHueWithNormalShading() {
        GraphTriangle triangle = GraphTriangle.of(
            new GraphPoint(0.0, 0.0, 0.0, true),
            new GraphPoint(1.0, 0.0, 0.0, true),
            new GraphPoint(0.0, 0.0, 1.0, true)
        );

        int color = GraphRenderer.surfaceBackgroundForTriangle(triangle, GraphColor.RED);

        assertEquals(0xFF000000, color & 0xFF000000);
        assertTrue(((color >> 16) & 0xFF) > ((color >> 8) & 0xFF));
        assertTrue(((color >> 16) & 0xFF) > (color & 0xFF));
    }

    @Test
    void rerenderForPlayerReturnsCurrentScene() {
        GraphState state = new GraphState("x + z", 4);
        EntityTracker tracker = new EntityTracker();
        GraphRenderer renderer = new GraphRenderer(new EntityIdAllocator(), tracker);
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 3, 16, 100);

        renderer.renderAxes(state, settings);
        renderer.renderEquation(state, "x + z", settings);

        assertEquals(state.axisEntityIds().size() + state.surfaceEntityIds().size(), renderer.rerenderForPlayer(state).size());
    }

    @Test
    void renderEquationCapsSurfaceDisplaysAtConfiguredLimit() {
        GraphState state = new GraphState("x + z", 4);
        EntityTracker tracker = new EntityTracker();
        GraphRenderer renderer = new GraphRenderer(new EntityIdAllocator(), tracker);
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 5, 16, 100, 7);

        renderer.renderEquation(state, "x + z", settings);

        assertEquals(7, state.surfaceEntityIds().size());
    }

    @Test
    void surfaceBackgroundVariesByTriangleHeight() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 4, 16, 100);
        GraphTriangle low = GraphTriangle.of(
            new GraphPoint(0.0, -10.0, 0.0, true),
            new GraphPoint(1.0, -10.0, 0.0, true),
            new GraphPoint(0.0, -10.0, 1.0, true)
        );
        GraphTriangle high = GraphTriangle.of(
            new GraphPoint(0.0, 10.0, 0.0, true),
            new GraphPoint(1.0, 10.0, 0.0, true),
            new GraphPoint(0.0, 10.0, 1.0, true)
        );

        int lowColor = GraphRenderer.surfaceBackgroundForTriangle(low, settings);
        int highColor = GraphRenderer.surfaceBackgroundForTriangle(high, settings);

        assertEquals(0xFF000000, lowColor & 0xFF000000);
        assertEquals(0xFF000000, highColor & 0xFF000000);
        assertFalse(lowColor == highColor);
    }

    @Test
    void surfaceBackgroundUsesTriangleNormalForShading() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 4, 16, 100);
        GraphTriangle lit = GraphTriangle.of(
            new GraphPoint(0.0, 0.0, 0.0, true),
            new GraphPoint(1.0, 0.0, 0.0, true),
            new GraphPoint(0.0, 0.0, 1.0, true)
        );
        GraphTriangle shaded = GraphTriangle.of(
            new GraphPoint(0.0, 0.0, 0.0, true),
            new GraphPoint(0.0, 1.0, 0.0, true),
            new GraphPoint(0.0, 0.0, 1.0, true)
        );

        int litColor = GraphRenderer.surfaceBackgroundForTriangle(lit, settings);
        int shadedColor = GraphRenderer.surfaceBackgroundForTriangle(shaded, settings);

        assertFalse(litColor == shadedColor);
        assertTrue(rgbBrightness(litColor) > rgbBrightness(shadedColor));
    }

    private static int rgbBrightness(int argb) {
        return ((argb >> 16) & 0xFF) + ((argb >> 8) & 0xFF) + (argb & 0xFF);
    }
}
