package dev.fooledit.playertuner;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Soft dependency bridge for Iron's Spellbooks. */
public final class IronCompat {
    private static final boolean LOADED = ModList.get().isLoaded("irons_spellbooks");
    private static final Method GET_MAGIC_DATA;
    private static final Method GET_MANA;
    private static final Method SET_MANA;
    private static final Constructor<?> SYNC_PACKET_CONSTRUCTOR;
    private static final Method SEND_TO_PLAYER;

    static {
        Method getData = null;
        Method getMana = null;
        Method setMana = null;
        Constructor<?> syncCtor = null;
        Method send = null;
        if (LOADED) {
            try {
                Class<?> dataClass = Class.forName("io.redspace.ironsspellbooks.api.magic.MagicData");
                Class<?> packetClass = Class.forName("io.redspace.ironsspellbooks.network.SyncManaPacket");
                Class<?> distributorClass = Class.forName("io.redspace.ironsspellbooks.setup.PacketDistributor");
                getData = dataClass.getMethod("getPlayerMagicData", net.minecraft.world.entity.LivingEntity.class);
                getMana = dataClass.getMethod("getMana");
                setMana = dataClass.getMethod("setMana", float.class);
                syncCtor = packetClass.getConstructor(dataClass);
                send = distributorClass.getMethod("sendToPlayer", ServerPlayer.class, Object.class);
            } catch (ReflectiveOperationException exception) {
                PlayerTunerMod.LOGGER.warn("Iron's Spellbooks compatibility is unavailable", exception);
            }
        }
        GET_MAGIC_DATA = getData;
        GET_MANA = getMana;
        SET_MANA = setMana;
        SYNC_PACKET_CONSTRUCTOR = syncCtor;
        SEND_TO_PLAYER = send;
    }

    private IronCompat() {
    }

    public static boolean isAvailable() {
        return LOADED && GET_MAGIC_DATA != null && GET_MANA != null && SET_MANA != null;
    }

    public static float getMana(ServerPlayer player) {
        if (!isAvailable()) {
            return 0.0F;
        }
        try {
            Object data = GET_MAGIC_DATA.invoke(null, player);
            return (float) GET_MANA.invoke(data);
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to read Iron's Spellbooks mana", exception);
            return 0.0F;
        }
    }

    public static void setMana(ServerPlayer player, float value) {
        if (!isAvailable()) {
            return;
        }
        try {
            Object data = GET_MAGIC_DATA.invoke(null, player);
            SET_MANA.invoke(data, value);
            if (SYNC_PACKET_CONSTRUCTOR != null && SEND_TO_PLAYER != null) {
                Object packet = SYNC_PACKET_CONSTRUCTOR.newInstance(data);
                SEND_TO_PLAYER.invoke(null, player, packet);
            }
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to write Iron's Spellbooks mana", exception);
        }
    }

    public static float getMaxMana(ServerPlayer player) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks", "max_mana"));
        if (attribute == null) {
            return 0.0F;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        return instance == null ? (float) attribute.getDefaultValue() : (float) instance.getValue();
    }
}
