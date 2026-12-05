package dev.fooledit.playertuner.mixin;

import com.kurome.ageofmythology.config.ability_config.AOMAbilityConfig;
import com.kurome.ageofmythology.model.Ability;
import dev.fooledit.playertuner.PlayerTunerMod;
import dev.fooledit.playertuner.skill.AgeOfMythologySkills;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Appends skills stored on Player Tuner's soul relic to the real AOM ability wheel. */
@Mixin(value = AOMAbilityConfig.class, remap = false)
public abstract class AOMAbilityConfigMixin {
    private static final Set<String> LOGGED_LOADOUTS = ConcurrentHashMap.newKeySet();
    @Inject(method = "getAbilityList(Ljava/lang/String;Lnet/minecraft/world/entity/player/Player;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void playertuner$appendRelicSkills(String typeId, Player player,
                                                       CallbackInfoReturnable<List<Ability>> callback) {
        List<Ability> original = callback.getReturnValue();
        if (player == null || original == null) {
            return;
        }
        List<Ability> extra = AgeOfMythologySkills.abilitiesFromEquippedRelic(player);
        if (extra.isEmpty()) {
            return;
        }
        List<Ability> merged = new ArrayList<>(original.size() + extra.size());
        merged.addAll(original);
        for (Ability ability : extra) {
            if (ability == null || !ability.hasId()) {
                continue;
            }
            boolean duplicate = merged.stream().anyMatch(existing ->
                    existing != null && existing.hasId() && existing.id().equals(ability.id()));
            if (!duplicate) {
                merged.add(ability);
            }
        }
        String signature = player.getUUID() + ":" + extra.stream()
                .filter(ability -> ability != null && ability.hasId())
                .map(ability -> ability.id().toString())
                .sorted()
                .reduce("", (a, b) -> a + "|" + b);
        if (LOGGED_LOADOUTS.add(signature)) {
            PlayerTunerMod.LOGGER.info("Player Tuner injected {} relic skill(s) into the AOM ability wheel for {}",
                    extra.size(), player.getName().getString());
        }
        callback.setReturnValue(merged);
    }
}
