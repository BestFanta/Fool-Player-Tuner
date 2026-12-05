package dev.fooledit.playertuner.skill;

import com.kurome.ageofmythology.bettermorph.AbilitySelectionState;
import com.kurome.ageofmythology.config.ability_config.AOMAbilityConfig;
import com.kurome.ageofmythology.model.Ability;
import com.kurome.ageofmythology.model.MorphData;
import com.kurome.ageofmythology.tarot.gluttony.ability.RegisteredSoulAbility;
import dev.fooledit.playertuner.PlayerTunerMod;
import dev.fooledit.playertuner.client.ModNameTranslator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Soft bridge to AOM's creature skill registry and the Player Tuner soul relic. */
public final class AgeOfMythologySkills {
    public static final String SKILL_NBT = "PlayerTunerSkills";
    private static volatile Map<ResourceLocation, Ability> abilityIndex;
    private static volatile List<SkillInfo> catalog;

    private AgeOfMythologySkills() {
    }

    public static boolean isAvailable() {
        return ModList.get().isLoaded("ageofmythology");
    }

    public static List<Ability> abilitiesFromEquippedRelic(Player player) {
        if (player == null) return List.of();
        ItemStack relic = findRelic(player, true);
        if (relic.isEmpty()) return List.of();
        List<Ability> abilities = new ArrayList<>();
        for (String id : readSkillIds(relic)) {
            Ability ability = resolve(id);
            if (ability != null) abilities.add(ability);
        }
        return List.copyOf(abilities);
    }

    public static List<String> skillIds(ItemStack relic) {
        return readSkillIds(relic);
    }
    public static List<String> storedSkillIds(Player player) {
        ItemStack relic = findRelic(player, false);
        return relic.isEmpty() ? List.of() : readSkillIds(relic);
    }

    public static boolean hasRelic(Player player) {
        return !findRelic(player, false).isEmpty();
    }

    public static boolean hasEquippedRelic(Player player) {
        return !findRelic(player, true).isEmpty();
    }

    public static boolean addSkill(ServerPlayer player, String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null || resolve(key) == null) return false;
        RelicLocation location = findRelicLocation(player, false);
        if (location == null) return false;
        List<String> ids = new ArrayList<>(readSkillIds(location.stack()));
        if (ids.contains(id)) return false;
        ids.add(id);
        writeSkillIds(location.stack(), ids);
        location.save().run();
        reconcile(player);
        return true;
    }

    public static boolean removeSkill(ServerPlayer player, String id) {
        RelicLocation location = findRelicLocation(player, false);
        if (location == null) return false;
        List<String> ids = new ArrayList<>(readSkillIds(location.stack()));
        if (!ids.remove(id)) return false;
        writeSkillIds(location.stack(), ids);
        location.save().run();
        reconcile(player);
        return true;
    }

    public static boolean clearSkills(ServerPlayer player) {
        RelicLocation location = findRelicLocation(player, false);
        if (location == null) return false;
        writeSkillIds(location.stack(), List.of());
        location.save().run();
        reconcile(player);
        return true;
    }

    public static boolean giveRelic(ServerPlayer player) {
        if (hasEquippedRelic(player)) return false;
        ItemStack stack = findRelic(player, false);
        boolean created = stack.isEmpty();
        if (created) stack = new ItemStack(PlayerTunerMod.SKILL_RELIC.get());
        if (equipRelic(player, stack)) {
            removeInventoryRelic(player);
            player.containerMenu.broadcastChanges();
            reconcile(player);
            return true;
        }
        if (created) {
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            player.containerMenu.broadcastChanges();
            return true;
        }
        return false;
    }

    private static boolean equipRelic(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return false;
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if (handler == null) return false;
        var slots = handler.getStacksHandler("skull").orElse(null);
        if (slots == null) return false;
        for (int i = 0; i < slots.getSlots(); i++) {
            ItemStack current = slots.getStacks().getStackInSlot(i);
            if (current.isEmpty() || current.is(PlayerTunerMod.SKILL_RELIC.get())) {
                handler.setEquippedCurio("skull", i, stack.copy());
                return true;
            }
        }
        return false;
    }

    private static void removeInventoryRelic(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            if (isRelic(player.getInventory().items.get(i))) player.getInventory().items.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < player.getInventory().armor.size(); i++) {
            if (isRelic(player.getInventory().armor.get(i))) player.getInventory().armor.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < player.getInventory().offhand.size(); i++) {
            if (isRelic(player.getInventory().offhand.get(i))) player.getInventory().offhand.set(i, ItemStack.EMPTY);
        }
    }

    public static void reconcile(ServerPlayer player) {
        if (player != null && isAvailable()) AbilitySelectionState.reconcile(player);
    }

    public static List<SkillInfo> catalog(Player player) {
        ensureIndex(player);
        return catalog;
    }

    public static Optional<SkillInfo> info(Player player, String id) {
        ensureIndex(player);
        for (SkillInfo entry : catalog) {
            if (entry.id().equals(id)) return Optional.of(entry);
        }
        return Optional.empty();
    }

    public static String skillTitle(Player player, String id) {
        return info(player, id).map(SkillInfo::title).orElseGet(() -> prettifyPath(id));
    }

    public static Ability resolve(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? null : resolve(key);
    }

    private static Ability resolve(ResourceLocation id) {
        ensureIndex(null);
        return abilityIndex.get(id);
    }

    private static void ensureIndex(Player player) {
        if (abilityIndex != null && catalog != null) return;
        synchronized (AgeOfMythologySkills.class) {
            if (abilityIndex != null && catalog != null) return;
            Map<ResourceLocation, Ability> abilities = new LinkedHashMap<>();
            Map<String, MutableSkill> entries = new LinkedHashMap<>();
            for (EntityType<?> entityType : ForgeRegistries.ENTITY_TYPES.getValues()) {
                ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
                if (entityId == null) continue;
                List<RegisteredSoulAbility> grants = AOMAbilityConfig.getBorrowableSoulAbilities(entityType);
                for (RegisteredSoulAbility grant : grants) {
                    Ability ability = grant.ability();
                    if (ability == null || !ability.hasId()) continue;
                    ResourceLocation abilityId = ability.id();
                    abilities.putIfAbsent(abilityId, ability);
                    MutableSkill mutable = entries.computeIfAbsent(abilityId.toString(),
                            ignored -> MutableSkill.from(ability, player));
                    mutable.addSource(entityType, entityId);
                }
            }
            List<SkillInfo> built = new ArrayList<>(entries.size());
            for (MutableSkill value : entries.values()) built.add(value.build());
            built.sort(Comparator.comparing(SkillInfo::title, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(SkillInfo::id));
            abilityIndex = Map.copyOf(abilities);
            catalog = List.copyOf(built);
        }
    }

    private static List<String> readSkillIds(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) return List.of();
        ListTag list = stack.getTag().getList(SKILL_NBT, Tag.TAG_STRING);
        Set<String> ids = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            String id = list.getString(i);
            if (!id.isBlank()) ids.add(id);
        }
        return List.copyOf(ids);
    }

    private static void writeSkillIds(ItemStack stack, List<String> ids) {
        CompoundTag tag = stack.getOrCreateTag();
        if (ids.isEmpty()) {
            tag.remove(SKILL_NBT);
        } else {
            ListTag list = new ListTag();
            for (String id : new LinkedHashSet<>(ids)) list.add(StringTag.valueOf(id));
            tag.put(SKILL_NBT, list);
        }
        if (tag.isEmpty()) stack.setTag(null);
    }

    private static ItemStack findRelic(Player player, boolean equippedOnly) {
        RelicLocation location = findRelicLocation(player, equippedOnly);
        return location == null ? ItemStack.EMPTY : location.stack();
    }

    private static RelicLocation findRelicLocation(Player player, boolean equippedOnly) {
        if (player == null || !isAvailable()) return null;
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if (handler != null) {
            Optional<SlotResult> result = handler.findFirstCurio(PlayerTunerMod.SKILL_RELIC.get());
            if (result.isPresent()) {
                SlotResult slot = result.get();
                String slotId = slot.slotContext().identifier();
                int slotIndex = slot.slotContext().index();
                return new RelicLocation(slot.stack(), () -> handler.setEquippedCurio(slotId, slotIndex, slot.stack()));
            }
        }
        if (equippedOnly) return null;
        for (ItemStack stack : player.getInventory().items) if (isRelic(stack)) return new RelicLocation(stack, () -> { });
        for (ItemStack stack : player.getInventory().armor) if (isRelic(stack)) return new RelicLocation(stack, () -> { });
        for (ItemStack stack : player.getInventory().offhand) if (isRelic(stack)) return new RelicLocation(stack, () -> { });
        return null;
    }

    private static boolean isRelic(ItemStack stack) {
        return !stack.isEmpty() && stack.is(PlayerTunerMod.SKILL_RELIC.get());
    }

    private static String prettifyPath(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        String path = key == null ? id : key.getPath();
        String normalized = path.replace('/', ' ').replace('_', ' ').trim();
        return normalized.isEmpty() ? id : normalized;
    }

    private static String componentText(Component component, String fallback) {
        if (component == null) return fallback;
        String value = component.getString();
        return value == null || value.isBlank() || value.equals(fallback) ? fallback : value;
    }

    private static String entityName(EntityType<?> type, ResourceLocation id) {
        String fallback = id.getPath().replace('_', ' ');
        String descriptionId = type.getDescriptionId();
        String translated = type.getDescription().getString();
        return translated == null || translated.isBlank() || translated.equals(descriptionId) ? fallback : translated;
    }

    private static String sourceModName(String namespace) {
        if ("minecraft".equals(namespace)) return "Minecraft 原版";
        String fallback = ModList.get().getModContainerById(namespace)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(namespace);
        return ModNameTranslator.chineseName(namespace, fallback);
    }

    private record RelicLocation(ItemStack stack, Runnable save) {
    }

    public record SkillSource(String entityId, String entityName, String modId, String modName) {
    }

    public record SkillInfo(String id, String title, String description, int cooldownTicks,
                            String inputMode, String nativeReason, ItemStack icon,
                            List<SkillSource> sources) {
        public SkillInfo {
            icon = icon == null ? ItemStack.EMPTY : icon.copy();
            sources = List.copyOf(sources);
        }
    }

    private static final class MutableSkill {
        private final String id;
        private final String title;
        private final String description;
        private final int cooldownTicks;
        private final String inputMode;
        private final String nativeReason;
        private final ItemStack icon;
        private final List<SkillSource> sources = new ArrayList<>();

        private MutableSkill(String id, String title, String description, int cooldownTicks,
                             String inputMode, String nativeReason, ItemStack icon) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.cooldownTicks = cooldownTicks;
            this.inputMode = inputMode;
            this.nativeReason = nativeReason;
            this.icon = icon;
        }

        private static MutableSkill from(Ability ability, Player player) {
            ResourceLocation id = ability.id();
            MorphData display = ability.abilityData;
            String fallbackTitle = prettifyPath(id.toString());
            String title = display == null ? fallbackTitle : componentText(display.title, fallbackTitle);
            String description = display == null ? "" : componentText(display.description, "");
            ItemStack icon = ItemStack.EMPTY;
            if (display != null) {
                if (display.itemStackIcon != null && !display.itemStackIcon.isEmpty()) {
                    icon = display.itemStackIcon.copy();
                } else if (display.itemIcon != null) {
                    icon = new ItemStack(display.itemIcon);
                }
            }
            String mode;
            try {
                mode = ability.inputMode(player).name();
            } catch (RuntimeException ignored) {
                mode = "PRESS";
            }
            String nativeReason = ability.nativeFormReason();
            return new MutableSkill(id.toString(), title, description, ability.getAbilityCooldown(),
                    mode, nativeReason == null ? "" : nativeReason, icon);
        }

        private void addSource(EntityType<?> type, ResourceLocation entityId) {
            String name = entityName(type, entityId);
            String id = entityId.toString();
            if (sources.stream().noneMatch(source -> source.entityId().equals(id))) {
                sources.add(new SkillSource(id, name, entityId.getNamespace(), sourceModName(entityId.getNamespace())));
            }
        }

        private SkillInfo build() {
            return new SkillInfo(id, title, description, cooldownTicks, inputMode, nativeReason, icon, sources);
        }
    }
}
