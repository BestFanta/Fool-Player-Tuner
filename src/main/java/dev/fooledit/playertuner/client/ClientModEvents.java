package dev.fooledit.playertuner.client;

import dev.fooledit.playertuner.PlayerTunerMod;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientModEvents {
    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ClientEvents.OPEN_TUNER);
        PlayerTunerMod.LOGGER.info("Registered Player Tuner key mapping ({})", ClientEvents.OPEN_TUNER.getName());
    }
}
