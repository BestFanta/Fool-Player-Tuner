package dev.fooledit.playertuner.client;

import java.util.Locale;
import java.util.Map;

public final class AttributeGuide {
    public record GuideEntry(String group, String label, String effect, String relation, String scale) {
    }

    private static final Map<String, GuideEntry> ENTRIES = Map.ofEntries(
            Map.entry("attributeslib:crit_chance", new GuideEntry(
                    "crit", "暴击属性家族",
                    "神化属性自己算暴击时用的概率。系统会看这个数值，决定这次攻击算不算暴击。",
                    "不会和其他暴击率共用数值。但同一刀可能分别经过神化属性、愚者、L2 Damage Tracker 等模组，所以不同暴击有可能一前一后都生效。",
                    "存档里用小数保存，界面把它显示成百分比。默认 0.05，就是 5%。超过 100% 后，在神化属性这套算法里基本每次都会暴击。")),
            Map.entry("attributeslib:crit_damage", new GuideEntry(
                    "crit", "暴击属性家族",
                    "神化属性暴击后，伤害乘多少。默认 1.5 倍，也会提高原版跳跃暴击的伤害。",
                    "不会把倍率分给其他暴击伤害。但同一刀可能同时出现神化暴击和 L2 暴击，两边的伤害加成可能各自生效。",
                    "这是倍率，不是额外百分比。1.5 就是原本伤害乘 1.5。")),
            Map.entry("l2damagetracker:crit_rate", new GuideEntry(
                    "crit", "暴击属性家族",
                    "L2 Damage Tracker 自己算武器和弓箭暴击时用的概率。",
                    "不会和神化属性或愚者共用数值。不过同一刀如果两边都参与计算，就可能各自算一次暴击。",
                    "内部是 0~1 小数，界面显示百分比。默认 0%，最大 100%。")),
            Map.entry("l2damagetracker:crit_damage", new GuideEntry(
                    "crit", "暴击属性家族",
                    "L2 武器暴击时，额外增加多少伤害。",
                    "不会改其他模组的暴击伤害；但同一刀被多个模组处理时，几套加成可能先后作用在同一份伤害上。",
                    "默认 0.5，意思是额外增加 50%，最终为 1.5 倍伤害。")),
            Map.entry("ageofmythology:critical_chance", new GuideEntry(
                    "crit", "暴击属性家族",
                    "愚者这套伤害自己算暴击时用的概率。暴击后，这次伤害会直接变成 2 倍。",
                    "数值和神化属性、GTBC's SpellLib/API、L2 Damage Tracker 不共用。同一刀可能由几个模组分别计算，所以最终伤害可能叠加几套效果。",
                    "默认 0%。存档里用 0~1 小数保存，界面显示百分比。超过 100% 后基本每次都会暴击。")),
            Map.entry("gtbcs_spell_lib:spell_crit_chance", new GuideEntry(
                    "crit", "暴击属性家族",
                    "只用于 Iron的法术与魔法书 的法术伤害。它决定这次法术算不算暴击。",
                    "普通刀剑和弓箭不读这个数值。法术如果同时被其他附属加成处理，其他法术伤害加成仍可能继续作用。",
                    "默认 0%，最大 100%。")),
            Map.entry("gtbcs_spell_lib:spell_crit_damage", new GuideEntry(
                    "crit", "暴击属性家族",
                    "GTBC 法术暴击后，伤害乘多少。",
                    "不会改近战或弓箭暴击；但它可以和 Iron的法术与魔法书或其他法术附属提供的伤害加成一起作用在同一发法术上。",
                    "默认 1.0 倍，意思是法术就算暴击了也不额外加伤害。改成 1.5 才是 1.5 倍。")),
            Map.entry("eeeabsmobs:crit_chance", new GuideEntry(
                    "crit", "暴击属性家族",
                    "EEEAB的生物打你时，额外让你受到暴击的概率。注意，这不是你打怪物的暴击率。",
                    "和你的攻击暴击完全分开。你打怪不会读它；只有 EEEAB 怪物打你时才可能用到。",
                    "实际额外概率 = 属性值减 1。默认 1.0 就是 0%，1.5 就是 50%。真正命中时受到 1.5 倍伤害。")),
            Map.entry("irons_spellbooks:spell_power", new GuideEntry(
                    "spell_power", "法术强度家族",
                    "Iron的法术与魔法书的总法术强度倍率，影响 Iron 的法术。各学派的专属强度会再细分到对应学派。",
                    "名字和诡厄巫法：启示录的 spell_power 相同，但内部编号不同，数值不共用。Iron 法术不会自动读取诡厄巫法的属性。",
                    "默认 1.0 倍，1.0 表示基础强度。")),
            Map.entry("goety_revelation:spell_power", new GuideEntry(
                    "spell_power", "法术强度家族",
                    "诡厄巫法：启示录给 Goety 系法术提供的总法术强度加成。",
                    "名字和 Iron 的 spell_power 相同，但内部编号不同，不共用。它只对 Goety 系法术有用。",
                    "普通加成，默认 0。")),
            Map.entry("goety:spell_potency", new GuideEntry(
                    "spell_potency", "法术效果强度家族",
                    "诡厄巫法的总法术强度或效果强度加成，影响 Goety 系法术。",
                    "和 Iron 的 spell_power、启示录的 spell_power 都不是同一个属性，数值也不会互相同步。",
                    "普通加成，默认 0。")),
            Map.entry("goety_revelation:spell_power_multiplier", new GuideEntry(
                    "spell_power", "法术强度家族",
                    "启示录的总法术强度倍率，默认 1.0 倍，会在 Goety 的总法术强度上再乘一次。",
                    "只属于启示录，不会改 Iron 法术，也不会改普通近战伤害。",
                    "倍率属性，1.0 表示不额外放大。")),
            Map.entry("gtbcs_spell_lib:spell_damage", new GuideEntry(
                    "spell_damage", "法术伤害家族",
                    "GTBC's SpellLib/API 给 Iron 法术提供的总伤害倍率。",
                    "它和 Iron 的 spell_power 不是同一个属性，但一发法术如果同时经过两边计算，两个加成可能都会影响最终伤害。",
                    "倍率属性，默认 1.0 倍。")),
            Map.entry("gtbcs_spell_lib:magic_projectile_damage", new GuideEntry(
                    "spell_damage", "法术伤害家族",
                    "GTBC 的法术投射物伤害倍率，只增强投射物类法术。",
                    "只对投射物法术有用，和普通法术强度分开计算。",
                    "倍率属性，默认 1.0 倍。")),
            Map.entry("l2damagetracker:magic_damage", new GuideEntry(
                    "magic_damage", "魔法伤害家族",
                    "L2 Damage Tracker 自己的魔法伤害倍率，服务 L2 的伤害计算。",
                    "内部编号和 Iron、GTBC、Lodestone 的魔法伤害都不同，不共用。L2 不处理的法术不会被它影响。",
                    "倍率属性，默认 1.0 倍。")),
            Map.entry("lodestone:magic_damage", new GuideEntry(
                    "magic_damage", "魔法伤害家族",
                    "Lodestone 自己的魔法伤害数值。",
                    "和其他模组的 magic_damage 是不同编号，数值不共享。会不会一起影响同一发法术，要看具体模组怎么使用 Lodestone 属性。",
                    "普通数值，默认 0。")),
            Map.entry("attributeslib:fire_damage", new GuideEntry(
                    "fire_damage", "火焰伤害家族",
                    "神化属性提供的额外火焰伤害数值。",
                    "和愚者、L2 Damage Tracker 的 fire_damage 不是同一个编号，不共享。同一团火焰伤害如果经过多个模组，可能分别加上各自的效果。",
                    "普通数值。")),
            Map.entry("ageofmythology:fire_damage", new GuideEntry(
                    "fire_damage", "火焰伤害家族",
                    "愚者自己火焰能力使用的伤害数值。",
                    "只服务愚者自己的火焰计算，和神化属性、L2 Damage Tracker 的火焰伤害分开。",
                    "普通数值。")),
            Map.entry("l2damagetracker:fire_damage", new GuideEntry(
                    "fire_damage", "火焰伤害家族",
                    "L2 Damage Tracker 的火焰伤害倍率。",
                    "只影响 L2 处理的火焰伤害，不会自动改神化属性或愚者的火焰伤害。",
                    "倍率属性，默认 1.0 倍。")),
            Map.entry("irons_spellbooks:cooldown_reduction", new GuideEntry(
                    "cooldown", "冷却与施法家族",
                    "Iron 法术的冷却时间倍率。数值越低，冷却越短。",
                    "只给 Iron 法术使用。它和愚者、诡厄巫法的冷却属性不是同一个编号，不会互相修改。",
                    "默认 1.0，代表正常冷却，不是 100% 的冷却缩短。")),
            Map.entry("irons_spellbooks:cast_time_reduction", new GuideEntry(
                    "cooldown", "冷却与施法家族",
                    "Iron 法术的施法时间倍率。数值越低，施法越快。",
                    "只给 Iron 法术使用，和诡厄巫法的施法速度属性分开。",
                    "默认 1.0，代表正常施法时间。")),
            Map.entry("goety:cooldown_discount", new GuideEntry(
                    "cooldown", "冷却与施法家族",
                    "诡厄巫法法术的冷却缩短加成。",
                    "只对 Goety 法术有用，不会改 Iron 或愚者的冷却。",
                    "普通加成，默认 0；数值越高，冷却越短。")),
            Map.entry("goety:casting_speed", new GuideEntry(
                    "cooldown", "冷却与施法家族",
                    "诡厄巫法的施法速度加成。",
                    "只对 Goety 法术有用，和 Iron 的 cast_time_reduction 不是同一个属性。",
                    "普通加成，默认 0。")),
            Map.entry("goety_revelation:spell_cooldown", new GuideEntry(
                    "cooldown", "冷却与施法家族",
                    "启示录法术的冷却时间倍率。数值越低，冷却越短。",
                    "只给 Goety 系法术使用，不会改 Iron 法术。",
                    "默认 1.0，代表正常冷却。")),
            Map.entry("attributeslib:mining_speed", new GuideEntry(
                    "mining_speed", "挖掘速度家族",
                    "神化属性提供的挖掘速度加成。",
                    "和愚者的 mining_speed 不是同一个编号，数值不共享。两者都可能让方块挖得更快，但各走各的计算。",
                    "按神化属性的挖掘速度规则计算，不是固定百分比。")),
            Map.entry("ageofmythology:mining_speed", new GuideEntry(
                    "mining_speed", "挖掘速度家族",
                    "愚者自己的挖掘速度数值。",
                    "只用于愚者相关能力，不会改神化属性的挖掘速度。",
                    "普通数值，按愚者自己的规则计算。")),            Map.entry("minecraft:generic.attack_damage", new GuideEntry(
                    "attack", "攻击属性家族",
                    "玩家最基础的攻击伤害，武器和其他加成会在这个基础上继续叠加。",
                    "不同模组可能各加各的。只有读取同一个内部编号时，才算同一个属性。",
                    "普通数值。")),
            Map.entry("minecraft:generic.armor", new GuideEntry(
                    "armor", "防御属性家族",
                    "玩家护甲值，用来减少受到的伤害。",
                    "装备、饰品和技能会把加成叠到基础护甲上。",
                    "普通数值。")),
            Map.entry("minecraft:generic.max_health", new GuideEntry(
                    "health", "生命属性家族",
                    "玩家的最大生命基础值，当前生命不会超过这个上限。",
                    "遗物、装备等会再往上加，不会取代你设置的基础值。",
                    "普通数值。"))
    );

    private AttributeGuide() {
    }

    public static GuideEntry get(String id) {
        return ENTRIES.get(id.toLowerCase(Locale.ROOT));
    }

    public static String groupKey(String id) {
        GuideEntry entry = get(id);
        if (entry != null) {
            return entry.group();
        }
        int namespaceSeparator = id.indexOf(':');
        String namespace = namespaceSeparator >= 0 ? id.substring(0, namespaceSeparator) : "";
        String path = namespaceSeparator >= 0 ? id.substring(namespaceSeparator + 1) : id;
        if (path.contains("crit")) {
            return "crit";
        }
        if (path.contains("spell_power") || (path.endsWith("_power") && (path.contains("spell")
                || namespace.equals("goety_revelation") || namespace.equals("irons_spellbooks")
                || namespace.equals("gtbcs_geomancy_plus") || namespace.equals("farmers_spell")))) {
            return "spell_power";
        }
        if (path.contains("spell_potency") || path.endsWith("_potency")) {
            return "spell_potency";
        }
        if (path.equals("spell_damage") || path.contains("magic_projectile_damage")) {
            return "spell_damage";
        }
        if (path.equals("magic_damage")) {
            return "magic_damage";
        }
        if (path.endsWith("fire_damage")) {
            return "fire_damage";
        }
        if (path.contains("cooldown") || path.contains("cast_time") || path.contains("cast_duration")
                || path.equals("casting_speed")) {
            return "cooldown";
        }
        if (path.contains("spell_duration")) {
            return "spell_duration";
        }
        if (path.contains("spell_range")) {
            return "spell_range";
        }
        if (path.contains("spell_radius")) {
            return "spell_radius";
        }
        if (path.contains("spell_velocity")) {
            return "spell_velocity";
        }
        if (path.contains("magic_resist") || path.equals("spell_resist") || path.equals("resistance")) {
            return "spell_resist";
        }
        if (path.endsWith("_resistance")) {
            return "resistance";
        }
        if (path.contains("mining_speed")) {
            return "mining_speed";
        }
        if (path.contains("life_drain") || path.contains("life_steal")) {
            return "life_drain";
        }
        if (path.contains("mana")) {
            return "mana";
        }
        if (path.contains("spell") || path.contains("magic")) {
            return "spell";
        }
        if (path.contains("health")) {
            return "health";
        }
        if (path.contains("armor")) {
            return "armor";
        }
        if (path.contains("attack") && path.contains("damage")) {
            return "attack";
        }
        int separator = path.indexOf('_');
        return separator > 0 ? path.substring(0, separator) : path;
    }

    public static String groupLabel(String group) {
        return switch (group) {
            case "crit" -> "暴击属性家族";
            case "spell" -> "法术属性家族";
            case "spell_power" -> "法术强度家族";
            case "spell_potency" -> "法术效果强度家族";
            case "spell_damage" -> "法术伤害家族";
            case "magic_damage" -> "魔法伤害家族";
            case "fire_damage" -> "火焰伤害家族";
            case "cooldown" -> "冷却与施法家族";
            case "spell_duration" -> "法术持续时间家族";
            case "spell_range" -> "法术距离家族";
            case "spell_radius" -> "法术范围家族";
            case "spell_velocity" -> "法术速度家族";
            case "spell_resist" -> "法术抗性家族";
            case "resistance" -> "抗性家族";
            case "mining_speed" -> "挖掘速度家族";
            case "life_drain" -> "生命吸取家族";
            case "mana" -> "法力属性家族";
            case "health" -> "生命属性家族";
            case "armor" -> "防御属性家族";
            case "attack" -> "攻击属性家族";
            default -> "同类属性";
        };
    }

    public static String groupNote(String group) {
        return switch (group) {
            case "crit" -> "这些暴击属性来自不同模组，数值不共用。同一刀可能被多套暴击分别计算，所以可能同时出现几种暴击效果。";
            case "spell_power" -> "这里包含 Iron 和诡厄巫法：启示录等模组的法术强度。名字和用途接近，但内部编号不同；法术只读自己那套模组的强度。";
            case "spell_potency" -> "这些是诡厄巫法自己的法术效果强度，不会自动改 Iron 或其他模组的法术强度。";
            case "spell_damage" -> "这些是不同附属模组自己的法术伤害加成。数值不共享，但同一发法术如果都经过，它们可能一起改最终伤害。";
            case "magic_damage" -> "这是不同模组各自的魔法伤害，不是同一个数；只有该模组处理的伤害才会用到它。";
            case "fire_damage" -> "神化属性、愚者、L2 Damage Tracker 各有一个火焰伤害。数值不共用，但同一团火焰伤害可能同时受到几套加成。";
            case "cooldown" -> "每个模组只管自己的冷却和施法时间。名字接近也不会互相同步，Iron 的冷却不会改 Goety 的冷却。";
            case "spell_duration" -> "这些是不同模组各自的法术持续时间，数值不共享。哪个模组施放法术，就看哪个模组自己的持续时间。";
            case "spell_range" -> "这些是不同模组各自的法术距离，数值不共享。";
            case "spell_radius" -> "这些是不同模组各自的法术范围，数值不共享。";
            case "spell_velocity" -> "这些是不同模组各自的法术速度，数值不共享。";
            case "spell_resist" -> "这些抗性来自不同模组，内部编号不同。它们可能分别减少不同来源的伤害，不能当成同一个抗性数值。";
            case "mining_speed" -> "神化属性和愚者各有自己的挖掘速度。数值不共用，但两边都可能让方块挖得更快。";
            case "life_drain" -> "这些是不同模组的吸血或生命吸取数值，不共用；是否同时生效要看伤害由哪个模组处理。";
            case "armor" -> "这里既有你自己的护甲，也有破甲、护甲穿透等效果。它们不是同一个数，分别作用在防御和攻击计算中。";
            default -> "";
        };
    }
    public static String shortEffect(String id) {
        GuideEntry entry = get(id);
        if (entry != null) {
            return entry.effect();
        }
        return "这个属性由对应模组自己添加。具体有什么用，要看那个模组实际怎么读取它。";
    }
}
