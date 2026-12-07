package me.pan_truskawka045.calculator.server;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.pan_truskawka045.calculator.math.EquationException;
import me.pan_truskawka045.calculator.math.EquationParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public final class ServerConfig {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    public static final int PROTOCOL_VERSION = 774;
    public static final String MINECRAFT_VERSION = "1.21.11";

    private String host = "0.0.0.0";
    private int port = 25565;
    private int viewDistance = 4;
    private int simulationDistance = 4;
    private String worldName = "graph_world";
    private String defaultEquation = "sin(x) * cos(z)";
    private double xMin = -10.0;
    private double xMax = 10.0;
    private double zMin = -10.0;
    private double zMax = 10.0;
    private double yMin = -10.0;
    private double yMax = 10.0;
    private double scale = 1.0;
    private int defaultPrecision = 32;
    private int maxPrecision = 96;
    private int maxTriangles = 20_000;
    private int maxDisplayEntities = 120_000;
    private int renderTimeoutMillis = 2_000;
    private boolean debug;

    public static ServerConfig defaults() {
        return new ServerConfig();
    }

    public static ServerConfig load(Path path) {
        if (!Files.exists(path)) {
            ServerConfig defaults = defaults();
            writeDefaults(path, defaults);
            return defaults;
        }
        try {
            ServerConfig config = OBJECT_MAPPER.readValue(Files.readString(path), ServerConfig.class);
            config.validate();
            return config;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config " + path, e);
        }
    }

    private static void writeDefaults(Path path, ServerConfig defaults) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            OBJECT_MAPPER.writeValue(path.toFile(), defaults);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create default config " + path, e);
        }
    }

    void validate() {
        validateNotBlank("host", host);
        validateNotBlank("worldName", worldName);
        validateNotBlank("defaultEquation", defaultEquation);
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("port must be between 0 and 65535");
        }
        if (viewDistance < 1) {
            throw new IllegalArgumentException("viewDistance must be positive");
        }
        if (simulationDistance < 1) {
            throw new IllegalArgumentException("simulationDistance must be positive");
        }
        validateRange("x", xMin, xMax);
        validateRange("z", zMin, zMax);
        validateRange("y", yMin, yMax);
        if (!Double.isFinite(scale) || scale <= 0.0) {
            throw new IllegalArgumentException("scale must be positive");
        }
        if (defaultPrecision < 2) {
            throw new IllegalArgumentException("defaultPrecision must be at least 2");
        }
        if (maxPrecision < 2) {
            throw new IllegalArgumentException("maxPrecision must be at least 2");
        }
        if (maxTriangles < 1) {
            throw new IllegalArgumentException("maxTriangles must be positive");
        }
        if (maxDisplayEntities < 1) {
            throw new IllegalArgumentException("maxDisplayEntities must be positive");
        }
        if (renderTimeoutMillis < 1) {
            throw new IllegalArgumentException("renderTimeoutMillis must be positive");
        }
        try {
            EquationParser.parse(defaultEquation);
        } catch (EquationException e) {
            throw new IllegalArgumentException("defaultEquation is invalid: " + e.getMessage(), e);
        }
    }

    private static void validateNotBlank(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    private static void validateRange(String axis, double min, double max) {
        if (!Double.isFinite(min) || !Double.isFinite(max)) {
            throw new IllegalArgumentException(axis + " range values must be finite");
        }
        if (min >= max) {
            throw new IllegalArgumentException(axis + " range min must be less than max");
        }
    }
}
