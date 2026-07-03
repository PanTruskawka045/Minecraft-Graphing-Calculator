package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.VarIntCodec;

public record ClientBoundSetSimulationDistancePacket(int simulationDistance) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_SIMULATION_DISTANCE;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, simulationDistance);
    }
}
