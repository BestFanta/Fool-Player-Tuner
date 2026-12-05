package dev.fooledit.playertuner;

import dev.fooledit.playertuner.network.C2SUpdatePacket;
import dev.fooledit.playertuner.network.S2CStatePacket;
import dev.fooledit.playertuner.skill.AgeOfMythologySkills;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerTunerService {
    public static final int LOCK_HEALTH = 1;
    public static final int LOCK_FOOD = 1 << 1;
    public static final int LOCK_AIR = 1 << 2;
    public static final int LOCK_MANA = 1 << 3;

    private static final Map<UUID, Map<String, Double>> ORIGINAL_ATTRIBUTE_VALUES = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LOCK_MASKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Double>> PINNED_ATTRIBUTE_VALUES = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Long>> PIN_CORRECTIONS = new ConcurrentHashMap<>();
    private static final String PIN_NBT_KEY = "playertuner_pinned_attributes";
    private static final String ORIGINAL_NBT_KEY = "playertuner_original_attributes";

    private PlayerTunerService() {
    }

    public static boolean canUse(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        return !server.isDedicatedServer() || player.hasPermissions(2) || Config.ALLOW_NON_OP_ON_DEDICATED_SERVER.get();
    }

    public static void clear(ServerPlayer player) {
        UUID id = player.getUUID();
        ORIGINAL_ATTRIBUTE_VALUES.remove(id);
        LOCK_MASKS.remove(id);
        PINNED_ATTRIBUTE_VALUES.remove(id);
        PIN_CORRECTIONS.remove(id);
    }

    public static void apply(ServerPlayer player, C2SUpdatePacket packet) {
        switch (packet.action()) {
            case C2SUpdatePacket.SET_CORE -> setCore(player, packet.key(), packet.value());
            case C2SUpdatePacket.SET_ATTRIBUTE -> changeAttribute(player, packet.key(), packet.value(), AttributeOperation.SET);
            case C2SUpdatePacket.ADD_ATTRIBUTE -> changeAttribute(player, packet.key(), packet.value(), AttributeOperation.ADD);
            case C2SUpdatePacket.MULTIPLY_ATTRIBUTE -> changeAttribute(player, packet.key(), packet.value(), AttributeOperation.MULTIPLY);
            case C2SUpdatePacket.SUBTRACT_ATTRIBUTE -> changeAttribute(player, packet.key(), packet.value(), AttributeOperation.SUBTRACT);
            case C2SUpdatePacket.RESET_ATTRIBUTE -> resetAttribute(player, packet.key());
            case C2SUpdatePacket.RESET_ATTRIBUTE_DEFAULT -> resetAttributeToDefault(player, packet.key());
            case C2SUpdatePacket.TOGGLE_LOCK -> toggleLock(player, packet.key());
            case C2SUpdatePacket.SET_SCHOOL -> AgeOfMythologyCompat.setValue(player, packet.key(), packet.value());
            case C2SUpdatePacket.TOGGLE_ATTRIBUTE_PIN -> toggleAttributePin(player, packet.key());
            case C2SUpdatePacket.ADD_SKILL -> {
                if (AgeOfMythologySkills.isAvailable()) AgeOfMythologySkills.addSkill(player, packet.key());
            }
            case C2SUpdatePacket.REMOVE_SKILL -> {
                if (AgeOfMythologySkills.isAvailable()) AgeOfMythologySkills.removeSkill(player, packet.key());
            }
            case C2SUpdatePacket.CLEAR_SKILLS -> {
                if (AgeOfMythologySkills.isAvailable()) AgeOfMythologySkills.clearSkills(player);
            }
            case C2SUpdatePacket.GIVE_SKILL_RELIC -> {
                if (AgeOfMythologySkills.isAvailable()) AgeOfMythologySkills.giveRelic(player);
            }
            default -> {
            }
        }
    }

    private static void setCore(ServerPlayer player, String key, double rawValue) {
        double maxHealth = player.getMaxHealth();
        double maxMana = IronCompat.getMaxMana(player);
        switch (key) {
            case "health" -> player.setHealth((float) Mth.clamp(rawValue, 0.0D, Math.max(0.0D, maxHealth)));
            case "max_health" -> changeAttribute(player, "minecraft:generic.max_health", rawValue, AttributeOperation.SET);
            case "absorption" -> player.setAbsorptionAmount((float) Mth.clamp(rawValue, 0.0D, 100000.0D));
            case "food" -> player.getFoodData().setFoodLevel((int) Mth.clamp(Math.round(rawValue), 0, 20));
            case "saturation" -> player.getFoodData().setSaturation((float) Mth.clamp(rawValue, 0.0D, 20.0D));
            case "exhaustion" -> player.getFoodData().setExhaustion((float) Mth.clamp(rawValue, 0.0D, 100000.0D));
            case "air" -> player.setAirSupply((int) Mth.clamp(Math.round(rawValue), 0, player.getMaxAirSupply()));
            case "xp_level" -> player.experienceLevel = (int) Mth.clamp(Math.round(rawValue), 0, 1000000);
            case "xp_progress" -> player.experienceProgress = (float) Mth.clamp(rawValue, 0.0D, 0.999999D);
            case "total_xp" -> setTotalExperience(player, (int) Mth.clamp(Math.round(rawValue), 0, Integer.MAX_VALUE - 1));
            case "fire_ticks" -> player.setRemainingFireTicks((int) Mth.clamp(Math.round(rawValue), 0, 1000000));
            case "mana" -> {
                if (IronCompat.isAvailable()) {
                    IronCompat.setMana(player, (float) Mth.clamp(rawValue, 0.0D, Math.max(0.0D, maxMana)));
                }
            }
            case "scale" -> {
                if (PehkuiCompat.isAvailable()) {
                    PehkuiCompat.setBaseScale(player, (float) Mth.clamp(rawValue, 0.01D, 10.0D));
                }
            }
            default -> {
            }
        }
        clampHealth(player);
    }
    private static void changeAttribute(ServerPlayer player, String id, double value, AttributeOperation operation) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(ResourceLocation.tryParse(id));
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        Map<String, Double> originals = originalValues(player);
        if (!originals.containsKey(id)) {
            originals.put(id, instance.getBaseValue());
            persistOriginalValues(player, originals);
        }
        double newValue = switch (operation) {
            case SET -> value;
            case ADD -> instance.getBaseValue() + value;
            case SUBTRACT -> instance.getBaseValue() - value;
            case MULTIPLY -> instance.getBaseValue() * value;
        };
        instance.setBaseValue(newValue);
        updatePinnedValue(player, id, instance.getBaseValue());
        clampHealth(player);
    }
    private enum AttributeOperation {
        SET,
        ADD,
        SUBTRACT,
        MULTIPLY
    }
    private static void resetAttribute(ServerPlayer player, String id) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(ResourceLocation.tryParse(id));
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        Map<String, Double> originals = originalValues(player);
        if (originals == null || !originals.containsKey(id)) {
            return;
        }
        double restored = originals.remove(id);
        persistOriginalValues(player, originals);
        instance.setBaseValue(restored);
        updatePinnedValue(player, id, instance.getBaseValue());
        clampHealth(player);
    }

    private static Map<String, Double> originalValues(ServerPlayer player) {
        return ORIGINAL_ATTRIBUTE_VALUES.computeIfAbsent(player.getUUID(), ignored -> {
            Map<String, Double> values = new ConcurrentHashMap<>();
            CompoundTag tag = player.getPersistentData().getCompound(ORIGINAL_NBT_KEY);
            for (String key : tag.getAllKeys()) {
                values.put(key, tag.getDouble(key));
            }
            return values;
        });
    }

    private static void persistOriginalValues(ServerPlayer player, Map<String, Double> values) {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            tag.putDouble(entry.getKey(), entry.getValue());
        }
        player.getPersistentData().put(ORIGINAL_NBT_KEY, tag);
    }

    private static void resetAttributeToDefault(ServerPlayer player, String id) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(ResourceLocation.tryParse(id));
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        Map<String, Double> originals = originalValues(player);
        if (!originals.containsKey(id)) {
            originals.put(id, instance.getBaseValue());
            persistOriginalValues(player, originals);
        }
        instance.setBaseValue(attribute.getDefaultValue());
        updatePinnedValue(player, id, instance.getBaseValue());
        clampHealth(player);
    }
    private static void toggleAttributePin(ServerPlayer player, String id) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(ResourceLocation.tryParse(id));
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        Map<String, Double> pins = pinnedValues(player);
        if (pins.containsKey(id)) {
            pins.remove(id);
            Map<String, Long> corrections = PIN_CORRECTIONS.get(player.getUUID());
            if (corrections != null) {
                corrections.remove(id);
            }
        } else {
            pins.put(id, instance.getBaseValue());
        }
        persistPinnedValues(player, pins);
    }

    private static Map<String, Double> pinnedValues(ServerPlayer player) {
        return PINNED_ATTRIBUTE_VALUES.computeIfAbsent(player.getUUID(), ignored -> {
            Map<String, Double> values = new ConcurrentHashMap<>();
            CompoundTag tag = player.getPersistentData().getCompound(PIN_NBT_KEY);
            for (String key : tag.getAllKeys()) {
                values.put(key, tag.getDouble(key));
            }
            return values;
        });
    }

    private static void persistPinnedValues(ServerPlayer player, Map<String, Double> values) {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            tag.putDouble(entry.getKey(), entry.getValue());
        }
        player.getPersistentData().put(PIN_NBT_KEY, tag);
    }

    private static void updatePinnedValue(ServerPlayer player, String id, double value) {
        Map<String, Double> pins = PINNED_ATTRIBUTE_VALUES.get(player.getUUID());
        if (pins != null && pins.containsKey(id)) {
            pins.put(id, value);
            persistPinnedValues(player, pins);
        }
    }

    private static void applyPinnedAttributes(ServerPlayer player) {
        Map<String, Double> pins = PINNED_ATTRIBUTE_VALUES.get(player.getUUID());
        if (pins == null) {
            pins = pinnedValues(player);
        }
        if (pins.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (Map.Entry<String, Double> entry : pins.entrySet()) {
            Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(ResourceLocation.tryParse(entry.getKey()));
            if (attribute == null) {
                continue;
            }
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null || !Double.isFinite(entry.getValue())) {
                continue;
            }
            if (Math.abs(instance.getBaseValue() - entry.getValue()) > 1.0E-9D) {
                instance.setBaseValue(entry.getValue());
                PIN_CORRECTIONS.computeIfAbsent(player.getUUID(), ignored -> new ConcurrentHashMap<>())
                        .merge(entry.getKey(), 1L, Long::sum);
                changed = true;
            }
        }
        if (changed) {
            clampHealth(player);
        }
    }

    private static void toggleLock(ServerPlayer player, String key) {
        int bit = lockBit(key);
        if (bit == 0) {
            return;
        }
        LOCK_MASKS.compute(player.getUUID(), (ignored, current) -> {
            int mask = current == null ? 0 : current;
            return (mask ^ bit) & 0x0F;
        });
    }

    private static int lockBit(String key) {
        return switch (key) {
            case "health" -> LOCK_HEALTH;
            case "food" -> LOCK_FOOD;
            case "air" -> LOCK_AIR;
            case "mana" -> LOCK_MANA;
            default -> 0;
        };
    }

    public static void applyLocks(ServerPlayer player) {
        applyPinnedAttributes(player);
        int mask = LOCK_MASKS.getOrDefault(player.getUUID(), 0);
        if ((mask & LOCK_HEALTH) != 0 && player.getHealth() < player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        if ((mask & LOCK_FOOD) != 0) {
            player.getFoodData().setFoodLevel(20);
            player.getFoodData().setSaturation(20.0F);
        }
        if ((mask & LOCK_AIR) != 0 && player.getAirSupply() < player.getMaxAirSupply()) {
            player.setAirSupply(player.getMaxAirSupply());
        }
        if ((mask & LOCK_MANA) != 0 && IronCompat.isAvailable()) {
            float maxMana = IronCompat.getMaxMana(player);
            if (IronCompat.getMana(player) < maxMana - 0.01F) {
                IronCompat.setMana(player, maxMana);
            }
        }
    }

    public static S2CStatePacket createState(ServerPlayer player) {
        List<S2CStatePacket.AttributeRow> rows = new ArrayList<>();
        Map<String, Double> originals = originalValues(player);
        Map<String, Double> pins = pinnedValues(player);
        Map<String, Long> corrections = PIN_CORRECTIONS.getOrDefault(player.getUUID(), Map.of());
        for (Attribute attribute : ForgeRegistries.ATTRIBUTES.getValues()) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            ResourceLocation key = ForgeRegistries.ATTRIBUTES.getKey(attribute);
            if (key == null) {
                continue;
            }
            String id = key.toString();
            double baseValue = instance.getBaseValue();
            double originalBase = originals != null ? originals.getOrDefault(id, baseValue) : baseValue;
            boolean tunerModified = originals != null && originals.containsKey(id);
            boolean pinned = pins.containsKey(id);
            long pinCorrections = corrections.getOrDefault(id, 0L);
            SourceInfo source = attributeSource(key);
            List<S2CStatePacket.AttributeModifierRow> modifiers = new ArrayList<>();
            for (AttributeModifier.Operation operation : AttributeModifier.Operation.values()) {
                for (AttributeModifier modifier : instance.getModifiers(operation)) {
                    modifiers.add(new S2CStatePacket.AttributeModifierRow(modifier.getName(),
                            modifier.getId().toString(), operation.ordinal(), modifier.getAmount()));
                }
            }
            modifiers.sort(Comparator.comparingInt(S2CStatePacket.AttributeModifierRow::operation)
                    .thenComparing(S2CStatePacket.AttributeModifierRow::name)
                    .thenComparingDouble(S2CStatePacket.AttributeModifierRow::amount)
                    .thenComparing(S2CStatePacket.AttributeModifierRow::uuid));
            double fallbackMin = attribute instanceof RangedAttribute ranged ? ranged.getMinValue() : -1000000.0D;
            double fallbackMax = attribute instanceof RangedAttribute ranged ? ranged.getMaxValue() : 1000000.0D;
            double[] range = AttributeLimits.resolve(id, fallbackMin, fallbackMax);
            double min = range[0];
            double max = range[1];
            rows.add(new S2CStatePacket.AttributeRow(id, attribute.getDescriptionId(), attributeKind(attribute, key),
                    baseValue, instance.getValue(), originalBase, tunerModified, pinned, pinCorrections,
                    source.kind(), source.modId(), source.modName(), source.version(),
                    attribute.getDefaultValue(), min, max, List.copyOf(modifiers)));
        }
        rows.sort(Comparator.comparing(S2CStatePacket.AttributeRow::id));

        boolean hasMana = IronCompat.isAvailable();
        float maxMana = hasMana ? IronCompat.getMaxMana(player) : 0.0F;
        float mana = hasMana ? IronCompat.getMana(player) : 0.0F;
        boolean hasScale = PehkuiCompat.isAvailable();
        float scale = hasScale ? PehkuiCompat.getBaseScale(player) : 1.0F;

        boolean hasAom = AgeOfMythologyCompat.isAvailable();
        List<S2CStatePacket.SchoolRow> schoolRows = AgeOfMythologyCompat.createRows(player);
        boolean hasSkillRelic = hasAom && AgeOfMythologySkills.hasRelic(player);
        boolean skillRelicEquipped = hasAom && AgeOfMythologySkills.hasEquippedRelic(player);
        List<String> skillIds = hasAom ? AgeOfMythologySkills.storedSkillIds(player) : List.of();
        return new S2CStatePacket(player.getHealth(), player.getMaxHealth(), player.getAbsorptionAmount(),
                player.getFoodData().getFoodLevel(), player.getFoodData().getSaturationLevel(),
                player.getFoodData().getExhaustionLevel(), player.getAirSupply(), player.getMaxAirSupply(),
                player.experienceLevel, player.experienceProgress, player.totalExperience,
                player.getRemainingFireTicks(), hasMana, mana, maxMana, hasScale, scale,
                LOCK_MASKS.getOrDefault(player.getUUID(), 0), rows, hasAom, schoolRows,
                hasSkillRelic, skillRelicEquipped, skillIds);
    }
    private static SourceInfo attributeSource(ResourceLocation key) {
        String namespace = key.getNamespace();
        if (namespace.equals("minecraft")) {
            return new SourceInfo(AttributeSource.VANILLA, "minecraft", "Minecraft 原版", "");
        }
        if (namespace.equals("forge")) {
            return new SourceInfo(AttributeSource.FORGE, "forge", "Forge 基础扩展", "");
        }
        var container = ModList.get().getModContainerById(namespace);
        if (container.isPresent()) {
            var info = container.get().getModInfo();
            return new SourceInfo(AttributeSource.MOD, info.getModId(), info.getDisplayName(),
                    info.getVersion().toString());
        }
        return new SourceInfo(AttributeSource.UNKNOWN, namespace, "未识别模组", "");
    }

    private record SourceInfo(int kind, String modId, String modName, String version) {
    }
    private static int attributeKind(Attribute attribute, ResourceLocation key) {
        String className = attribute.getClass().getName();
        String namespace = key.getNamespace();
        String path = key.getPath();
        if (namespace.equals("attributeslib") && path.equals("crit_damage")) {
            return ValueKind.MULTIPLIER;
        }
        if (namespace.equals("l2damagetracker") && (path.equals("crit_rate") || path.equals("crit_damage"))) {
            return ValueKind.PERCENT;
        }
        if (namespace.equals("gtbcs_spell_lib") && path.equals("spell_crit_damage")) {
            return ValueKind.MULTIPLIER;
        }
        if (namespace.equals("eeeabsmobs") && path.equals("crit_chance")) {
            return ValueKind.NUMBER;
        }
        if (className.endsWith("BooleanAttribute")) {
            return ValueKind.BOOLEAN;
        }
        if (className.endsWith("PercentBasedAttribute") || className.endsWith("MagicPercentAttribute")
                || path.contains("cooldown") || path.contains("discount") || path.contains("reduction")
                || path.contains("chance") || path.contains("resist") || path.equals("casting_speed")) {
            return ValueKind.PERCENT;
        }
        if ((namespace.equals("irons_spellbooks") || namespace.equals("goety"))
                && (path.equals("spell_power") || path.endsWith("_spell_power") || path.equals("spell_velocity"))) {
            return ValueKind.MULTIPLIER;
        }
        if (namespace.equals("goety") && (path.endsWith("_potency") || path.equals("spell_potency")
                || path.equals("spell_duration") || path.equals("spell_range") || path.equals("spell_burning"))) {
            return ValueKind.INTEGER;
        }
        return ValueKind.NUMBER;
    }
    private static void setTotalExperience(ServerPlayer player, int total) {
        int remaining = total;
        int level = 0;
        while (level < 21863) {
            int needed = xpNeededForLevel(level);
            if (remaining < needed) {
                break;
            }
            remaining -= needed;
            level++;
        }
        player.totalExperience = total;
        player.experienceLevel = level;
        player.experienceProgress = level >= 21863 ? 0.0F : remaining / (float) xpNeededForLevel(level);
    }

    private static int xpNeededForLevel(int level) {
        if (level >= 31) {
            return 9 * level - 158;
        }
        if (level >= 16) {
            return 5 * level - 38;
        }
        return 2 * level + 7;
    }

    private static void clampHealth(ServerPlayer player) {
        float max = player.getMaxHealth();
        if (player.getHealth() > max) {
            player.setHealth(max);
        }
        if (player.getHealth() < 0.0F) {
            player.setHealth(0.0F);
        }
    }
}













