package me.pan_truskawka045.calculator.graph;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GraphSettingsLoader {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private GraphSettingsLoader() {
    }

    public static GraphSettings load(Path path) {
        if (!Files.exists(path)) {
            GraphSettings defaults = GraphSettings.defaults();
            writeDefaults(path, defaults);
            return defaults;
        }
        try {
            return OBJECT_MAPPER.readValue(path.toFile(), GraphSettings.class);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read graph settings " + path, e);
        }
    }

    private static void writeDefaults(Path path, GraphSettings defaults) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            OBJECT_MAPPER.writeValue(path.toFile(), defaults);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create default graph settings " + path, e);
        }
    }
}
