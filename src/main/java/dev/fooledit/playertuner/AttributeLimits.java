package dev.fooledit.playertuner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class AttributeLimits {
    private static volatile Map<String, double[]> limits;

    private AttributeLimits() {
    }

    public static double[] resolve(String id, double fallbackMin, double fallbackMax) {
        double[] override = limits().get(id);
        return override == null ? new double[]{fallbackMin, fallbackMax} : override.clone();
    }

    private static Map<String, double[]> limits() {
        Map<String, double[]> cached = limits;
        if (cached != null) {
            return cached;
        }
        synchronized (AttributeLimits.class) {
            if (limits != null) {
                return limits;
            }
            Map<String, double[]> parsed = new HashMap<>();
            Path config = FMLPaths.CONFIGDIR.get().resolve("attributefix.json");
            if (Files.isRegularFile(config)) {
                try {
                    JsonObject root = JsonParser.parseString(Files.readString(config)).getAsJsonObject();
                    JsonObject attributes = root.getAsJsonObject("attributes");
                    if (attributes != null) {
                        for (var entry : attributes.entrySet()) {
                            JsonObject value = entry.getValue().getAsJsonObject();
                            if (!value.has("enabled") || !value.get("enabled").getAsBoolean()) {
                                continue;
                            }
                            double min = value.getAsJsonObject("min").get("value").getAsDouble();
                            double max = value.getAsJsonObject("max").get("value").getAsDouble();
                            parsed.put(entry.getKey(), new double[]{min, max});
                        }
                    }
                } catch (Exception exception) {
                    PlayerTunerMod.LOGGER.warn("Unable to read AttributeFix limits", exception);
                }
            }
            limits = Map.copyOf(parsed);
            return limits;
        }
    }
}
