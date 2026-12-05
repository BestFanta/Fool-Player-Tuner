package dev.fooledit.playertuner.network;

import dev.fooledit.playertuner.PlayerTunerMod;
import dev.fooledit.playertuner.PlayerTunerService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String PROTOCOL = "5";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PlayerTunerMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );
    private static int packetId;

    private Network() {
    }

    public static void register() {
        CHANNEL.messageBuilder(C2SUpdatePacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SUpdatePacket::encode)
                .decoder(C2SUpdatePacket::new)
                .consumerMainThread((message, context) -> {
                    message.handle(context.get().getSender());
                    context.get().setPacketHandled(true);
                })
                .add();

        CHANNEL.messageBuilder(S2CStatePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CStatePacket::encode)
                .decoder(S2CStatePacket::new)
                .consumerMainThread((message, context) -> {
                    DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                            () -> () -> dev.fooledit.playertuner.client.ClientPacketHandler.handle(message));
                    context.get().setPacketHandled(true);
                })
                .add();
    }

    public static void requestState() {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.REQUEST_STATE, "", 0.0D));
    }

    public static void setCore(String key, double value) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.SET_CORE, key, value));
    }

    public static void setAttribute(String key, double value) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.SET_ATTRIBUTE, key, value));
    }

    public static void resetAttribute(String key) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.RESET_ATTRIBUTE, key, 0.0D));
    }

    public static void addAttribute(String key, double value) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.ADD_ATTRIBUTE, key, value));
    }

    public static void subtractAttribute(String key, double value) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.SUBTRACT_ATTRIBUTE, key, value));
    }
    public static void multiplyAttribute(String key, double value) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.MULTIPLY_ATTRIBUTE, key, value));
    }
    public static void toggleAttributePin(String key) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.TOGGLE_ATTRIBUTE_PIN, key, 0.0D));
    }
    public static void resetAttributeDefault(String key) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.RESET_ATTRIBUTE_DEFAULT, key, 0.0D));
    }
    public static void setSchool(String key, double value) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.SET_SCHOOL, key, value));
    }
    public static void toggleLock(String key) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.TOGGLE_LOCK, key, 0.0D));
    }

    public static void addSkill(String id) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.ADD_SKILL, id, 0.0D));
    }

    public static void removeSkill(String id) {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.REMOVE_SKILL, id, 0.0D));
    }

    public static void clearSkills() {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.CLEAR_SKILLS, "", 0.0D));
    }

    public static void giveSkillRelic() {
        CHANNEL.sendToServer(new C2SUpdatePacket(C2SUpdatePacket.GIVE_SKILL_RELIC, "", 0.0D));
    }

    public static void sendState(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), PlayerTunerService.createState(player));
    }

    public static void forget(ServerPlayer player) {
        // No per-connection state is retained here.
    }
}



