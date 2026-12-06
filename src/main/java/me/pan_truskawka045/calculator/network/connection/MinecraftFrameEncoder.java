package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

final class MinecraftFrameEncoder extends MessageToByteEncoder<ByteBuf> {
    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) {
        VarIntCodec.write(out, msg.readableBytes());
        out.writeBytes(msg, msg.readerIndex(), msg.readableBytes());
    }
}
