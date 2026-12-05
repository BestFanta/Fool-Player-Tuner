package dev.fooledit.playertuner;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Soft dependency bridge for Pehkui's base scale. */
public final class PehkuiCompat {
    private static final boolean LOADED = ModList.get().isLoaded("pehkui");
    private static final Object BASE_SCALE_TYPE;
    private static final Method GET_SCALE_DATA;
    private static final Method GET_BASE_SCALE;
    private static final Method SET_BASE_SCALE;
    private static final Method SET_SCALE;
    private static final Method MARK_FOR_SYNC;

    static {
        Object scaleType = null;
        Method getData = null;
        Method getBase = null;
        Method setBase = null;
        Method setScale = null;
        Method mark = null;
        if (LOADED) {
            try {
                Class<?> typesClass = Class.forName("virtuoel.pehkui.api.ScaleTypes");
                Field baseField = typesClass.getField("BASE");
                scaleType = baseField.get(null);
                Class<?> dataClass = Class.forName("virtuoel.pehkui.api.ScaleData");
                getData = scaleType.getClass().getMethod("getScaleData", Entity.class);
                getBase = dataClass.getMethod("getBaseScale");
                setBase = dataClass.getMethod("setBaseScale", float.class);
                setScale = dataClass.getMethod("setScale", float.class);
                mark = dataClass.getMethod("markForSync", boolean.class);
            } catch (ReflectiveOperationException exception) {
                PlayerTunerMod.LOGGER.warn("Pehkui compatibility is unavailable", exception);
            }
        }
        BASE_SCALE_TYPE = scaleType;
        GET_SCALE_DATA = getData;
        GET_BASE_SCALE = getBase;
        SET_BASE_SCALE = setBase;
        SET_SCALE = setScale;
        MARK_FOR_SYNC = mark;
    }

    private PehkuiCompat() {
    }

    public static boolean isAvailable() {
        return LOADED && BASE_SCALE_TYPE != null && GET_SCALE_DATA != null && GET_BASE_SCALE != null && SET_BASE_SCALE != null;
    }

    public static float getBaseScale(ServerPlayer player) {
        if (!isAvailable()) {
            return 1.0F;
        }
        try {
            Object data = GET_SCALE_DATA.invoke(BASE_SCALE_TYPE, player);
            return (float) GET_BASE_SCALE.invoke(data);
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to read Pehkui scale", exception);
            return 1.0F;
        }
    }

    public static void setBaseScale(ServerPlayer player, float value) {
        if (!isAvailable()) {
            return;
        }
        try {
            Object data = GET_SCALE_DATA.invoke(BASE_SCALE_TYPE, player);
            SET_BASE_SCALE.invoke(data, value);
            if (SET_SCALE != null) {
                SET_SCALE.invoke(data, value);
            }
            if (MARK_FOR_SYNC != null) {
                MARK_FOR_SYNC.invoke(data, true);
            }
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to write Pehkui scale", exception);
        }
    }
}
