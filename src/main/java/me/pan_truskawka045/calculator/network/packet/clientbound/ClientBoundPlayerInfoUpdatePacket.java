package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;

import java.util.List;
import java.util.UUID;

public record ClientBoundPlayerInfoUpdatePacket(int actions, List<Entry> entries) implements ClientBoundPacket {
    private static final int PLAYER_INFO_ACTIONS = 8;

    public ClientBoundPlayerInfoUpdatePacket {
        entries = List.copyOf(entries);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_UPDATE;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketPayloads.writeFixedBitSet(out, actions, PLAYER_INFO_ACTIONS);
        VarIntCodec.write(out, entries.size());
        for (Entry entry : entries) {
            PacketCodec.writeUuid(out, entry.profile().uuid());
            if ((actions & 0x01) != 0) {
                PacketCodec.writeString(out, entry.profile().name());
                PacketCodec.writeProfileProperties(out, entry.profile().properties());
            }
            if ((actions & 0x02) != 0) {
                ChatSession session = entry.chatSession();
                out.writeBoolean(session != null);
                if (session != null) {
                    PacketCodec.writeUuid(out, session.id());
                    out.writeLong(session.expiresAt());
                    VarIntCodec.write(out, session.publicKey().length);
                    out.writeBytes(session.publicKey());
                    VarIntCodec.write(out, session.signature().length);
                    out.writeBytes(session.signature());
                }
            }
            if ((actions & 0x04) != 0) {
                VarIntCodec.write(out, entry.gameMode());
            }
            if ((actions & 0x08) != 0) {
                out.writeBoolean(entry.listed());
            }
            if ((actions & 0x10) != 0) {
                VarIntCodec.write(out, entry.latency());
            }
            if ((actions & 0x20) != 0) {
                out.writeBoolean(entry.displayName() != null);
                if (entry.displayName() != null) {
                    NbtCodec.writeRootCompound(out, entry.displayName());
                }
            }
            if ((actions & 0x40) != 0) {
                VarIntCodec.write(out, entry.listOrder());
            }
            if ((actions & 0x80) != 0) {
                out.writeBoolean(entry.showHat());
            }
        }
    }

    public record Entry(LoginProfile profile, ChatSession chatSession, int gameMode, boolean listed,
                        int latency, NbtCodec.Compound displayName, int listOrder, boolean showHat) {
    }

    public record ChatSession(UUID id, long expiresAt, byte[] publicKey, byte[] signature) {
        public ChatSession {
            publicKey = publicKey.clone();
            signature = signature.clone();
        }
    }
}
