package dev.fooledit.playertuner.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record C2SUpdatePacket(int action, String key, double value) {
    public static final int REQUEST_STATE = 0;
    public static final int SET_CORE = 1;
    public static final int SET_ATTRIBUTE = 2;
    public static final int RESET_ATTRIBUTE = 3;
    public static final int TOGGLE_LOCK = 4;
    public static final int SET_SCHOOL = 5;
    public static final int ADD_ATTRIBUTE = 6;
    public static final int MULTIPLY_ATTRIBUTE = 7;
    public static final int SUBTRACT_ATTRIBUTE = 8;
    public static final int TOGGLE_ATTRIBUTE_PIN = 9;
    public static final int RESET_ATTRIBUTE_DEFAULT = 10;
    public static final int ADD_SKILL = 11;
    public static final int REMOVE_SKILL = 12;
    public static final int CLEAR_SKILLS = 13;
    public static final int GIVE_SKILL_RELIC = 14;

    public C2SUpdatePacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readUtf(256), buffer.readDouble());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(action);
        buffer.writeUtf(key, 256);
        buffer.writeDouble(value);
    }

    public void handle(ServerPlayer sender) {
        PlayerRequestHandler.handle(sender, this);
    }
}



