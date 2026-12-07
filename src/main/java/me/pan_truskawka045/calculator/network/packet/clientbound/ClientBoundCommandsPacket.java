package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.CommandNode;

import java.util.Arrays;

public record ClientBoundCommandsPacket(CommandNode[] nodes, int rootIndex) implements ClientBoundPacket {
    public ClientBoundCommandsPacket {
        nodes = Arrays.copyOf(nodes, nodes.length);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_COMMANDS;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, nodes.length);
        for (CommandNode node : nodes) {
            node.serialize(out);
        }
        VarIntCodec.write(out, rootIndex);
    }
}
