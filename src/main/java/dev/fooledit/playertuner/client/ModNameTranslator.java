package dev.fooledit.playertuner.client;

import java.util.Map;

public final class ModNameTranslator {
    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("minecraft", "Minecraft 原版"),
            Map.entry("forge", "Forge 基础扩展"),
            Map.entry("ageofmythology", "愚者"),
            Map.entry("aether", "天境"),
            Map.entry("alexscaves", "Alex 的洞穴"),
            Map.entry("alexsmobs", "Alex 的生物"),
            Map.entry("biomesoplenty", "超多生物群系"),
            Map.entry("cataclysm", "灾变"),
            Map.entry("create", "机械动力"),
            Map.entry("deeperdarker", "更深更暗"),
            Map.entry("farmersdelight", "农夫乐事"),
            Map.entry("iceandfire", "冰火传说"),
            Map.entry("mowziesmobs", "Mowzie 的生物"),
            Map.entry("refinedstorage", "精致存储"),
            Map.entry("regions_unexplored", "未探索地区"),
            Map.entry("simplyswords", "简约武器"),
            Map.entry("twilightforest", "暮色森林"),
            Map.entry("aquamirae", "海灵物语"),
            Map.entry("attributeslib", "神化属性"),
            Map.entry("eeeabsmobs", "EEEAB的生物"),
            Map.entry("ending_library", "终焉图书馆"),
            Map.entry("farmers_spell", "魔法食事"),
            Map.entry("goety", "诡厄巫法"),
            Map.entry("goety_revelation", "诡厄巫法：启示录"),
            Map.entry("irons_spellbooks", "Iron的法术与魔法书"),
            Map.entry("l2library", "L2 库"),
            Map.entry("l2complements", "莱特兰-扩充"),
            Map.entry("saintsdragons", "Saint的群龙")
    );

    private ModNameTranslator() {
    }

    public static String chineseName(String modId, String fallback) {
        String translated = NAMES.get(modId);
        if (translated != null) {
            return translated;
        }
        if (fallback != null && fallback.codePoints().anyMatch(Character::isIdeographic)) {
            return fallback;
        }
        String officialName = fallback == null || fallback.isBlank() ? modId : fallback;
        return officialName + "（暂无通行中文名）";
    }
}