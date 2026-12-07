package me.pan_truskawka045.calculator.network.connection;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.flush.FlushConsolidationHandler;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.ServerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NettyServer {
    private static final Logger LOGGER = LoggerFactory.getLogger(NettyServer.class);

    private final ServerConfig config;
    private final GraphRuntime runtime;
    private final boolean ownsRuntime;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel channel;

    public NettyServer(ServerConfig config) {
        this(config, new GraphRuntime(config), true);
    }

    public NettyServer(ServerConfig config, GraphRuntime runtime) {
        this(config, runtime, false);
    }

    private NettyServer(ServerConfig config, GraphRuntime runtime, boolean ownsRuntime) {
        this.config = config;
        this.runtime = runtime;
        this.ownsRuntime = ownsRuntime;
    }

    public void start() throws InterruptedException {
        runtime.initializeScene();
        bossGroup = new MultiThreadIoEventLoopGroup(1, NioIoHandler.newFactory());
        workerGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        ServerBootstrap bootstrap = new ServerBootstrap()
                .group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .option(ChannelOption.SO_BACKLOG, 128)
                .childOption(ChannelOption.TCP_NODELAY, true)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline()
                                .addLast("flushConsolidation", new FlushConsolidationHandler(128, true))
                                .addLast("frameDecoder", new MinecraftFrameDecoder(2 * 1024 * 1024))
                                .addLast("frameEncoder", new MinecraftFrameEncoder())
                                .addLast("connection", new MinecraftConnection(config, runtime));
                    }
                });
        ChannelFuture future = bootstrap.bind(config.getHost(), config.getPort()).sync();
        channel = future.channel();
    }

    public void stop() {
        LOGGER.info("Stopping Minecraft Graph Server");
        if (channel != null) {
            channel.close().awaitUninterruptibly();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully().awaitUninterruptibly();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully().awaitUninterruptibly();
        }
        if (ownsRuntime) {
            runtime.close();
        }
    }
}
