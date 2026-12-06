package me.pan_truskawka045.calculator.server;

import me.pan_truskawka045.calculator.graph.GraphSettings;
import me.pan_truskawka045.calculator.graph.GraphSettingsLoader;
import me.pan_truskawka045.calculator.network.connection.NettyServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

public final class GraphServer {
    private static final Logger LOGGER = LoggerFactory.getLogger(GraphServer.class);

    private GraphServer() {
    }

    public static void main(String[] args) throws InterruptedException {
        ServerConfig config = ServerConfig.load(Path.of(args.length > 0 ? args[0] : "config/server.json"));
        GraphSettings settings = GraphSettingsLoader.load(Path.of("config/graph-settings.json"));
        GraphRuntime runtime = new GraphRuntime(config, settings);
        runtime.initializeScene();
        NettyServer server = new NettyServer(config, runtime);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
            runtime.close();
        }, "graph-server-shutdown"));
        server.start();
        LOGGER.info("Minecraft Graph Server listening on {}:{} for Minecraft {} (protocol {})",
                config.getHost(), config.getPort(), ServerConfig.MINECRAFT_VERSION, ServerConfig.PROTOCOL_VERSION);
        new CountDownLatch(1).await();
    }
}
