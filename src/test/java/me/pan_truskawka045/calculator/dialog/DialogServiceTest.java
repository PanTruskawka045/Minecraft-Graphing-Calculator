package me.pan_truskawka045.calculator.dialog;

import me.pan_truskawka045.calculator.graph.GraphState;
import me.pan_truskawka045.calculator.graph.GraphColor;
import org.junit.jupiter.api.Test;
import me.pan_truskawka045.calculator.server.ServerConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DialogServiceTest {
    @Test
    void createsEquationDialogFromCurrentState() {
        GraphState state = new GraphState("x + z", 12, GraphColor.BLUE);
        EquationDialog dialog = new DialogService(ServerConfig.defaults(), state).equationDialog();

        assertEquals("Graph Function", dialog.title());
        assertEquals("f(x, z) =", dialog.equationLabel());
        assertEquals("x + z", dialog.equationInitialValue());
        assertEquals(12, dialog.precisionInitialValue());
        assertEquals(ServerConfig.defaults().getMaxPrecision(), dialog.maxPrecision());
        assertEquals("color", dialog.colorKey());
        assertEquals("blue", dialog.colorInitialValue());
        assertEquals("Graph Color: ", dialog.colorLabel());
        EquationDialog.ColorOption blue = dialog.colorOptions().stream()
            .filter(option -> option.value().equals("blue"))
            .findFirst()
            .orElseThrow();
        assertEquals("Blue", blue.label());
        assertEquals(GraphColor.BLUE.hex(), blue.colorHex());
    }
}
