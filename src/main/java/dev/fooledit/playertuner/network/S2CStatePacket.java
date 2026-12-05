package dev.fooledit.playertuner.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

public final class S2CStatePacket {
    public record AttributeModifierRow(String name, String uuid, int operation, double amount) {
        public void write(FriendlyByteBuf buffer) {
            buffer.writeUtf(name, 512);
            buffer.writeUtf(uuid, 64);
            buffer.writeVarInt(operation);
            buffer.writeDouble(amount);
        }

        public static AttributeModifierRow read(FriendlyByteBuf buffer) {
            return new AttributeModifierRow(buffer.readUtf(512), buffer.readUtf(64),
                    buffer.readVarInt(), buffer.readDouble());
        }
    }

    public record AttributeRow(String id, String descriptionId, int kind, double base, double value,
                               double originalBase, boolean tunerModified, boolean pinned, long pinCorrections,
                               int sourceKind, String sourceModId, String sourceModName, String sourceModVersion,
                               double defaultValue, double minValue, double maxValue,
                               List<AttributeModifierRow> modifiers) {
        public void write(FriendlyByteBuf buffer) {
            buffer.writeUtf(id, 256);
            buffer.writeUtf(descriptionId, 256);
            buffer.writeVarInt(kind);
            buffer.writeDouble(base);
            buffer.writeDouble(value);
            buffer.writeDouble(originalBase);
            buffer.writeBoolean(tunerModified);
            buffer.writeBoolean(pinned);
            buffer.writeVarLong(pinCorrections);
            buffer.writeVarInt(sourceKind);
            buffer.writeUtf(sourceModId, 128);
            buffer.writeUtf(sourceModName, 256);
            buffer.writeUtf(sourceModVersion, 128);
            buffer.writeDouble(defaultValue);
            buffer.writeDouble(minValue);
            buffer.writeDouble(maxValue);
            buffer.writeVarInt(modifiers.size());
            for (AttributeModifierRow modifier : modifiers) {
                modifier.write(buffer);
            }
        }

        public static AttributeRow read(FriendlyByteBuf buffer) {
            String id = buffer.readUtf(256);
            String descriptionId = buffer.readUtf(256);
            int kind = buffer.readVarInt();
            double base = buffer.readDouble();
            double value = buffer.readDouble();
            double originalBase = buffer.readDouble();
            boolean tunerModified = buffer.readBoolean();
            boolean pinned = buffer.readBoolean();
            long pinCorrections = buffer.readVarLong();
            int sourceKind = buffer.readVarInt();
            String sourceModId = buffer.readUtf(128);
            String sourceModName = buffer.readUtf(256);
            String sourceModVersion = buffer.readUtf(128);
            double defaultValue = buffer.readDouble();
            double minValue = buffer.readDouble();
            double maxValue = buffer.readDouble();
            int modifierCount = buffer.readVarInt();
            List<AttributeModifierRow> modifiers = new ArrayList<>(modifierCount);
            for (int i = 0; i < modifierCount; i++) {
                modifiers.add(AttributeModifierRow.read(buffer));
            }
            return new AttributeRow(id, descriptionId, kind, base, value, originalBase, tunerModified, pinned, pinCorrections,
                    sourceKind, sourceModId, sourceModName, sourceModVersion,
                    defaultValue, minValue, maxValue, List.copyOf(modifiers));
        }
    }
    public record SchoolRow(String id, int kind, double value, double maxValue) {
        public void write(FriendlyByteBuf buffer) {
            buffer.writeUtf(id, 256);
            buffer.writeVarInt(kind);
            buffer.writeDouble(value);
            buffer.writeDouble(maxValue);
        }

        public static SchoolRow read(FriendlyByteBuf buffer) {
            return new SchoolRow(buffer.readUtf(256), buffer.readVarInt(), buffer.readDouble(), buffer.readDouble());
        }
    }

    public final double health;
    public final double maxHealth;
    public final double absorption;
    public final int food;
    public final float saturation;
    public final float exhaustion;
    public final int air;
    public final int maxAir;
    public final int xpLevel;
    public final float xpProgress;
    public final int totalXp;
    public final int fireTicks;
    public final boolean hasMana;
    public final float mana;
    public final float maxMana;
    public final boolean hasScale;
    public final float scale;
    public final int lockMask;
    public final List<AttributeRow> attributes;
    public final boolean hasAom;
    public final List<SchoolRow> schoolRows;
    public final boolean hasSkillRelic;
    public final boolean skillRelicEquipped;
    public final List<String> skillIds;

    public S2CStatePacket(double health, double maxHealth, double absorption, int food, float saturation,
                          float exhaustion, int air, int maxAir, int xpLevel, float xpProgress, int totalXp,
                          int fireTicks, boolean hasMana, float mana, float maxMana, boolean hasScale,
                          float scale, int lockMask, List<AttributeRow> attributes, boolean hasAom, List<SchoolRow> schoolRows,
                          boolean hasSkillRelic, boolean skillRelicEquipped, List<String> skillIds) {
        this.health = health;
        this.maxHealth = maxHealth;
        this.absorption = absorption;
        this.food = food;
        this.saturation = saturation;
        this.exhaustion = exhaustion;
        this.air = air;
        this.maxAir = maxAir;
        this.xpLevel = xpLevel;
        this.xpProgress = xpProgress;
        this.totalXp = totalXp;
        this.fireTicks = fireTicks;
        this.hasMana = hasMana;
        this.mana = mana;
        this.maxMana = maxMana;
        this.hasScale = hasScale;
        this.scale = scale;
        this.lockMask = lockMask;
        this.attributes = List.copyOf(attributes);
        this.hasAom = hasAom;
        this.schoolRows = List.copyOf(schoolRows);
        this.hasSkillRelic = hasSkillRelic;
        this.skillRelicEquipped = skillRelicEquipped;
        this.skillIds = List.copyOf(skillIds);
    }

    public S2CStatePacket(FriendlyByteBuf buffer) {
        this.health = buffer.readDouble();
        this.maxHealth = buffer.readDouble();
        this.absorption = buffer.readDouble();
        this.food = buffer.readVarInt();
        this.saturation = buffer.readFloat();
        this.exhaustion = buffer.readFloat();
        this.air = buffer.readVarInt();
        this.maxAir = buffer.readVarInt();
        this.xpLevel = buffer.readVarInt();
        this.xpProgress = buffer.readFloat();
        this.totalXp = buffer.readVarInt();
        this.fireTicks = buffer.readVarInt();
        this.hasMana = buffer.readBoolean();
        this.mana = buffer.readFloat();
        this.maxMana = buffer.readFloat();
        this.hasScale = buffer.readBoolean();
        this.scale = buffer.readFloat();
        this.lockMask = buffer.readVarInt();
        int count = buffer.readVarInt();
        List<AttributeRow> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            rows.add(AttributeRow.read(buffer));
        }
        this.attributes = List.copyOf(rows);
        this.hasAom = buffer.readBoolean();
        int schoolCount = buffer.readVarInt();
        List<SchoolRow> schools = new ArrayList<>(schoolCount);
        for (int i = 0; i < schoolCount; i++) {
            schools.add(SchoolRow.read(buffer));
        }
        this.schoolRows = List.copyOf(schools);
        this.hasSkillRelic = buffer.readBoolean();
        this.skillRelicEquipped = buffer.readBoolean();
        int skillCount = buffer.readVarInt();
        List<String> skills = new ArrayList<>(skillCount);
        for (int i = 0; i < skillCount; i++) skills.add(buffer.readUtf(256));
        this.skillIds = List.copyOf(skills);
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeDouble(health);
        buffer.writeDouble(maxHealth);
        buffer.writeDouble(absorption);
        buffer.writeVarInt(food);
        buffer.writeFloat(saturation);
        buffer.writeFloat(exhaustion);
        buffer.writeVarInt(air);
        buffer.writeVarInt(maxAir);
        buffer.writeVarInt(xpLevel);
        buffer.writeFloat(xpProgress);
        buffer.writeVarInt(totalXp);
        buffer.writeVarInt(fireTicks);
        buffer.writeBoolean(hasMana);
        buffer.writeFloat(mana);
        buffer.writeFloat(maxMana);
        buffer.writeBoolean(hasScale);
        buffer.writeFloat(scale);
        buffer.writeVarInt(lockMask);
        buffer.writeVarInt(attributes.size());
        for (AttributeRow row : attributes) {
            row.write(buffer);
        }
        buffer.writeBoolean(hasAom);
        buffer.writeVarInt(schoolRows.size());
        for (SchoolRow row : schoolRows) {
            row.write(buffer);
        }
        buffer.writeBoolean(hasSkillRelic);
        buffer.writeBoolean(skillRelicEquipped);
        buffer.writeVarInt(skillIds.size());
        for (String id : skillIds) buffer.writeUtf(id, 256);
    }
}