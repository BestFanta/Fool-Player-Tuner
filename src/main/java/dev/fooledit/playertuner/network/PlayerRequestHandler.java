package dev.fooledit.playertuner.network;

import dev.fooledit.playertuner.PlayerTunerService;

public final class PlayerRequestHandler {
    private PlayerRequestHandler() {
    }

    public static void handle(net.minecraft.server.level.ServerPlayer player, C2SUpdatePacket packet) {
        if (player == null || !PlayerTunerService.canUse(player)) {
            return;
        }
        if (packet.action() == C2SUpdatePacket.REQUEST_STATE) {
            Network.sendState(player);
            return;
        }
        PlayerTunerService.apply(player, packet);
        Network.sendState(player);
    }
}
