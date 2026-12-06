package me.pan_truskawka045.calculator.network.packet.payload;

import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GraphDialogPayload {
    private GraphDialogPayload() {
    }

    public static NbtCodec.Compound toTag(EquationDialog dialog) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("type", NbtCodec.string("minecraft:multi_action"));
        values.put("title", component(dialog.title()));
        values.put("can_close_with_escape", NbtCodec.byteValue(true));
        values.put("pause", NbtCodec.byteValue(false));
        values.put("after_action", NbtCodec.string("close"));
        values.put("inputs", NbtCodec.listOfCompounds(List.of(equationInput(dialog), precisionInput(dialog), colorInput(dialog))));
        values.put("actions", NbtCodec.listOfCompounds(List.of(actionButton("Render", 150, dialog.submitAction()))));
        values.put("exit_action", actionButton("Cancel", 150, dialog.cancelAction()));
        values.put("columns", NbtCodec.intValue(2));
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound equationInput(EquationDialog dialog) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("key", NbtCodec.string(dialog.equationKey()));
        values.put("type", NbtCodec.string("minecraft:text"));
        values.put("width", NbtCodec.intValue(310));
        values.put("label", component(dialog.equationLabel()));
        values.put("label_visible", NbtCodec.byteValue(true));
        values.put("initial", NbtCodec.string(dialog.equationInitialValue()));
        values.put("max_length", NbtCodec.intValue(256));
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound precisionInput(EquationDialog dialog) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("key", NbtCodec.string(dialog.precisionKey()));
        values.put("type", NbtCodec.string("minecraft:number_range"));
        values.put("width", NbtCodec.intValue(310));
        values.put("label", component("Precision"));
        values.put("label_format", NbtCodec.string("options.generic_value"));
        values.put("start", NbtCodec.floatValue(dialog.minPrecision()));
        values.put("end", NbtCodec.floatValue(dialog.maxPrecision()));
        values.put("initial", NbtCodec.floatValue(dialog.precisionInitialValue()));
        values.put("step", NbtCodec.floatValue(dialog.precisionStep()));
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound colorInput(EquationDialog dialog) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("key", NbtCodec.string(dialog.colorKey()));
        values.put("type", NbtCodec.string("minecraft:single_option"));
        values.put("width", NbtCodec.intValue(310));
        values.put("label", component(dialog.colorLabel()));
        values.put("label_visible", NbtCodec.byteValue(true));
        values.put("options", NbtCodec.listOfCompounds(dialog.colorOptions().stream()
                .map(option -> colorOption(option, option.value().equals(dialog.colorInitialValue())))
                .toList()));
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound colorOption(EquationDialog.ColorOption option, boolean initial) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("id", NbtCodec.string(option.value()));
        values.put("display", component(option.label(), option.colorHex()));
        if (initial) {
            values.put("initial", NbtCodec.byteValue(true));
        }
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound actionButton(String label, int width, String actionId) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("label", component(label));
        values.put("width", NbtCodec.intValue(width));
        values.put("action", customAction(actionId));
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound customAction(String actionId) {
        Map<String, NbtCodec.Tag> values = new LinkedHashMap<>();
        values.put("type", NbtCodec.string("minecraft:dynamic/custom"));
        values.put("id", NbtCodec.string("minecraft:" + actionId));
        return NbtCodec.compound(values);
    }

    private static NbtCodec.Compound component(String text) {
        return NbtCodec.compound(Map.of("text", NbtCodec.string(text)));
    }

    private static NbtCodec.Compound component(String text, String color) {
        return NbtCodec.compound(Map.of(
                "text", NbtCodec.string(text),
                "color", NbtCodec.string(color)
        ));
    }
}
