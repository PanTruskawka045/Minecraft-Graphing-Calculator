package me.pan_truskawka045.calculator.chat;

import me.pan_truskawka045.calculator.graph.GraphState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandDispatcherTest {
    @Test
    void graphCommandRequestsDialog() {
        CommandDispatcher dispatcher = new CommandDispatcher(new GraphState("x", 8), "sin(x)", 32);
        CommandResult result = dispatcher.dispatch("/graph");

        assertTrue(result.handled());
        assertTrue(result.openDialog());
    }

    @Test
    void clearRemovesSurfaceIdsOnly() {
        GraphState state = new GraphState("x", 8);
        state.setAxisEntityIds(List.of(1, 2));
        state.replaceSurfaceEntityIds(List.of(3, 4));
        CommandDispatcher dispatcher = new CommandDispatcher(state, "sin(x)", 32);

        CommandResult result = dispatcher.dispatch("/graph clear");

        assertTrue(result.clearSurface());
        assertEquals(List.of(1, 2), state.axisEntityIds());
        assertEquals(List.of(3, 4), state.surfaceEntityIds());
    }

    @Test
    void resetRequestsDefaultsWithoutMutatingState() {
        GraphState state = new GraphState("x", 8);
        CommandDispatcher dispatcher = new CommandDispatcher(state, "sin(x) * cos(z)", 32);

        CommandResult result = dispatcher.dispatch("/graph reset");

        assertTrue(result.handled());
        assertTrue(result.resetGraph());
        assertEquals("sin(x) * cos(z)", result.equation());
        assertEquals(32, result.precision());
        assertEquals("x", state.equation());
        assertEquals(8, state.precision());
    }

    @Test
    void setCommandRequestsRender() {
        CommandDispatcher dispatcher = new CommandDispatcher(new GraphState("x", 8), "sin(x)", 32);

        CommandResult result = dispatcher.dispatch("/graph set 12 sin(x) * cos(z)");

        assertTrue(result.handled());
        assertEquals("sin(x) * cos(z)", result.equation());
        assertEquals(12, result.precision());
    }

    @Test
    void setCommandRejectsBadPrecision() {
        CommandDispatcher dispatcher = new CommandDispatcher(new GraphState("x", 8), "sin(x)", 32);

        assertFalse(dispatcher.dispatch("/graph set high x").handled());
    }

    @Test
    void infoCommandReportsEquationPrecisionAndRanges() {
        CommandDispatcher dispatcher = new CommandDispatcher(new GraphState("x + z", 12), "sin(x)", 32,
            -2.0, 3.0, -4.0, 5.0, -6.0, 7.0);

        CommandResult result = dispatcher.dispatch("/graph info");

        assertTrue(result.handled());
        assertEquals("Equation: x + z, precision: 12, xRange: [-2.0, 3.0], zRange: [-4.0, 5.0], yRange: [-6.0, 7.0]",
            result.message());
    }

    @Test
    void debugTriangleCommandIsHandled() {
        CommandDispatcher dispatcher = new CommandDispatcher(new GraphState("x", 8), "sin(x)", 32);

        CommandResult result = dispatcher.dispatch("/graph debug triangle");

        assertTrue(result.handled());
        assertEquals("Debug triangle requested", result.message());
    }

    @Test
    void unknownCommandIsNotHandled() {
        CommandDispatcher dispatcher = new CommandDispatcher(new GraphState("x", 8), "sin(x)", 32);

        assertFalse(dispatcher.dispatch("/other").handled());
    }
}
