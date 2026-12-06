package me.pan_truskawka045.calculator.network.connection;

import me.pan_truskawka045.calculator.server.ServerConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class NettyServerTest {
    @Test
    void startsAndStopsOnEphemeralPort() {
        ServerConfig config = new ServerConfig("127.0.0.1", 0, 4, 4, "graph_world",
            "sin(x) * cos(z)", -10, 10, -10, 10, -10, 10, 1.0, 32, 96, 20_000, 60_000, 2_000, false);
        NettyServer server = new NettyServer(config);
        assertDoesNotThrow(() -> {
            server.start();
            server.stop();
        });
    }
}
