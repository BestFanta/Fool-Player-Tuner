package dev.fooledit.playertuner.client;

import dev.fooledit.playertuner.network.Network;
import dev.fooledit.playertuner.network.S2CStatePacket;
import dev.fooledit.playertuner.skill.AgeOfMythologySkills;
import dev.fooledit.playertuner.skill.AgeOfMythologySkills.SkillInfo;
import dev.fooledit.playertuner.skill.AgeOfMythologySkills.SkillSource;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Searchable creature-skill browser backed by AOM's real ability registry. */
public final class SkillScreen extends Screen {
    private static final int COLOR_PANEL = 0xEE171A20;
    private static final int COLOR_BORDER = 0xFF525A68;
    private static final int COLOR_TEXT = 0xFFE8ECF2;
    private static final int COLOR_MUTED = 0xFF9AA4B2;
    private static final int COLOR_ACCENT = 0xFF68C7FF;
    private static final int COLOR_SELECTED = 0xFF2B3B4D;
    private static final int COLOR_ROW = 0x66252A32;
    private static final int COLOR_OK = 0xFF79E08A;
    private static final int COLOR_WARN = 0xFFFFC66D;
    private static final int ROW_HEIGHT = 34;

    private final Screen parent;
    private S2CStatePacket state;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int listX;
    private int listY;
    private int listWidth;
    private int listHeight;
    private int detailX;
    private int detailY;
    private int detailWidth;
    private int scroll;
    private String search = "";
    private String selectedId;
    private boolean onlyEquipped;
    private String status = "";
    private List<SkillInfo> filtered = List.of();
    private EditBox searchBox;
    private Button equipButton;
    private Button removeButton;
    private Button giveButton;
    private Button clearButton;
    private Button filterButton;
    private Button backButton;

    public SkillScreen(Screen parent) {
        super(Component.translatable("gui.playertuner.skills.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(width - 10, 980);
        panelHeight = Math.min(height - 10, 600);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        listX = panelX + 14;
        listY = panelY + 66;
        listWidth = Math.min(450, panelWidth * 52 / 100);
        listHeight = panelHeight - 126;
        detailX = listX + listWidth + 12;
        detailY = listY;
        detailWidth = panelX + panelWidth - 14 - detailX;

        searchBox = new EditBox(font, listX, panelY + 42, listWidth, 18,
                Component.translatable("gui.playertuner.skills.search"));
        searchBox.setHint(Component.translatable("gui.playertuner.skills.search"));
        searchBox.setMaxLength(120);
        searchBox.setResponder(value -> {
            search = value;
            scroll = 0;
            rebuildList();
        });
        addRenderableWidget(searchBox);

        filterButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.filter_all"),
                        button -> toggleFilter())
                .bounds(listX + listWidth - 92, panelY + 42, 92, 18).build());
        equipButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.equip"),
                        button -> equipSelected())
                .bounds(detailX + 14, panelY + panelHeight - 30, 120, 20).build());
        removeButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.unequip"),
                        button -> removeSelected())
                .bounds(detailX + 140, panelY + panelHeight - 30, 120, 20).build());
        giveButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.give"),
                        button -> Network.giveSkillRelic())
                .bounds(detailX + 270, panelY + panelHeight - 30, 130, 20).build());
        clearButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.clear"),
                        button -> Network.clearSkills())
                .bounds(detailX + 406, panelY + panelHeight - 30, 96, 20).build());
        backButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.back"),
                        button -> minecraft.setScreen(parent))
                .bounds(panelX + panelWidth - 68, panelY + 8, 58, 18).build());

        rebuildList();
        Network.requestState();
        refreshButtons();
    }

    public void acceptState(S2CStatePacket packet) {
        state = packet;
        rebuildList();
        refreshButtons();
    }

    private void rebuildList() {
        List<SkillInfo> all = minecraft != null && minecraft.player != null
                ? AgeOfMythologySkills.catalog(minecraft.player) : List.of();
        List<SkillInfo> next = new ArrayList<>();
        for (SkillInfo entry : all) {
            if (onlyEquipped && !isEquipped(entry.id())) continue;
            if (matchesSearch(entry)) next.add(entry);
        }
        filtered = List.copyOf(next);
        if (selectedId == null || filtered.stream().noneMatch(entry -> entry.id().equals(selectedId))) {
            selectedId = filtered.isEmpty() ? null : filtered.get(0).id();
        }
    }

    private boolean matchesSearch(SkillInfo entry) {
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return true;
        String sources = entry.sources().stream().map(SkillSource::entityName).collect(Collectors.joining(" "));
        String mods = entry.sources().stream().map(SkillSource::modName).distinct().collect(Collectors.joining(" "));
        String combined = (entry.title() + " " + entry.description() + " " + entry.id() + " " + sources + " " + mods)
                .toLowerCase(Locale.ROOT);
        return combined.contains(query)
                || PinyinSearch.matches(entry.title(), query)
                || PinyinSearch.matches(sources, query)
                || PinyinSearch.matches(entry.description(), query);
    }

    private void toggleFilter() {
        onlyEquipped = !onlyEquipped;
        scroll = 0;
        rebuildList();
        refreshButtons();
    }

    private void refreshButtons() {
        if (equipButton == null) return;
        SkillInfo selected = selected();
        boolean selectedEquipped = selected != null && isEquipped(selected.id());
        equipButton.active = selected != null && state != null && state.hasSkillRelic && !selectedEquipped;
        removeButton.active = selected != null && selectedEquipped;
        clearButton.active = state != null && state.hasSkillRelic && !state.skillIds.isEmpty();
        filterButton.setMessage(Component.translatable(onlyEquipped
                ? "gui.playertuner.skills.filter_equipped" : "gui.playertuner.skills.filter_all"));
    }

    private void equipSelected() {
        SkillInfo selected = selected();
        if (selected == null) return;
        if (state == null || !state.hasSkillRelic) {
            status = Component.translatable("gui.playertuner.skills.need_relic").getString();
            return;
        }
        Network.addSkill(selected.id());
        status = Component.translatable("gui.playertuner.skills.added", selected.title()).getString();
    }

    private void removeSelected() {
        SkillInfo selected = selected();
        if (selected == null) return;
        Network.removeSkill(selected.id());
        status = Component.translatable("gui.playertuner.skills.removed", selected.title()).getString();
    }

    private boolean isEquipped(String id) {
        return state != null && state.skillIds.contains(id);
    }

    private SkillInfo selected() {
        if (selectedId == null) return null;
        for (SkillInfo entry : filtered) if (entry.id().equals(selectedId)) return entry;
        return null;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, COLOR_PANEL);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 1, COLOR_BORDER);
        graphics.fill(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, COLOR_BORDER);
        graphics.fill(panelX, panelY, panelX + 1, panelY + panelHeight, COLOR_BORDER);
        graphics.fill(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, COLOR_BORDER);
        graphics.drawCenteredString(font, title, panelX + panelWidth / 2, panelY + 9, COLOR_TEXT);

        String relicLine;
        if (state == null) relicLine = Component.translatable("gui.playertuner.skills.loading").getString();
        else if (state.skillRelicEquipped) relicLine = Component.translatable("gui.playertuner.skills.relic_equipped").getString();
        else if (state.hasSkillRelic) relicLine = Component.translatable("gui.playertuner.skills.relic_inventory").getString();
        else relicLine = Component.translatable("gui.playertuner.skills.no_relic").getString();
        graphics.drawString(font, relicLine, panelX + 14, panelY + 28, state != null && state.skillRelicEquipped ? COLOR_OK : COLOR_WARN, false);
        if (state != null) {
            graphics.drawString(font, Component.translatable("gui.playertuner.skills.count", state.skillIds.size()).getString(),
                    panelX + panelWidth - 200, panelY + 28, COLOR_MUTED, false);
        }

        graphics.fill(listX, listY, listX + listWidth, listY + listHeight, 0x44000000);
        drawList(graphics, mouseX, mouseY);
        drawDetails(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawList(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.enableScissor(listX, listY, listX + listWidth, listY + listHeight);
        if (filtered.isEmpty()) {
            graphics.drawCenteredString(font, Component.translatable("gui.playertuner.skills.empty"),
                    listX + listWidth / 2, listY + 40, COLOR_MUTED);
        }
        int start = Math.max(0, scroll / ROW_HEIGHT);
        int end = Math.min(filtered.size(), start + listHeight / ROW_HEIGHT + 2);
        for (int i = start; i < end; i++) {
            SkillInfo entry = filtered.get(i);
            int y = listY + i * ROW_HEIGHT - scroll;
            int color = entry.id().equals(selectedId) ? COLOR_SELECTED : COLOR_ROW;
            if (mouseX >= listX && mouseX < listX + listWidth && mouseY >= y && mouseY < y + ROW_HEIGHT - 2) {
                color = entry.id().equals(selectedId) ? 0xFF344B63 : 0x88414B5A;
            }
            graphics.fill(listX + 2, y + 1, listX + listWidth - 2, y + ROW_HEIGHT - 2, color);
            ItemStack icon = entry.icon();
            if (!icon.isEmpty()) graphics.renderItem(icon, listX + 8, y + 8);
            int textX = listX + (icon.isEmpty() ? 9 : 32);
            int titleColor = isEquipped(entry.id()) ? COLOR_OK : COLOR_TEXT;
            graphics.drawString(font, shorten(entry.title(), listWidth - (textX - listX) - 70), textX, y + 5, titleColor, false);
            graphics.drawString(font, shorten(sourceSummary(entry), listWidth - (textX - listX) - 12), textX, y + 18, COLOR_MUTED, false);
            if (isEquipped(entry.id())) {
                graphics.drawString(font, Component.translatable("gui.playertuner.skills.equipped_mark").getString(),
                        listX + listWidth - 56, y + 9, COLOR_OK, false);
            }
        }
        graphics.disableScissor();
        if (filtered.size() * ROW_HEIGHT > listHeight) {
            int maxScroll = Math.max(1, filtered.size() * ROW_HEIGHT - listHeight);
            int barHeight = Math.max(18, listHeight * listHeight / (filtered.size() * ROW_HEIGHT));
            int barY = listY + (listHeight - barHeight) * scroll / maxScroll;
            graphics.fill(listX + listWidth - 5, listY, listX + listWidth - 2, listY + listHeight, 0x55000000);
            graphics.fill(listX + listWidth - 5, barY, listX + listWidth - 2, barY + barHeight, COLOR_ACCENT);
        }
    }

    private void drawDetails(GuiGraphics graphics) {
        graphics.fill(detailX, detailY, detailX + detailWidth, detailY + listHeight, 0x55000000);
        SkillInfo entry = selected();
        if (entry == null) {
            graphics.drawString(font, Component.translatable("gui.playertuner.skills.select_hint"),
                    detailX + 14, detailY + 18, COLOR_MUTED, false);
            return;
        }
        int x = detailX + 14;
        int y = detailY + 12;
        int maxText = detailWidth - 28;
        ItemStack icon = entry.icon();
        if (!icon.isEmpty()) graphics.renderItem(icon, x, y - 2);
        graphics.drawString(font, shorten(entry.title(), maxText - (icon.isEmpty() ? 0 : 24)),
                x + (icon.isEmpty() ? 0 : 24), y, COLOR_ACCENT, false);
        y += 24;
        String sourceNames = entry.sources().stream().map(SkillSource::entityName).distinct().collect(Collectors.joining("、"));
        graphics.drawString(font, shorten(Component.translatable("gui.playertuner.skills.source", sourceNames).getString(), maxText),
                x, y, COLOR_TEXT, false);
        y += 15;
        String modNames = entry.sources().stream().map(SkillSource::modName).distinct().collect(Collectors.joining("、"));
        graphics.drawString(font, shorten(Component.translatable("gui.playertuner.skills.source_mod", modNames).getString(), maxText),
                x, y, COLOR_MUTED, false);
        y += 17;
        String cooldown = entry.cooldownTicks() <= 0
                ? Component.translatable("gui.playertuner.skills.no_cooldown").getString()
                : Component.translatable("gui.playertuner.skills.cooldown", String.format(Locale.ROOT, "%.1f", entry.cooldownTicks() / 20.0D)).getString();
        graphics.drawString(font, Component.translatable("gui.playertuner.skills.input", inputMode(entry.inputMode())).getString(),
                x, y, COLOR_MUTED, false);
        graphics.drawString(font, cooldown, x + maxText / 2, y, COLOR_MUTED, false);
        y += 20;
        graphics.drawString(font, Component.translatable("gui.playertuner.skills.description").getString(), x, y, COLOR_TEXT, false);
        y += 14;
        String description = entry.description();
        if (description == null || description.isBlank()) {
            description = Component.translatable("gui.playertuner.skills.no_description").getString();
        }
        for (var line : font.split(Component.literal(description), maxText)) {
            if (y > detailY + listHeight - 54) break;
            graphics.drawString(font, line, x, y, COLOR_MUTED, false);
            y += 11;
        }
        if (entry.nativeReason() != null && !entry.nativeReason().isBlank()) {
            y += 4;
            for (var line : font.split(Component.translatable("gui.playertuner.skills.native_warning"), maxText)) {
                if (y > detailY + listHeight - 28) break;
                graphics.drawString(font, line, x, y, COLOR_WARN, false);
                y += 11;
            }
        }
        if (!status.isBlank()) {
            graphics.drawString(font, shorten(status, maxText), x, detailY + listHeight - 18, COLOR_ACCENT, false);
        }
    }

    private String inputMode(String mode) {
        return switch (mode == null ? "PRESS" : mode) {
            case "REPEAT" -> Component.translatable("gui.playertuner.skills.input.repeat").getString();
            case "SUSTAIN" -> Component.translatable("gui.playertuner.skills.input.sustain").getString();
            case "HOLD" -> Component.translatable("gui.playertuner.skills.input.hold").getString();
            default -> Component.translatable("gui.playertuner.skills.input.press").getString();
        };
    }

    private String sourceSummary(SkillInfo entry) {
        List<String> names = entry.sources().stream().map(SkillSource::entityName).distinct().toList();
        if (names.isEmpty()) return Component.translatable("gui.playertuner.skills.unknown_source").getString();
        if (names.size() <= 3) return Component.translatable("gui.playertuner.skills.source", String.join("、", names)).getString();
        return Component.translatable("gui.playertuner.skills.source_more",
                String.join("、", names.subList(0, 3)), names.size() - 3).getString();
    }

    private String shorten(String value, int maxWidth) {
        String text = value == null ? "" : value;
        if (font.width(text) <= maxWidth) return text;
        return font.plainSubstrByWidth(text, Math.max(4, maxWidth - font.width("..."))) + "...";
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= listX && mouseX < listX + listWidth && mouseY >= listY && mouseY < listY + listHeight) {
            int index = (int) ((mouseY - listY + scroll) / ROW_HEIGHT);
            if (index >= 0 && index < filtered.size()) {
                selectedId = filtered.get(index).id();
                status = "";
                refreshButtons();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (mouseX >= listX && mouseX < listX + listWidth && mouseY >= listY && mouseY < listY + listHeight) {
            int max = Math.max(0, filtered.size() * ROW_HEIGHT - listHeight);
            scroll = Math.max(0, Math.min(max, scroll - (int) Math.round(scrollY * 28.0D)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
