package dev.fooledit.playertuner;

import dev.fooledit.playertuner.network.S2CStatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.IItemHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Comparator;
import java.util.Set;

/** Soft dependency bridge for Age of Mythology traveler records and the Blood Core. */
public final class AgeOfMythologyCompat {
    private static final boolean LOADED = ModList.get().isLoaded("ageofmythology");
    private static final Class<?> TRAVEL_SERVICE;
    private static final Class<?> RECORD_DIMENSION;
    private static final Class<?> PLAYER_DATA;
    private static final Class<?> BLOOD_CORE;
    private static final Method CANONICAL_DIMENSIONS;
    private static final Field DIMENSION_ID;
    private static final Field ACTIVE_COUNT;
    private static final Field MAX_HEALTH;
    private static final Field ATTACK;
    private static final Field CAPABILITY_INSTANCE;
    private static final Method GET_CAPABILITY;
    private static final Method GET_VISIT_BIOMES;
    private static final Method SET_VISIT_BIOMES;
    private static final Method SYNC_PLAYER_DATA;
    private static final Method GET_CORE_LEVEL;
    private static final Method SET_CORE_LEVEL;
    private static final Method GET_KILL_COUNT;
    private static final Method SET_KILL_COUNT;
    private static final Method GET_UPGRADE_KILL_COUNT;
    private static final Method SET_UPGRADE_KILL_COUNT;
    private static final Method RECONCILE_ATTRIBUTES;
    private static final Method CURIOS_GET_INVENTORY;
    private static final Class<?> CURIOS_HANDLER;
    private static final Method GET_EQUIPPED_CURIOS;
    private static final Method GET_FOOD_LIST;
    private static final Method SET_FOOD_LIST;
    private static final Method IS_RECORDABLE;
    private static final Method GLUTTONY_REFRESH;
    private static final Method GET_ASCETIC_DECAY;
    private static final Method SET_ASCETIC_DECAY;
    private static volatile List<String> FOOD_CANDIDATES;

    static {
        Class<?> travelService = null;
        Class<?> recordDimension = null;
        Class<?> playerData = null;
        Class<?> bloodCore = null;
        Method canonicalDimensions = null;
        Field dimensionId = null;
        Field activeCount = null;
        Field maxHealth = null;
        Field attack = null;
        Field capabilityInstance = null;
        Method getCapability = null;
        Method getVisitBiomes = null;
        Method setVisitBiomes = null;
        Method syncPlayerData = null;
        Method getCoreLevel = null;
        Method setCoreLevel = null;
        Method getKillCount = null;
        Method setKillCount = null;
        Method getUpgradeKillCount = null;
        Method setUpgradeKillCount = null;
        Method reconcileAttributes = null;
        Method curiosGetInventory = null;
        Class<?> curiosHandler = null;
        Method getEquippedCurios = null;
        Method getFoodList = null;
        Method setFoodList = null;
        Method isRecordable = null;
        Method gluttonyRefresh = null;
        Method getAsceticDecay = null;
        Method setAsceticDecay = null;
        if (LOADED) {
            try {
                travelService = Class.forName("com.kurome.ageofmythology.item.travel.TravelProgressService");
                recordDimension = Class.forName("com.kurome.ageofmythology.item.travel.TravelSkullItem$RecordDimension");
                playerData = Class.forName("com.kurome.ageofmythology.capability.api.IPlayerData");
                bloodCore = Class.forName("com.kurome.ageofmythology.item.blood.BloodCoreItem");
                canonicalDimensions = travelService.getMethod("canonicalDimensions");
                dimensionId = recordDimension.getField("dimension");
                activeCount = recordDimension.getField("activeCount");
                maxHealth = recordDimension.getField("maxHealth");
                attack = recordDimension.getField("attack");
                capabilityInstance = Class.forName("com.kurome.ageofmythology.capability.PlayerDataCapability").getField("INSTANCE");
                getCapability = Class.forName("com.kurome.ageofmythology.utils.CapabilityUtil")
                        .getMethod("getCapability", Entity.class, Capability.class);
                getVisitBiomes = playerData.getMethod("getVisitBiomes");
                setVisitBiomes = playerData.getMethod("setVisitBiomes", Set.class);
                syncPlayerData = playerData.getMethod("sync", Player.class);
                getCoreLevel = bloodCore.getMethod("getCoreLevel", ItemStack.class);
                setCoreLevel = bloodCore.getMethod("setCoreLevel", ItemStack.class, int.class);
                getKillCount = bloodCore.getMethod("getKillCount", ItemStack.class);
                setKillCount = bloodCore.getMethod("setKillCount", ItemStack.class, double.class);
                getUpgradeKillCount = bloodCore.getMethod("getUpgradeKillCount", ItemStack.class);
                setUpgradeKillCount = bloodCore.getMethod("setUpgradeKillCount", ItemStack.class, double.class);
                reconcileAttributes = bloodCore.getDeclaredMethod("reconcileGrowthAttributes", LivingEntity.class, ItemStack.class);
                reconcileAttributes.setAccessible(true);
                Class<?> curiosApi = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                curiosGetInventory = curiosApi.getMethod("getCuriosInventory", LivingEntity.class);
                curiosHandler = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
                getEquippedCurios = curiosHandler.getMethod("getEquippedCurios");
                getFoodList = playerData.getMethod("getFoodList");
                setFoodList = playerData.getMethod("setFoodList", Set.class);
                isRecordable = Class.forName("com.kurome.ageofmythology.item.foodie.FoodRecordService")
                        .getMethod("isRecordable", Item.class);
                gluttonyRefresh = Class.forName("com.kurome.ageofmythology.tarot.gluttony.saturation.GluttonySoulSaturationService")
                        .getMethod("refresh", ServerPlayer.class);
                Class<?> asceticState = Class.forName("com.kurome.ageofmythology.tarot.ascetic.AsceticControllerState");
                getAsceticDecay = asceticState.getMethod("decayPercent", Player.class);
                setAsceticDecay = asceticState.getMethod("setDecayPercent", Player.class, int.class);
            } catch (ReflectiveOperationException exception) {
                PlayerTunerMod.LOGGER.warn("Age of Mythology compatibility is unavailable", exception);
            }
        }
        TRAVEL_SERVICE = travelService;
        RECORD_DIMENSION = recordDimension;
        PLAYER_DATA = playerData;
        BLOOD_CORE = bloodCore;
        CANONICAL_DIMENSIONS = canonicalDimensions;
        DIMENSION_ID = dimensionId;
        ACTIVE_COUNT = activeCount;
        MAX_HEALTH = maxHealth;
        ATTACK = attack;
        CAPABILITY_INSTANCE = capabilityInstance;
        GET_CAPABILITY = getCapability;
        GET_VISIT_BIOMES = getVisitBiomes;
        SET_VISIT_BIOMES = setVisitBiomes;
        SYNC_PLAYER_DATA = syncPlayerData;
        GET_CORE_LEVEL = getCoreLevel;
        SET_CORE_LEVEL = setCoreLevel;
        GET_KILL_COUNT = getKillCount;
        SET_KILL_COUNT = setKillCount;
        GET_UPGRADE_KILL_COUNT = getUpgradeKillCount;
        SET_UPGRADE_KILL_COUNT = setUpgradeKillCount;
        RECONCILE_ATTRIBUTES = reconcileAttributes;
        CURIOS_GET_INVENTORY = curiosGetInventory;
        CURIOS_HANDLER = curiosHandler;
        GET_EQUIPPED_CURIOS = getEquippedCurios;
        GET_FOOD_LIST = getFoodList;
        SET_FOOD_LIST = setFoodList;
        IS_RECORDABLE = isRecordable;
        GLUTTONY_REFRESH = gluttonyRefresh;
        GET_ASCETIC_DECAY = getAsceticDecay;
        SET_ASCETIC_DECAY = setAsceticDecay;
    }

    private AgeOfMythologyCompat() {
    }

    public static boolean isAvailable() {
        return LOADED && TRAVEL_SERVICE != null && BLOOD_CORE != null
                && GET_FOOD_LIST != null && SET_FOOD_LIST != null && GLUTTONY_REFRESH != null
                && GET_ASCETIC_DECAY != null && SET_ASCETIC_DECAY != null;
    }

    public static List<S2CStatePacket.SchoolRow> createRows(ServerPlayer player) {
        if (!isAvailable()) {
            return List.of();
        }
        List<S2CStatePacket.SchoolRow> rows = new ArrayList<>();
        try {
            Object data = playerData(player);
            Set<String> visits = currentVisits(data);
            for (DimensionInfo dimension : dimensions()) {
                rows.add(new S2CStatePacket.SchoolRow("travel:" + dimension.id(), ValueKind.INTEGER,
                        countVisits(visits, dimension.id()), dimension.activeCount()));
            }
            Set<String> foods = currentFoods(data);
            rows.add(new S2CStatePacket.SchoolRow("gourmet:food_count", ValueKind.INTEGER,
                    foods.size(), foodCandidates().size()));
            int decay = ((Number) GET_ASCETIC_DECAY.invoke(null, player)).intValue();
            rows.add(new S2CStatePacket.SchoolRow("ascetic:decay_percent", ValueKind.INTEGER, decay, 100.0D));
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to read traveler, gourmet, or ascetic progress", exception);
        }

        ItemStack bloodCore = findBloodCore(player);
        if (!bloodCore.isEmpty()) {
            try {
                rows.add(new S2CStatePacket.SchoolRow("blood:level", ValueKind.INTEGER,
                        number(GET_CORE_LEVEL, bloodCore), 6.0D));
                rows.add(new S2CStatePacket.SchoolRow("blood:kill_count", ValueKind.INTEGER,
                        number(GET_KILL_COUNT, bloodCore), 1000000000.0D));
                rows.add(new S2CStatePacket.SchoolRow("blood:upgrade_kill_count", ValueKind.INTEGER,
                        number(GET_UPGRADE_KILL_COUNT, bloodCore), 1000000000.0D));
            } catch (ReflectiveOperationException exception) {
                PlayerTunerMod.LOGGER.debug("Unable to read Blood Core progress", exception);
            }
        }
        return rows;
    }

    public static void setValue(ServerPlayer player, String key, double value) {
        if (!isAvailable()) {
            return;
        }
        if (key.startsWith("travel:")) {
            setTravelCount(player, key.substring("travel:".length()), (int) Math.round(value));
        } else if (key.equals("gourmet:food_count")) {
            setFoodCount(player, (int) Math.round(value));
        } else if (key.equals("ascetic:decay_percent")) {
            setAsceticDecay(player, (int) Math.round(value));
        } else if (key.startsWith("blood:")) {
            setBloodCoreValue(player, key.substring("blood:".length()), value);
        }
    }

    private static void setTravelCount(ServerPlayer player, String dimensionId, int requested) {
        try {
            DimensionInfo dimension = dimensions().stream()
                    .filter(candidate -> candidate.id().equals(dimensionId))
                    .findFirst()
                    .orElse(null);
            if (dimension == null) {
                return;
            }
            int count = Math.max(0, requested);
            Object data = playerData(player);
            Set<String> current = currentVisits(data);
            Set<String> updated = new HashSet<>(current);
            String prefix = dimensionId + ":";
            updated.removeIf(entry -> entry.startsWith(prefix));
            for (int i = 0; i < count; i++) {
                updated.add(dimensionId + ":biome.ageofmythology.debug_travel_" + dimensionId + "_" + i);
            }
            SET_VISIT_BIOMES.invoke(data, updated);
            SYNC_PLAYER_DATA.invoke(data, player);
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to write traveler biome records", exception);
        }
    }

    private static void setAsceticDecay(ServerPlayer player, int value) {
        try {
            SET_ASCETIC_DECAY.invoke(null, player, Math.max(1, Math.min(100, value)));
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to write ascetic decay percent", exception);
        }
    }

    private static void setFoodCount(ServerPlayer player, int requested) {
        try {
            Object data = playerData(player);
            LinkedHashSet<String> selected = new LinkedHashSet<>(currentFoods(data));
            int target = Math.max(0, Math.min(requested, foodCandidates().size()));
            if (selected.size() > target) {
                List<String> values = new ArrayList<>(selected);
                selected = new LinkedHashSet<>(values.subList(0, target));
            } else if (selected.size() < target) {
                for (String candidate : foodCandidates()) {
                    if (selected.size() >= target) {
                        break;
                    }
                    selected.add(candidate);
                }
            }
            SET_FOOD_LIST.invoke(data, selected);
            SYNC_PLAYER_DATA.invoke(data, player);
            GLUTTONY_REFRESH.invoke(null, player);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to write gourmet food records", exception);
        }
    }
    private static void setBloodCoreValue(ServerPlayer player, String key, double value) {
        ItemStack stack = findBloodCore(player);
        if (stack.isEmpty()) {
            return;
        }
        try {
            switch (key) {
                case "level" -> SET_CORE_LEVEL.invoke(null, stack, (int) Math.max(0, Math.min(6, Math.round(value))));
                case "kill_count" -> SET_KILL_COUNT.invoke(null, stack, Math.max(0.0D, Math.min(1000000000.0D, value)));
                case "upgrade_kill_count" -> SET_UPGRADE_KILL_COUNT.invoke(null, stack,
                        Math.max(0.0D, Math.min(1000000000.0D, value)));
                default -> {
                    return;
                }
            }
            RECONCILE_ATTRIBUTES.invoke(stack.getItem(), player, stack);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        } catch (ReflectiveOperationException exception) {
            PlayerTunerMod.LOGGER.debug("Unable to write Blood Core progress", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static Set<String> currentFoods(Object data) throws ReflectiveOperationException {
        return new LinkedHashSet<>((Set<String>) GET_FOOD_LIST.invoke(data));
    }

    private static List<String> foodCandidates() {
        List<String> cached = FOOD_CANDIDATES;
        if (cached != null) {
            return cached;
        }
        synchronized (AgeOfMythologyCompat.class) {
            if (FOOD_CANDIDATES != null) {
                return FOOD_CANDIDATES;
            }
            List<String> candidates = new ArrayList<>();
            try {
                for (Item item : ForgeRegistries.ITEMS.getValues()) {
                    if (Boolean.TRUE.equals(IS_RECORDABLE.invoke(null, item))) {
                        var key = ForgeRegistries.ITEMS.getKey(item);
                        if (key != null) {
                            candidates.add(key.toString());
                        }
                    }
                }
                candidates.sort(Comparator.naturalOrder());
            } catch (ReflectiveOperationException exception) {
                PlayerTunerMod.LOGGER.debug("Unable to enumerate gourmet foods", exception);
            }
            FOOD_CANDIDATES = List.copyOf(candidates);
            return FOOD_CANDIDATES;
        }
    }
    private static Object playerData(ServerPlayer player) throws ReflectiveOperationException {
        Object capability = CAPABILITY_INSTANCE.get(null);
        return GET_CAPABILITY.invoke(null, player, capability);
    }

    @SuppressWarnings("unchecked")
    private static Set<String> currentVisits(Object data) throws ReflectiveOperationException {
        return new HashSet<>((Set<String>) GET_VISIT_BIOMES.invoke(data));
    }

    private static int countVisits(Set<String> visits, String dimensionId) {
        String prefix = dimensionId + ":";
        return (int) visits.stream().filter(entry -> entry.startsWith(prefix)).count();
    }

    private static List<DimensionInfo> dimensions() throws ReflectiveOperationException {
        Object[] values = (Object[]) CANONICAL_DIMENSIONS.invoke(null);
        List<DimensionInfo> result = new ArrayList<>(values.length);
        for (Object value : values) {
            result.add(new DimensionInfo((String) DIMENSION_ID.get(value), ACTIVE_COUNT.getInt(value),
                    MAX_HEALTH.getDouble(value), ATTACK.getDouble(value)));
        }
        return result;
    }

    private static double number(Method method, ItemStack stack) throws ReflectiveOperationException {
        return ((Number) method.invoke(null, stack)).doubleValue();
    }

    private static ItemStack findBloodCore(ServerPlayer player) {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.addAll(player.getInventory().items);
        stacks.addAll(player.getInventory().armor);
        stacks.addAll(player.getInventory().offhand);
        Object curios = curiosHandler(player);
        if (curios != null) {
            try {
                IItemHandler equipped = (IItemHandler) GET_EQUIPPED_CURIOS.invoke(curios);
                for (int i = 0; i < equipped.getSlots(); i++) {
                    stacks.add(equipped.getStackInSlot(i));
                }
            } catch (ReflectiveOperationException exception) {
                PlayerTunerMod.LOGGER.debug("Unable to scan Curios for the Blood Core", exception);
            }
        }
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty() && BLOOD_CORE.isInstance(stack.getItem())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static Object curiosHandler(ServerPlayer player) {
        if (CURIOS_GET_INVENTORY == null || CURIOS_HANDLER == null) {
            return null;
        }
        try {
            LazyOptional<?> optional = (LazyOptional<?>) CURIOS_GET_INVENTORY.invoke(null, player);
            return optional.resolve().orElse(null);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    private record DimensionInfo(String id, int activeCount, double maxHealth, double attack) {
    }
}




