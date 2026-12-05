package dev.fooledit.playertuner.skill;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

public final class SkillRelicItem extends Item implements ICurioItem {
    public SkillRelicItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CuriosApi.createCurioProvider(ICurioItem.defaultInstance);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "skull".equals(slotContext.identifier());
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
        if (slotContext.entity() instanceof ServerPlayer player) {
            AgeOfMythologySkills.reconcile(player);
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack oldStack) {
        if (slotContext.entity() instanceof ServerPlayer player) {
            AgeOfMythologySkills.reconcile(player);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.playertuner.skill_relic.desc").withStyle(ChatFormatting.GRAY));
        List<String> ids = AgeOfMythologySkills.skillIds(stack);
        if (ids.isEmpty()) {
            tooltip.add(Component.translatable("item.playertuner.skill_relic.empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.translatable("item.playertuner.skill_relic.count", ids.size())
                .withStyle(ChatFormatting.AQUA));
        int shown = Math.min(8, ids.size());
        for (int i = 0; i < shown; i++) {
            tooltip.add(Component.literal("• ").withStyle(ChatFormatting.DARK_AQUA)
                    .append(Component.literal(AgeOfMythologySkills.skillTitle(null, ids.get(i)))
                            .withStyle(ChatFormatting.GRAY)));
        }
        if (ids.size() > shown) {
            tooltip.add(Component.translatable("item.playertuner.skill_relic.more", ids.size() - shown)
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
