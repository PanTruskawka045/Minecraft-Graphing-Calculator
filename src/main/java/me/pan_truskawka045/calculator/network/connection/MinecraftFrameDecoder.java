package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.List;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MinecraftFrameDecoder extends ByteToMessageDecoder {
    private final int maxPacketSize;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        in.markReaderIndex();
        int length = 0;
        int shift = 0;
        for (int i = 0; i < VarIntCodec.MAX_BYTES; i++) {
            if (!in.isReadable()) {
                in.resetReaderIndex();
                return;
            }
            byte current = in.readByte();
            length |= (current & 0x7F) << shift;
            if ((current & 0x80) == 0) {
                if (length > maxPacketSize) {
                    throw new IllegalArgumentException("Packet length exceeds limit: " + length);
                }
                if (in.readableBytes() < length) {
                    in.resetReaderIndex();
                    return;
                }
                out.add(in.readRetainedSlice(length));
                return;
            }
            shift += 7;
        }
        throw new IllegalArgumentException("Frame length VarInt is too large");
    }
}
