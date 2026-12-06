package me.pan_truskawka045.calculator.network.packet;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;

import java.util.Arrays;

public record CommandNode(byte flags, String name, int argumentType, int stringType, int[] children) {
    private static final byte COMMAND_TYPE_ROOT = 0;
    private static final byte COMMAND_TYPE_LITERAL = 1;
    private static final byte COMMAND_TYPE_ARGUMENT = 2;
    private static final byte COMMAND_FLAG_EXECUTABLE = 4;
    private static final int ARGUMENT_TYPE_INTEGER = 3;
    private static final int ARGUMENT_TYPE_STRING = 5;
    private static final int STRING_TYPE_GREEDY_PHRASE = 2;

    public CommandNode {
        children = Arrays.copyOf(children, children.length);
    }

    public static CommandNode root(int... children) {
        return new CommandNode(COMMAND_TYPE_ROOT, null, -1, -1, children);
    }

    public static CommandNode literal(String name, boolean executable, int... children) {
        byte flags = COMMAND_TYPE_LITERAL;
        if (executable) {
            flags |= COMMAND_FLAG_EXECUTABLE;
        }
        return new CommandNode(flags, name, -1, -1, children);
    }

    public static CommandNode integerArgument(String name, boolean executable, int... children) {
        byte flags = COMMAND_TYPE_ARGUMENT;
        if (executable) {
            flags |= COMMAND_FLAG_EXECUTABLE;
        }
        return new CommandNode(flags, name, ARGUMENT_TYPE_INTEGER, -1, children);
    }

    public static CommandNode greedyStringArgument(String name, boolean executable, int... children) {
        byte flags = COMMAND_TYPE_ARGUMENT;
        if (executable) {
            flags |= COMMAND_FLAG_EXECUTABLE;
        }
        return new CommandNode(flags, name, ARGUMENT_TYPE_STRING, STRING_TYPE_GREEDY_PHRASE, children);
    }

    public void serialize(ByteBuf out) {
        out.writeByte(flags);
        PacketPayloads.writeVarIntArray(out, children);
        int type = flags & 3;
        if (type == COMMAND_TYPE_LITERAL) {
            PacketCodec.writeString(out, name);
        } else if (type == COMMAND_TYPE_ARGUMENT) {
            PacketCodec.writeString(out, name);
            VarIntCodec.write(out, argumentType);
            if (argumentType == ARGUMENT_TYPE_INTEGER) {
                out.writeByte(0);
            } else if (argumentType == ARGUMENT_TYPE_STRING) {
                VarIntCodec.write(out, stringType);
            }
        }
    }
}
