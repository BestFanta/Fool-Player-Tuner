package dev.fooledit.playertuner.client;

import dev.fooledit.playertuner.AttributeLimits;
import dev.fooledit.playertuner.AttributeSource;
import dev.fooledit.playertuner.PlayerTunerService;
import dev.fooledit.playertuner.ValueKind;
import dev.fooledit.playertuner.network.Network;
import dev.fooledit.playertuner.network.S2CStatePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TunerScreen extends Screen {
    private static final int COLOR_PANEL = 0xEE171A20;
    private static final int COLOR_BORDER = 0xFF525A68;
    private static final int COLOR_TEXT = 0xFFE8ECF2;
    private static final int COLOR_MUTED = 0xFF9AA4B2;
    private static final int COLOR_ACCENT = 0xFF68C7FF;
    private static final int COLOR_SELECTED = 0xFF2B3B4D;
    private static final int COLOR_ROW = 0x66252A32;
    private static final int ROW_HEIGHT = 30;
    private static final int COMPOSITION_LINE_HEIGHT = 13;

    private final List<CoreSpec> coreSpecs = List.of(
            new CoreSpec("health", "gui.playertuner.core.health", 0.0D, 1024.0D, 1.0D, 1, ValueKind.NUMBER, PlayerTunerService.LOCK_HEALTH),
            new CoreSpec("max_health", "gui.playertuner.core.max_health", 1.0D, 100000000000.0D, 1.0D, 1, ValueKind.NUMBER, 0),
            new CoreSpec("absorption", "gui.playertuner.core.absorption", 0.0D, 100000.0D, 1.0D, 1, ValueKind.NUMBER, 0),
            new CoreSpec("food", "gui.playertuner.core.food", 0.0D, 20.0D, 1.0D, 0, ValueKind.INTEGER, PlayerTunerService.LOCK_FOOD),
            new CoreSpec("saturation", "gui.playertuner.core.saturation", 0.0D, 20.0D, 1.0D, 1, ValueKind.NUMBER, 0),
            new CoreSpec("exhaustion", "gui.playertuner.core.exhaustion", 0.0D, 100000.0D, 10.0D, 1, ValueKind.NUMBER, 0),
            new CoreSpec("air", "gui.playertuner.core.air", 0.0D, 300.0D, 20.0D, 0, ValueKind.INTEGER, PlayerTunerService.LOCK_AIR),
            new CoreSpec("xp_level", "gui.playertuner.core.xp_level", 0.0D, 1000000.0D, 1.0D, 0, ValueKind.INTEGER, 0),
            new CoreSpec("xp_progress", "gui.playertuner.core.xp_progress", 0.0D, 0.999999D, 1.0D, 2, ValueKind.PERCENT, 0),
            new CoreSpec("total_xp", "gui.playertuner.core.total_xp", 0.0D, 2147483646.0D, 100.0D, 0, ValueKind.INTEGER, 0),
            new CoreSpec("fire_ticks", "gui.playertuner.core.fire_ticks", 0.0D, 1000000.0D, 20.0D, 0, ValueKind.INTEGER, 0),
            new CoreSpec("mana", "gui.playertuner.core.mana", 0.0D, 10000.0D, 10.0D, 1, ValueKind.NUMBER, PlayerTunerService.LOCK_MANA),
            new CoreSpec("scale", "gui.playertuner.core.scale", 0.01D, 10.0D, 0.05D, 2, ValueKind.MULTIPLIER, 0)
    );

    private S2CStatePacket state;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int listX;
    private int listY;
    private int listWidth;
    private int listHeight;
    private int editorX;
    private int editorY;
    private int editorWidth;
    private int tab;
    private int scroll;
    private int compositionScroll;
    private int guideScroll;
    private int requestTimer;
    private String search = "";
    private String selectedCore = "health";
    private String selectedAttribute;
    private String selectedSchool = "travel:overworld";
    private String status = "";

    private EditBox valueBox;
    private EditBox searchBox;
    private Button applyButton;
    private Button addButton;
    private Button subtractButton;
    private Button multiplyButton;
    private Button resetButton;
    private Button pinButton;
    private Button defaultButton;
    private Button lockButton;
    private Button tabCoreButton;
    private Button tabMagicButton;
    private Button tabAttributeButton;
    private Button tabSchoolButton;
    private Button tabCompositionButton;
    private Button tabGuideButton;
    private Button skillsButton;
    private Button fullHealthButton;
    private Button fullFoodButton;
    private Button fullAirButton;
    private Button fullManaButton;

    public TunerScreen() {
        super(Component.translatable("gui.playertuner.title"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(width - 12, 860);
        panelHeight = Math.min(height - 12, 520);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        listX = panelX + 14;
        listY = panelY + 78;
        listWidth = Math.min(320, panelWidth / 2 - 24);
        listHeight = panelHeight - 86;
        editorX = listX + listWidth + 12;
        editorY = listY;
        editorWidth = panelX + panelWidth - 14 - editorX;

        tabCoreButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.tab.core"), button -> switchTab(0))
                .bounds(panelX + 6, panelY + 28, 58, 18).build());
        tabMagicButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.tab.magic"), button -> switchTab(1))
                .bounds(panelX + 68, panelY + 28, 64, 18).build());
        tabAttributeButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.tab.attributes"), button -> switchTab(2))
                .bounds(panelX + 136, panelY + 28, 58, 18).build());
        tabSchoolButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.tab.school"), button -> switchTab(3))
                .bounds(panelX + 198, panelY + 28, 70, 18).build());
        tabCompositionButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.tab.composition"), button -> switchTab(4))
                .bounds(panelX + 272, panelY + 28, 78, 18).build());
        tabGuideButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.tab.guide"), button -> switchTab(5))
                .bounds(panelX + 354, panelY + 28, 62, 18).build());
        skillsButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.skills.open"),
                        button -> minecraft.setScreen(new SkillScreen(this)))
                .bounds(panelX + panelWidth - 74, panelY + 28, 68, 18).build());

        searchBox = new EditBox(font, listX, panelY + 54, listWidth, 18, Component.translatable("gui.playertuner.search"));
        searchBox.setHint(Component.translatable("gui.playertuner.search"));
        searchBox.setMaxLength(80);
        searchBox.setResponder(value -> {
            search = value;
            compositionScroll = 0;
            guideScroll = 0;
            scroll = 0;
            List<S2CStatePacket.AttributeRow> rows = filteredAttributes();
            if (rows.isEmpty()) {
                selectedAttribute = null;
            } else if (selectedAttribute == null || rows.stream().noneMatch(row -> row.id().equals(selectedAttribute))) {
                selectedAttribute = rows.get(0).id();
            }
            syncEditor();
        });
        addRenderableWidget(searchBox);

        valueBox = new EditBox(font, editorX + 14, editorY + 56, editorWidth - 28, 18, Component.translatable("gui.playertuner.value"));
        valueBox.setMaxLength(32);
        valueBox.setResponder(value -> {
        });
        addRenderableWidget(valueBox);

        int buttonY = editorY + 82;
        int buttonGap = 6;
        int buttonWidth = Math.max(18, (editorWidth - 28 - buttonGap * 3) / 4);
        applyButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.apply"), button -> applySelected())
                .bounds(editorX + 14, buttonY, buttonWidth, 18).build());
        addButton = addRenderableWidget(Button.builder(Component.literal("+"), button -> applyAdd())
                .bounds(editorX + 14 + buttonWidth + buttonGap, buttonY, buttonWidth, 18).build());
        subtractButton = addRenderableWidget(Button.builder(Component.literal("-"), button -> applySubtract())
                .bounds(editorX + 14 + (buttonWidth + buttonGap) * 2, buttonY, buttonWidth, 18).build());
        multiplyButton = addRenderableWidget(Button.builder(Component.literal("×"), button -> applyMultiply())
                .bounds(editorX + 14 + (buttonWidth + buttonGap) * 3, buttonY, buttonWidth, 18).build());
        int lowerGap = 6;
        int lowerWidth = Math.max(28, (editorWidth - 28 - lowerGap) / 2);
        lockButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.lock"), button -> toggleSelectedLock())
                .bounds(editorX + 14, buttonY + 24, lowerWidth, 18).build());
        int bottomWidth = (editorWidth - 34) / 2;
        pinButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.pin"), button -> toggleSelectedPin())
                .bounds(editorX + 14, buttonY + 48, bottomWidth, 18).build());
        defaultButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.default_value"), button -> resetSelectedDefault())
                .bounds(editorX + 20 + bottomWidth, buttonY + 48, editorWidth - 34 - bottomWidth, 18).build());
        resetButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.reset"), button -> resetSelected())
                .bounds(editorX + 14 + lowerWidth + lowerGap, buttonY + 24, lowerWidth, 18).build());

        int quickY = buttonY + 48;
        int quickWidth = (editorWidth - 58) / 4;
        fullHealthButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.quick.health"), button -> quickSet("health", coreMax("health")))
                .bounds(editorX + 14, quickY, quickWidth, 18).build());
        fullFoodButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.quick.food"), button -> quickSet("food", 20.0D))
                .bounds(editorX + 18 + quickWidth, quickY, quickWidth, 18).build());
        fullAirButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.quick.air"), button -> quickSet("air", coreMax("air")))
                .bounds(editorX + 22 + quickWidth * 2, quickY, quickWidth, 18).build());
        fullManaButton = addRenderableWidget(Button.builder(Component.translatable("gui.playertuner.quick.mana"), button -> quickSet("mana", coreMax("mana")))
                .bounds(editorX + 26 + quickWidth * 3, quickY, quickWidth, 18).build());

        refreshVisibility();
        syncEditor();
        Network.requestState();
    }

    @Override
    public void tick() {
        requestTimer++;
        if (requestTimer >= 20) {
            requestTimer = 0;
            Network.requestState();
        }
    }

    public void acceptState(S2CStatePacket packet) {
        state = packet;
        List<S2CStatePacket.AttributeRow> filtered = filteredAttributes();
        if (selectedAttribute == null && !filtered.isEmpty()) {
            selectedAttribute = filtered.get(0).id();
        } else if (selectedAttribute != null && filtered.stream().noneMatch(row -> row.id().equals(selectedAttribute))) {
            selectedAttribute = filtered.isEmpty() ? null : filtered.get(0).id();
        }
        syncEditor();
    }

    private void switchTab(int newTab) {
        tab = newTab;
        compositionScroll = 0;
            guideScroll = 0;
        scroll = 0;
        status = "";
        searchBox.setHint(Component.translatable(newTab == 1 ? "gui.playertuner.search_magic" : "gui.playertuner.search"));
        refreshVisibility();
        syncEditor();
    }

    private void refreshVisibility() {
        boolean coreTab = tab == 0;
        if (tabCoreButton != null) {
            tabCoreButton.active = tab != 0;
            tabMagicButton.active = tab != 1;
            tabAttributeButton.active = tab != 2;
            tabSchoolButton.active = tab != 3;
            tabCompositionButton.active = tab != 4;
            tabGuideButton.active = tab != 5;
            boolean editableTab = tab != 4 && tab != 5;
            searchBox.visible = tab == 1 || tab == 2 || tab == 4 || tab == 5;
            valueBox.visible = editableTab;
            if (!editableTab) {
                valueBox.setFocused(false);
            }
            applyButton.visible = editableTab;
            addButton.visible = editableTab;
            subtractButton.visible = editableTab;
            multiplyButton.visible = editableTab;
            resetButton.visible = editableTab;
            pinButton.visible = (tab == 1 || tab == 2 || tab == 4) && selectedAttributeRow() != null;
            defaultButton.visible = pinButton.visible;
            fullHealthButton.visible = coreTab;
            fullFoodButton.visible = coreTab;
            fullAirButton.visible = coreTab;
            fullManaButton.visible = coreTab;
            CoreSpec core = selectedCore();
            lockButton.visible = coreTab && core != null && core.lockBit() != 0;
            resetButton.setMessage(Component.translatable(coreTab || tab == 3 ? "gui.playertuner.zero" : "gui.playertuner.reset"));
        }
    }

    private void syncEditor() {
        if (valueBox == null) {
            return;
        }
        if (tab == 4 || tab == 5) {
            updatePinButton();
            updateDefaultButton();
            return;
        }
        if (!valueBox.isFocused()) {
            valueBox.setValue(format(selectedValue(), selectedDecimals()));
        }
        CoreSpec core = selectedCore();
        boolean canLock = tab == 0 && core != null && core.lockBit() != 0;
        lockButton.active = canLock;
        if (canLock) {
            boolean locked = state != null && (state.lockMask & core.lockBit()) != 0;
            lockButton.setMessage(Component.translatable(locked ? "gui.playertuner.unlock" : "gui.playertuner.lock"));
        } else {
            lockButton.setMessage(Component.translatable("gui.playertuner.lock"));
        }
        fullManaButton.active = state != null && state.hasMana;
        boolean booleanAttribute = tab != 0 && tab != 3 && selectedAttributeRow() != null
                && selectedAttributeRow().kind() == ValueKind.BOOLEAN;
        addButton.active = !booleanAttribute;
        multiplyButton.active = !booleanAttribute;
        updatePinButton();
        updateDefaultButton();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, COLOR_PANEL);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 1, COLOR_BORDER);
        graphics.fill(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, COLOR_BORDER);
        graphics.fill(panelX, panelY, panelX + 1, panelY + panelHeight, COLOR_BORDER);
        graphics.fill(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, COLOR_BORDER);
        graphics.drawCenteredString(font, title, panelX + panelWidth / 2, panelY + 7, COLOR_TEXT);
        graphics.drawString(font, Component.translatable("gui.playertuner.hotkey"), panelX + panelWidth - 266, panelY + 31, COLOR_MUTED, false);

        if (tab == 0) {
            renderCoreList(graphics);
        } else if (tab == 3) {
            renderSchoolList(graphics);
        } else {
            renderAttributeList(graphics);
        }
        renderEditor(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderCoreList(GuiGraphics graphics) {
        List<CoreSpec> specs = visibleCoreSpecs();
        graphics.enableScissor(listX, listY, listX + listWidth, listY + listHeight);
        for (int i = 0; i < specs.size(); i++) {
            CoreSpec spec = specs.get(i);
            int y = listY + 4 + i * ROW_HEIGHT - scroll;
            if (y + ROW_HEIGHT < listY || y > listY + listHeight) {
                continue;
            }
            boolean selected = spec.id().equals(selectedCore);
            boolean available = isCoreAvailable(spec);
            graphics.fill(listX, y, listX + listWidth, y + ROW_HEIGHT - 2, selected ? COLOR_SELECTED : COLOR_ROW);
            int color = available ? COLOR_TEXT : 0xFF666D78;
            graphics.drawString(font, Component.translatable(spec.translationKey()), listX + 9, y + 6, color, false);
            String value = available ? formatCore(spec, coreValue(spec)) : Component.translatable("gui.playertuner.unavailable").getString();
            int valueWidth = font.width(value);
            graphics.drawString(font, value, listX + listWidth - 9 - valueWidth, y + 6, selected ? COLOR_ACCENT : COLOR_MUTED, false);
            if (spec.lockBit() != 0 && state != null && (state.lockMask & spec.lockBit()) != 0) {
                graphics.drawString(font, Component.translatable("gui.playertuner.locked_mark").getString(), listX + listWidth - 10 - valueWidth - 20, y + 17, 0xFFFFC85A, false);
            }
        }
        graphics.disableScissor();
    }

    private void renderSchoolList(GuiGraphics graphics) {
        List<S2CStatePacket.SchoolRow> rows = schoolRows();
        graphics.enableScissor(listX, listY, listX + listWidth, listY + listHeight);
        if (rows.isEmpty()) {
            graphics.drawString(font, Component.translatable("gui.playertuner.school.no_data"), listX + 9, listY + 9, COLOR_MUTED, false);
        }
        for (int i = 0; i < rows.size(); i++) {
            S2CStatePacket.SchoolRow row = rows.get(i);
            int y = listY + 4 + i * ROW_HEIGHT - scroll;
            if (y + ROW_HEIGHT < listY || y > listY + listHeight) {
                continue;
            }
            boolean selected = row.id().equals(selectedSchool);
            graphics.fill(listX, y, listX + listWidth, y + ROW_HEIGHT - 2, selected ? COLOR_SELECTED : COLOR_ROW);
            graphics.drawString(font, schoolLabel(row), listX + 9, y + 5, COLOR_TEXT, false);
            String value = formatSchoolValue(row);
            int valueWidth = font.width(value);
            graphics.drawString(font, value, listX + listWidth - 9 - valueWidth, y + 5, selected ? COLOR_ACCENT : COLOR_MUTED, false);
            graphics.drawString(font, shorten(row.id(), listWidth - 20), listX + 9, y + 16, 0xFF788392, false);
        }
        graphics.disableScissor();
    }
    private void renderAttributeList(GuiGraphics graphics) {
        List<S2CStatePacket.AttributeRow> rows = filteredAttributes();
        graphics.enableScissor(listX, listY, listX + listWidth, listY + listHeight);
        if (rows.isEmpty()) {
            graphics.drawString(font, Component.translatable("gui.playertuner.no_results"), listX + 9, listY + 9, COLOR_MUTED, false);
        }
        for (int i = 0; i < rows.size(); i++) {
            S2CStatePacket.AttributeRow row = rows.get(i);
            int y = listY + 4 + i * ROW_HEIGHT - scroll;
            if (y + ROW_HEIGHT < listY || y > listY + listHeight) {
                continue;
            }
            boolean selected = row.id().equals(selectedAttribute);
            graphics.fill(listX, y, listX + listWidth, y + ROW_HEIGHT - 2, selected ? COLOR_SELECTED : COLOR_ROW);
            graphics.drawString(font, displayName(row), listX + 9, y + 5, COLOR_TEXT, false);
            String shownValue = (tab == 4 || tab == 5)
                    ? Component.translatable("gui.playertuner.current_short").getString() + " " + formatAttribute(row, row.value())
                    : Component.translatable("gui.playertuner.base_short").getString() + " " + formatAttribute(row, row.base());
            int valueWidth = font.width(shownValue);
            graphics.drawString(font, shownValue, listX + listWidth - 9 - valueWidth, y + 5,
                    selected ? COLOR_ACCENT : COLOR_MUTED, false);
            String source = shorten(sourceShort(row), Math.max(48, listWidth / 2));
            int sourceWidth = font.width(source);
            String id = shorten(row.id(), Math.max(20, listWidth - sourceWidth - 28));
            graphics.drawString(font, id, listX + 9, y + 16, 0xFF788392, false);
            graphics.drawString(font, source, listX + listWidth - 9 - sourceWidth, y + 16,
                    row.sourceKind() == AttributeSource.MOD ? 0xFFFFC45C : 0xFF788392, false);
        }
        graphics.disableScissor();
    }

        private void renderEditor(GuiGraphics graphics) {
        graphics.fill(editorX, editorY, editorX + editorWidth, editorY + listHeight, 0x88404A58);
        fillBorder(graphics, editorX, editorY, editorWidth, listHeight);
        if (tab == 0) {
            CoreSpec spec = selectedCore();
            if (spec == null) {
                return;
            }
            graphics.drawString(font, Component.translatable(spec.translationKey()), editorX + 14, editorY + 5, COLOR_TEXT, false);
            String currentText = "max_health".equals(spec.id())
                    ? Component.translatable("gui.playertuner.core.max_health_detail",
                    formatCore(spec, coreValue(spec)),
                    formatKind(ValueKind.NUMBER, state == null ? 0.0D : state.maxHealth, 1)).getString()
                    : Component.translatable("gui.playertuner.current", formatCore(spec, coreValue(spec))).getString();
            graphics.drawString(font, currentText, editorX + 14, editorY + 21, COLOR_MUTED, false);
            graphics.drawString(font, editLabel(spec.kind()), editorX + 14, editorY + 42, COLOR_TEXT, false);
            graphics.drawString(font, Component.translatable("gui.playertuner.range", formatKind(spec.kind(), coreMin(spec), spec.decimals()), formatKind(spec.kind(), coreMax(spec), spec.decimals())).getString(),
                    editorX + 102, editorY + 42, COLOR_MUTED, false);
            graphics.drawString(font, status, editorX + 102, editorY + 21, COLOR_ACCENT, false);
            if (!isCoreAvailable(spec)) {
                graphics.drawString(font, Component.translatable("gui.playertuner.unavailable"), editorX + 102, editorY + 21, 0xFFFF8C7A, false);
            }
        } else if (tab == 3) {
            S2CStatePacket.SchoolRow row = selectedSchoolRow();
            if (row == null) {
                graphics.drawString(font, Component.translatable("gui.playertuner.school.no_data"), editorX + 14, editorY + 8, COLOR_MUTED, false);
                return;
            }
            graphics.drawString(font, schoolLabel(row), editorX + 14, editorY + 5, COLOR_TEXT, false);
            graphics.drawString(font, Component.translatable("gui.playertuner.current", format(row.value(), 0)).getString(),
                    editorX + 14, editorY + 21, COLOR_MUTED, false);
            graphics.drawString(font, editLabel(row.kind()), editorX + 14, editorY + 42, COLOR_TEXT, false);
            String rangeText = row.id().startsWith("travel:")
                    ? Component.translatable("gui.playertuner.school.unlimited_reference",
                    format(row.maxValue(), 0)).getString()
                    : Component.translatable("gui.playertuner.range", "0", format(row.maxValue(), 0)).getString();
            graphics.drawString(font, rangeText, editorX + 102, editorY + 42, COLOR_MUTED, false);
            graphics.drawString(font, status, editorX + 102, editorY + 21, COLOR_ACCENT, false);
        } else if (tab == 4) {
            renderCompositionEditor(graphics);
        } else if (tab == 5) {
            renderGuideEditor(graphics);
        } else {
            S2CStatePacket.AttributeRow row = selectedAttributeRow();
            if (row == null) {
                graphics.drawString(font, Component.translatable("gui.playertuner.select_attribute"), editorX + 14, editorY + 8, COLOR_MUTED, false);
                return;
            }
            graphics.drawString(font, displayName(row), editorX + 14, editorY + 5, COLOR_TEXT, false);
            graphics.drawString(font, shorten(row.id(), editorWidth - 28), editorX + 14, editorY + 18, 0xFF788392, false);
            graphics.drawString(font, shorten(sourceFull(row), editorWidth - 28), editorX + 14, editorY + 30,
                    row.sourceKind() == AttributeSource.MOD ? 0xFFFFC45C : COLOR_MUTED, false);
            graphics.drawString(font, Component.translatable("gui.playertuner.attribute_current", formatAttribute(row, row.value()), formatAttribute(row, row.base())).getString(),
                    editorX + 14, editorY + 40, COLOR_MUTED, false);
            graphics.drawString(font, editLabel(row.kind()), editorX + 14, editorY + 48, COLOR_TEXT, false);
            graphics.drawString(font, status, editorX + 102, editorY + 40, COLOR_ACCENT, false);
        }
    }
    private void renderGuideEditor(GuiGraphics graphics) {
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        if (row == null) {
            graphics.drawString(font, Component.translatable("gui.playertuner.select_attribute"),
                    editorX + 14, editorY + 8, COLOR_MUTED, false);
            return;
        }
        String group = AttributeGuide.groupKey(row.id());
        List<S2CStatePacket.AttributeRow> related = relatedAttributes(row);
        graphics.drawString(font, displayName(row), editorX + 14, editorY + 5, COLOR_TEXT, false);
        graphics.drawString(font, shorten(row.id(), editorWidth - 28), editorX + 14, editorY + 18, 0xFF788392, false);
        graphics.drawString(font, shorten(sourceFull(row), editorWidth - 28), editorX + 14, editorY + 30,
                row.sourceKind() == AttributeSource.MOD ? 0xFFFFC45C : COLOR_MUTED, false);
        graphics.drawString(font, Component.translatable("gui.playertuner.guide.summary",
                AttributeGuide.groupLabel(group), Integer.toString(related.size())).getString(),
                editorX + 14, editorY + 42, COLOR_MUTED, false);

        List<CompositionLine> lines = guideLines(row, related, group);
        int contentX = editorX + 14;
        int contentY = editorY + 56;
        int contentBottom = editorY + listHeight - 8;
        int visibleHeight = Math.max(1, contentBottom - contentY);
        int maxScroll = Math.max(0, lines.size() * COMPOSITION_LINE_HEIGHT - visibleHeight);
        guideScroll = Mth.clamp(guideScroll, 0, maxScroll);

        graphics.enableScissor(editorX + 1, contentY, editorX + editorWidth - 1, contentBottom);
        for (int i = 0; i < lines.size(); i++) {
            CompositionLine line = lines.get(i);
            int y = contentY + i * COMPOSITION_LINE_HEIGHT - guideScroll;
            if (y + COMPOSITION_LINE_HEIGHT < contentY || y > contentBottom) {
                continue;
            }
            int indent = line.indent();
            int width = Math.max(40, editorWidth - 28 - indent);
            graphics.drawString(font, shorten(line.text(), width), contentX + indent, y, line.color(), false);
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int thumbHeight = Math.max(18, visibleHeight * visibleHeight / (visibleHeight + maxScroll));
            int thumbY = contentY + (visibleHeight - thumbHeight) * guideScroll / maxScroll;
            int scrollX = editorX + editorWidth - 7;
            graphics.fill(scrollX, contentY, scrollX + 3, contentBottom, 0x663D4653);
            graphics.fill(scrollX, thumbY, scrollX + 3, thumbY + thumbHeight, COLOR_ACCENT);
        }
    }

    private List<CompositionLine> guideLines(S2CStatePacket.AttributeRow row,
                                              List<S2CStatePacket.AttributeRow> related,
                                              String group) {
        List<CompositionLine> lines = new ArrayList<>();
        AttributeGuide.GuideEntry entry = AttributeGuide.get(row.id());
        addCompositionSection(lines, "gui.playertuner.guide.effect_section");
        addCompositionLine(lines, "gui.playertuner.guide.system", AttributeGuide.groupLabel(group));
        addCompositionLine(lines, "gui.playertuner.guide.actual_effect",
                entry == null ? AttributeGuide.shortEffect(row.id()) : entry.effect());
        addCompositionLine(lines, "gui.playertuner.guide.relationship",
                entry == null
                        ? Component.translatable("gui.playertuner.guide.generic_relationship").getString()
                        : entry.relation());
        addCompositionLine(lines, "gui.playertuner.guide.scale",
                entry == null
                        ? Component.translatable("gui.playertuner.guide.generic_scale").getString()
                        : entry.scale());
        addCompositionLine(lines, "gui.playertuner.guide.default_value", formatAttribute(row, row.defaultValue()));
        addCompositionLine(lines, "gui.playertuner.guide.current_value", formatAttribute(row, row.base()));

        addCompositionSection(lines, "gui.playertuner.guide.related_section");
        lines.add(new CompositionLine(Component.translatable("gui.playertuner.guide.group_summary").getString(),
                COLOR_MUTED, 0));
        String groupNote = AttributeGuide.groupNote(group);
        if (!groupNote.isBlank()) {
            lines.add(new CompositionLine(groupNote, COLOR_MUTED, 0));
        }
        lines.add(new CompositionLine("", COLOR_MUTED, 0));
        for (S2CStatePacket.AttributeRow sibling : related) {
            String text = "[" + sourceName(sibling) + "] " + displayName(sibling) + " — "
                    + AttributeGuide.shortEffect(sibling.id());
            lines.add(new CompositionLine(text, sibling.id().equals(row.id()) ? COLOR_ACCENT : COLOR_TEXT, 6));
        }
        addCompositionSection(lines, "gui.playertuner.guide.note_section");
        lines.add(new CompositionLine(Component.translatable("gui.playertuner.guide.independent_note").getString(),
                COLOR_MUTED, 0));
        return lines;
    }

    private List<S2CStatePacket.AttributeRow> relatedAttributes(S2CStatePacket.AttributeRow row) {
        if (state == null) {
            return List.of();
        }
        String group = AttributeGuide.groupKey(row.id());
        List<S2CStatePacket.AttributeRow> result = new ArrayList<>();
        for (S2CStatePacket.AttributeRow sibling : state.attributes) {
            if (AttributeGuide.groupKey(sibling.id()).equals(group)) {
                result.add(sibling);
            }
        }
        result.sort((left, right) -> displayName(left).compareToIgnoreCase(displayName(right)));
        return result;
    }

    private int guideMaxScroll() {
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        if (row == null) {
            return 0;
        }
        int visibleHeight = Math.max(1, listHeight - 64);
        return Math.max(0, guideLines(row, relatedAttributes(row), AttributeGuide.groupKey(row.id())).size()
                * COMPOSITION_LINE_HEIGHT - visibleHeight);
    }
    private void renderCompositionEditor(GuiGraphics graphics) {
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        if (row == null) {
            graphics.drawString(font, Component.translatable("gui.playertuner.select_attribute"),
                    editorX + 14, editorY + 8, COLOR_MUTED, false);
            return;
        }

        graphics.drawString(font, displayName(row), editorX + 14, editorY + 5, COLOR_TEXT, false);
        graphics.drawString(font, shorten(row.id(), editorWidth - 28), editorX + 14, editorY + 18, 0xFF788392, false);
        graphics.drawString(font, shorten(sourceFull(row), editorWidth - 28), editorX + 14, editorY + 30,
                row.sourceKind() == AttributeSource.MOD ? 0xFFFFC45C : COLOR_MUTED, false);
        graphics.drawString(font, Component.translatable("gui.playertuner.composition.summary",
                        formatAttribute(row, row.base()), formatAttribute(row, row.value())).getString(),
                editorX + 14, editorY + 42, COLOR_MUTED, false);

        int contentX = editorX + 14;
        int contentY = editorY + 56;
        int contentBottom = editorY + listHeight - 8;
        int visibleHeight = Math.max(1, contentBottom - contentY);
        List<CompositionLine> lines = compositionLines(row);
        int maxScroll = Math.max(0, lines.size() * COMPOSITION_LINE_HEIGHT - visibleHeight);
        compositionScroll = Mth.clamp(compositionScroll, 0, maxScroll);

        graphics.enableScissor(editorX + 1, contentY, editorX + editorWidth - 1, contentBottom);
        for (int i = 0; i < lines.size(); i++) {
            CompositionLine line = lines.get(i);
            int y = contentY + i * COMPOSITION_LINE_HEIGHT - compositionScroll;
            if (y + COMPOSITION_LINE_HEIGHT < contentY || y > contentBottom) {
                continue;
            }
            int indent = line.indent();
            int width = Math.max(40, editorWidth - 28 - indent);
            graphics.drawString(font, shorten(line.text(), width), contentX + indent, y, line.color(), false);
        }
        graphics.disableScissor();

        if (maxScroll > 0) {
            int trackTop = contentY;
            int trackHeight = visibleHeight;
            int thumbHeight = Math.max(18, trackHeight * visibleHeight / (visibleHeight + maxScroll));
            int thumbY = trackTop + (trackHeight - thumbHeight) * compositionScroll / maxScroll;
            int scrollX = editorX + editorWidth - 7;
            graphics.fill(scrollX, trackTop, scrollX + 3, trackTop + trackHeight, 0x663D4653);
            graphics.fill(scrollX, thumbY, scrollX + 3, thumbY + thumbHeight, COLOR_ACCENT);
        }
    }

    private List<CompositionLine> compositionLines(S2CStatePacket.AttributeRow row) {
        List<CompositionLine> lines = new ArrayList<>();
        addCompositionSection(lines, "gui.playertuner.composition.base_section");
        addCompositionLine(lines, "gui.playertuner.composition.original_base", formatAttribute(row, row.originalBase()));
        if (row.tunerModified()) {
            double delta = row.base() - row.originalBase();
            addCompositionLine(lines, "gui.playertuner.composition.tuner_delta", signedAttribute(row, delta),
                    0xFF7ED6A5);
        } else {
            addCompositionLine(lines, "gui.playertuner.composition.tuner_unchanged", "0");
        }
        addCompositionLine(lines, "gui.playertuner.composition.current_base", formatAttribute(row, row.base()),
                COLOR_TEXT);
        lines.add(new CompositionLine(Component.translatable(row.pinned()
                ? "gui.playertuner.composition.pin_on" : "gui.playertuner.composition.pin_off").getString(),
                row.pinned() ? 0xFF7ED6A5 : COLOR_MUTED, 6));
        if (row.pinned() && row.pinCorrections() > 0L) {
            lines.add(new CompositionLine(Component.translatable("gui.playertuner.composition.pin_corrections",
                    Long.toString(row.pinCorrections())).getString(), 0xFFFFC45C, 6));
        }

        double fixedSum = 0.0D;
        double baseFactor = 1.0D;
        double totalFactor = 1.0D;
        int fixedCount = 0;
        int baseMultiplierCount = 0;
        int totalMultiplierCount = 0;
        for (S2CStatePacket.AttributeModifierRow modifier : row.modifiers()) {
            switch (modifier.operation()) {
                case 0 -> {
                    fixedSum += modifier.amount();
                    fixedCount++;
                }
                case 1 -> {
                    baseFactor += modifier.amount();
                    baseMultiplierCount++;
                }
                case 2 -> {
                    totalFactor *= 1.0D + modifier.amount();
                    totalMultiplierCount++;
                }
                default -> {
                }
            }
        }

        addCompositionSection(lines, "gui.playertuner.composition.fixed_section");
        if (fixedCount == 0) {
            addCompositionLine(lines, "gui.playertuner.composition.none", "", COLOR_MUTED, 8);
        } else {
            for (S2CStatePacket.AttributeModifierRow modifier : row.modifiers()) {
                if (modifier.operation() == 0) {
                    lines.add(new CompositionLine(modifierText(row, modifier), 0xFF7ED6A5, 8));
                }
            }
        }
        double afterFixed = row.base() + fixedSum;
        addCompositionLine(lines, "gui.playertuner.composition.subtotal", formatAttribute(row, afterFixed), COLOR_TEXT);

        addCompositionSection(lines, "gui.playertuner.composition.multiply_base_section");
        if (baseMultiplierCount == 0) {
            addCompositionLine(lines, "gui.playertuner.composition.none", "", COLOR_MUTED, 8);
        } else {
            for (S2CStatePacket.AttributeModifierRow modifier : row.modifiers()) {
                if (modifier.operation() == 1) {
                    lines.add(new CompositionLine(modifierText(row, modifier), 0xFFFFC45C, 8));
                }
            }
        }
        double afterBaseMultipliers = afterFixed * baseFactor;
        addCompositionLine(lines, "gui.playertuner.composition.subtotal", formatAttribute(row, afterBaseMultipliers),
                COLOR_TEXT);

        addCompositionSection(lines, "gui.playertuner.composition.multiply_total_section");
        if (totalMultiplierCount == 0) {
            addCompositionLine(lines, "gui.playertuner.composition.none", "", COLOR_MUTED, 8);
        } else {
            for (S2CStatePacket.AttributeModifierRow modifier : row.modifiers()) {
                if (modifier.operation() == 2) {
                    lines.add(new CompositionLine(modifierText(row, modifier), 0xFFC89DFF, 8));
                }
            }
        }
        double calculated = afterBaseMultipliers * totalFactor;
        addCompositionLine(lines, "gui.playertuner.composition.subtotal", formatAttribute(row, calculated), COLOR_TEXT);

        addCompositionSection(lines, "gui.playertuner.composition.final_section");
        addCompositionLine(lines, "gui.playertuner.composition.calculated", formatAttribute(row, calculated), COLOR_MUTED);
        addCompositionLine(lines, "gui.playertuner.composition.final", formatAttribute(row, row.value()), COLOR_ACCENT);

        addCompositionSection(lines, "gui.playertuner.composition.note_section");
        lines.add(new CompositionLine(Component.translatable("gui.playertuner.composition.order").getString(), COLOR_MUTED, 0));
        lines.add(new CompositionLine(Component.translatable("gui.playertuner.composition.source_note").getString(), COLOR_MUTED, 0));
        return lines;
    }

    private void addCompositionSection(List<CompositionLine> lines, String key) {
        if (!lines.isEmpty()) {
            lines.add(new CompositionLine("", COLOR_MUTED, 0));
        }
        lines.add(new CompositionLine(Component.translatable(key).getString(), COLOR_ACCENT, 0));
    }

    private void addCompositionLine(List<CompositionLine> lines, String key, String value) {
        addCompositionLine(lines, key, value, COLOR_MUTED);
    }

    private void addCompositionLine(List<CompositionLine> lines, String key, String value, int color) {
        addCompositionLine(lines, key, value, color, 6);
    }

    private void addCompositionLine(List<CompositionLine> lines, String key, String value, int color, int indent) {
        lines.add(new CompositionLine(Component.translatable(key, value).getString(), color, indent));
    }

    private String modifierText(S2CStatePacket.AttributeRow row, S2CStatePacket.AttributeModifierRow modifier) {
        String amount;
        if (modifier.operation() == 0) {
            amount = signedAttribute(row, modifier.amount());
        } else {
            double factor = 1.0D + modifier.amount();
            amount = "×" + format(factor, 3) + " (" + signedPercent(modifier.amount()) + ")";
        }
        String source = modifierSource(modifier.name());
        String id = modifier.uuid().length() > 8 ? modifier.uuid().substring(0, 8) : modifier.uuid();
        return amount + "  " + source + "  [" + id + "]";
    }

    private String modifierSource(String name) {
        if (name == null || name.isBlank() || name.indexOf('%') >= 0) {
            return name == null ? "" : name;
        }
        try {
            String translated = Component.translatable(name).getString();
            return translated.isBlank() ? name : translated;
        } catch (RuntimeException exception) {
            return name;
        }
    }

    private String signedAttribute(S2CStatePacket.AttributeRow row, double amount) {
        String value = formatAttribute(row, Math.abs(amount));
        return (amount < 0.0D ? "-" : "+") + value;
    }

    private String signedPercent(double amount) {
        return (amount < 0.0D ? "-" : "+") + format(Math.abs(amount) * 100.0D, 2) + "%";
    }

    private int compositionMaxScroll() {
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        if (row == null) {
            return 0;
        }
        int visibleHeight = Math.max(1, listHeight - 64);
        return Math.max(0, compositionLines(row).size() * COMPOSITION_LINE_HEIGHT - visibleHeight);
    }
    private void fillBorder(GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.fill(x, y, x + w, y + 1, COLOR_BORDER);
        graphics.fill(x, y + h - 1, x + w, y + h, COLOR_BORDER);
        graphics.fill(x, y, x + 1, y + h, COLOR_BORDER);
        graphics.fill(x + w - 1, y, x + w, y + h, COLOR_BORDER);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0 && mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listY && mouseY <= listY + listHeight) {
            int index = (int) ((mouseY - listY - 4 + scroll) / ROW_HEIGHT);
            if (tab == 0) {
                List<CoreSpec> specs = visibleCoreSpecs();
                if (index >= 0 && index < specs.size()) {
                    selectedCore = specs.get(index).id();
                    scroll = Mth.clamp(scroll, 0, maxScroll());
                    syncEditor();
                    return true;
                }
            } else if (tab == 3) {
                List<S2CStatePacket.SchoolRow> rows = schoolRows();
                if (index >= 0 && index < rows.size()) {
                    selectedSchool = rows.get(index).id();
                    scroll = Mth.clamp(scroll, 0, maxScroll());
                    syncEditor();
                    return true;
                }
            } else {
                List<S2CStatePacket.AttributeRow> rows = filteredAttributes();
                if (index >= 0 && index < rows.size()) {
                    selectedAttribute = rows.get(index).id();
                    compositionScroll = 0;
            guideScroll = 0;
                    scroll = Mth.clamp(scroll, 0, maxScroll());
                    syncEditor();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listY && mouseY <= listY + listHeight) {
            scroll = Mth.clamp(scroll + (scrollY < 0 ? ROW_HEIGHT * 2 : -ROW_HEIGHT * 2), 0, maxScroll());
            return true;
        }
        if (tab == 4 && mouseX >= editorX && mouseX <= editorX + editorWidth
                && mouseY >= editorY && mouseY <= editorY + listHeight) {
            compositionScroll = Mth.clamp(compositionScroll
                    + (scrollY < 0 ? COMPOSITION_LINE_HEIGHT * 3 : -COMPOSITION_LINE_HEIGHT * 3),
                    0, compositionMaxScroll());
            return true;
        }
        if (tab == 5 && mouseX >= editorX && mouseX <= editorX + editorWidth
                && mouseY >= editorY && mouseY <= editorY + listHeight) {
            guideScroll = Mth.clamp(guideScroll
                    + (scrollY < 0 ? COMPOSITION_LINE_HEIGHT * 3 : -COMPOSITION_LINE_HEIGHT * 3),
                    0, guideMaxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (valueBox.isFocused() && (keyCode == 257 || keyCode == 335)) {
            applySelected();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void applySelected() {
        try {
            double entered = parseValue(valueBox.getValue());
            if (selectedInteger()) {
                entered = Math.round(entered);
            }
            if (tab == 0) {
                CoreSpec spec = selectedCore();
                double display = Mth.clamp(entered, coreDisplayMin(spec), coreDisplayMax(spec));
                Network.setCore(spec.id(), fromDisplay(spec.kind(), display));
                valueBox.setValue(format(display, selectedDecimals()));
            } else if (tab == 3) {
                S2CStatePacket.SchoolRow row = selectedSchoolRow();
                if (row == null) {
                    return;
                }
                double display = row.id().startsWith("travel:") ? Math.max(0.0D, entered) : Mth.clamp(entered, 0.0D, row.maxValue());
                Network.setSchool(row.id(), display);
                valueBox.setValue(format(display, 0));
            } else {
                S2CStatePacket.AttributeRow row = selectedAttributeRow();
                if (row == null) {
                    return;
                }
                double display = Mth.clamp(entered, attributeDisplayMin(row), attributeDisplayMax(row));
                Network.setAttribute(row.id(), fromDisplay(row.kind(), display));
                valueBox.setValue(format(display, selectedDecimals()));
            }
            status = Component.translatable("gui.playertuner.sent").getString();
        } catch (NumberFormatException exception) {
            status = Component.translatable("gui.playertuner.invalid").getString();
        }
    }

    private void applyAdd() {
        applyRelative(Operation.ADD);
    }

    private void applySubtract() {
        applyRelative(Operation.SUBTRACT);
    }

    private void applyMultiply() {
        applyRelative(Operation.MULTIPLY);
    }

    private void applyRelative(Operation operation) {
        try {
            double entered = parseValue(valueBox.getValue());
            boolean multiply = operation == Operation.MULTIPLY;
            if (!multiply && selectedInteger()) {
                entered = Math.round(entered);
            }
            if (tab == 0) {
                CoreSpec spec = selectedCore();
                double current = coreValue(spec);
                double delta = fromDisplay(spec.kind(), entered);
                double raw = switch (operation) {
                    case ADD -> current + delta;
                    case SUBTRACT -> current - delta;
                    case MULTIPLY -> current * entered;
                };
                raw = Mth.clamp(raw, coreMin(spec), coreMax(spec));
                Network.setCore(spec.id(), raw);
                valueBox.setValue(format(toDisplay(spec.kind(), raw), selectedDecimals()));
            } else if (tab == 3) {
                S2CStatePacket.SchoolRow row = selectedSchoolRow();
                if (row == null) {
                    return;
                }
                double next = switch (operation) {
                    case ADD -> row.value() + entered;
                    case SUBTRACT -> row.value() - entered;
                    case MULTIPLY -> row.value() * entered;
                };
                next = row.id().startsWith("travel:") ? Math.max(0.0D, Math.round(next)) : Mth.clamp(Math.round(next), 0, row.maxValue());
                Network.setSchool(row.id(), next);
                valueBox.setValue(format(next, 0));
            } else {
                S2CStatePacket.AttributeRow row = selectedAttributeRow();
                if (row == null) {
                    return;
                }
                switch (operation) {
                    case ADD -> Network.addAttribute(row.id(), fromDisplay(row.kind(), entered));
                    case SUBTRACT -> Network.subtractAttribute(row.id(), fromDisplay(row.kind(), entered));
                    case MULTIPLY -> Network.multiplyAttribute(row.id(), entered);
                }
            }
            status = Component.translatable(switch (operation) {
                case ADD -> "gui.playertuner.added";
                case SUBTRACT -> "gui.playertuner.subtracted";
                case MULTIPLY -> "gui.playertuner.multiplied";
            }).getString();
        } catch (NumberFormatException exception) {
            status = Component.translatable("gui.playertuner.invalid").getString();
        }
    }
    private void resetSelected() {
        if (tab == 0) {
            CoreSpec spec = selectedCore();
            Network.setCore(spec.id(), coreMin(spec));
        } else if (tab == 3) {
            S2CStatePacket.SchoolRow row = selectedSchoolRow();
            if (row != null) {
                Network.setSchool(row.id(), 0.0D);
            }
        } else {
            S2CStatePacket.AttributeRow row = selectedAttributeRow();
            if (row != null) {
                Network.resetAttribute(row.id());
            }
        }
        status = Component.translatable("gui.playertuner.restored").getString();
    }

    private void toggleSelectedLock() {
        CoreSpec spec = selectedCore();
        if (spec != null && spec.lockBit() != 0) {
            Network.toggleLock(spec.id());
            status = Component.translatable("gui.playertuner.sent").getString();
        }
    }

    private void toggleSelectedPin() {
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        if (row == null) {
            return;
        }
        Network.toggleAttributePin(row.id());
        status = Component.translatable(row.pinned() ? "gui.playertuner.unpinned" : "gui.playertuner.pinned").getString();
    }

    private void updatePinButton() {
        if (pinButton == null) {
            return;
        }
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        boolean visible = (tab == 1 || tab == 2 || tab == 4) && row != null;
        pinButton.visible = visible;
        pinButton.active = visible;
        if (visible) {
            pinButton.setMessage(Component.translatable(row.pinned()
                    ? "gui.playertuner.unpin" : "gui.playertuner.pin"));
        }
    }
    private void resetSelectedDefault() {
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        if (row == null) {
            return;
        }
        Network.resetAttributeDefault(row.id());
        status = Component.translatable("gui.playertuner.default_restored").getString();
    }

    private void updateDefaultButton() {
        if (defaultButton == null) {
            return;
        }
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        boolean visible = (tab == 1 || tab == 2 || tab == 4) && row != null;
        defaultButton.visible = visible;
        defaultButton.active = visible;
    }
    private void quickSet(String key, double value) {
        Network.setCore(key, value);
        status = Component.translatable("gui.playertuner.sent").getString();
    }

    private double selectedValue() {
        if (tab == 0) {
            CoreSpec spec = selectedCore();
            return spec == null ? 0.0D : toDisplay(spec.kind(), coreValue(spec));
        }
        if (tab == 3) {
            S2CStatePacket.SchoolRow row = selectedSchoolRow();
            return row == null ? 0.0D : row.value();
        }
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        return row == null ? 0.0D : toDisplay(row.kind(), row.base());
    }

    private int selectedDecimals() {
        if (tab == 0) {
            CoreSpec spec = selectedCore();
            return spec == null ? 2 : kindDecimals(spec.kind(), spec.decimals());
        }
        if (tab == 3) {
            return 0;
        }
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        return row == null ? 2 : kindDecimals(row.kind(), 2);
    }

    private boolean selectedInteger() {
        if (tab == 0) {
            CoreSpec spec = selectedCore();
            return spec != null && isIntegerKind(spec.kind());
        }
        if (tab == 3) {
            return true;
        }
        S2CStatePacket.AttributeRow row = selectedAttributeRow();
        return row != null && isIntegerKind(row.kind());
    }

    private double coreDisplayMin(CoreSpec spec) {
        return spec == null ? 0.0D : toDisplay(spec.kind(), coreMin(spec));
    }

    private double coreDisplayMax(CoreSpec spec) {
        return spec == null ? 0.0D : toDisplay(spec.kind(), coreMax(spec));
    }

    private double coreDisplayStep(CoreSpec spec) {
        return spec == null ? 1.0D : displayStep(spec.kind(), spec.step());
    }

    private double attributeDisplayMin(S2CStatePacket.AttributeRow row) {
        return toDisplay(row.kind(), row.minValue());
    }

    private double attributeDisplayMax(S2CStatePacket.AttributeRow row) {
        return toDisplay(row.kind(), row.maxValue());
    }

    private double attributeDisplayStep(S2CStatePacket.AttributeRow row) {
        return displayStep(row.kind(), 0.1D);
    }
    private List<CoreSpec> visibleCoreSpecs() {
        List<CoreSpec> specs = new ArrayList<>();
        for (CoreSpec spec : coreSpecs) {
            if (isCoreAvailable(spec)) {
                specs.add(spec);
            }
        }
        return specs;
    }

    private boolean isCoreAvailable(CoreSpec spec) {
        if (spec.id().equals("mana")) {
            return state != null && state.hasMana;
        }
        if (spec.id().equals("scale")) {
            return state != null && state.hasScale;
        }
        return true;
    }

    private CoreSpec selectedCore() {
        for (CoreSpec spec : coreSpecs) {
            if (spec.id().equals(selectedCore)) {
                return spec;
            }
        }
        return null;
    }

    private double coreValue(CoreSpec spec) {
        if (state == null) {
            return 0.0D;
        }
        return switch (spec.id()) {
            case "health" -> state.health;
            case "max_health" -> attributeBase("minecraft:generic.max_health");
            case "absorption" -> state.absorption;
            case "food" -> state.food;
            case "saturation" -> state.saturation;
            case "exhaustion" -> state.exhaustion;
            case "air" -> state.air;
            case "xp_level" -> state.xpLevel;
            case "xp_progress" -> state.xpProgress;
            case "total_xp" -> state.totalXp;
            case "fire_ticks" -> state.fireTicks;
            case "mana" -> state.mana;
            case "scale" -> state.scale;
            default -> 0.0D;
        };
    }

    private double coreMin(CoreSpec spec) {
        return spec.min();
    }

    private double coreMax(String id) {
        if ("health".equals(id)) {
            return state == null ? 20.0D : Math.max(1.0D, state.maxHealth);
        }
        if ("air".equals(id)) {
            return state == null ? 300.0D : Math.max(1, state.maxAir);
        }
        if ("mana".equals(id)) {
            return state == null ? 100.0D : Math.max(1.0F, state.maxMana);
        }
        if ("scale".equals(id)) {
            return 10.0D;
        }
        for (CoreSpec spec : coreSpecs) {
            if (spec.id().equals(id)) {
                return spec.max();
            }
        }
        return 0.0D;
    }

    private double coreMax(CoreSpec spec) {
        return spec == null ? 0.0D : coreMax(spec.id());
    }

    private double attributeBase(String id) {
        if (state != null) {
            for (S2CStatePacket.AttributeRow row : state.attributes) {
                if (row.id().equals(id)) {
                    return row.base();
                }
            }
        }
        return 0.0D;
    }
    private List<S2CStatePacket.AttributeRow> filteredAttributes() {
        if (state == null) {
            return List.of();
        }
        String query = search.trim().toLowerCase(Locale.ROOT);
        List<S2CStatePacket.AttributeRow> result = new ArrayList<>();
        for (S2CStatePacket.AttributeRow row : state.attributes) {
            if (tab == 1 && !isMagicAttribute(row)) {
                continue;
            }
            if (query.isEmpty()
                    || row.id().toLowerCase(Locale.ROOT).contains(query)
                    || displayName(row).toLowerCase(Locale.ROOT).contains(query)
                    || sourceName(row).toLowerCase(Locale.ROOT).contains(query)
                    || PinyinSearch.matches(displayName(row), query)
                    || PinyinSearch.matches(sourceName(row), query)) {
                result.add(row);
            }
        }
        return result;
    }

    private boolean isMagicAttribute(S2CStatePacket.AttributeRow row) {
        String id = row.id().toLowerCase(Locale.ROOT);
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        String namespace = id.contains(":") ? id.substring(0, id.indexOf(':')) : "";
        if (namespace.equals("irons_spellbooks") || namespace.equals("goety")) {
            return true;
        }
        return path.contains("spell")
                || path.contains("magic")
                || path.contains("mana")
                || path.contains("cooldown")
                || path.contains("cast")
                || path.contains("soul")
                || path.contains("potency")
                || path.contains("discount")
                || path.equals("fire_damage")
                || path.equals("cold_damage");
    }
    private S2CStatePacket.AttributeRow selectedAttributeRow() {
        if (state == null || selectedAttribute == null) {
            return null;
        }
        for (S2CStatePacket.AttributeRow row : state.attributes) {
            if (row.id().equals(selectedAttribute)) {
                return row;
            }
        }
        return null;
    }

    private int maxScroll() {
        int count = tab == 0 ? visibleCoreSpecs().size() : (tab == 3 ? schoolRows().size() : filteredAttributes().size());
        return Math.max(0, count * ROW_HEIGHT + 8 - listHeight);
    }

    private List<S2CStatePacket.SchoolRow> schoolRows() {
        return state == null ? List.of() : state.schoolRows;
    }

    private S2CStatePacket.SchoolRow selectedSchoolRow() {
        for (S2CStatePacket.SchoolRow row : schoolRows()) {
            if (row.id().equals(selectedSchool)) {
                return row;
            }
        }
        List<S2CStatePacket.SchoolRow> rows = schoolRows();
        return rows.isEmpty() ? null : rows.get(0);
    }

    private String schoolLabel(S2CStatePacket.SchoolRow row) {
        String key = switch (row.id()) {
            case "blood:level" -> "gui.playertuner.school.blood.level";
            case "blood:kill_count" -> "gui.playertuner.school.blood.kills";
            case "blood:upgrade_kill_count" -> "gui.playertuner.school.blood.upgrade_kills";
            case "gourmet:food_count" -> "gui.playertuner.school.gourmet.foods";
            case "ascetic:decay_percent" -> "gui.playertuner.school.ascetic.decay";
            default -> {
                if (row.id().startsWith("travel:")) {
                    yield "gui.playertuner.school.travel." + row.id().substring("travel:".length());
                }
                yield row.id();
            }
        };
        String translated = Component.translatable(key).getString();
        return translated.equals(key) ? row.id() : translated;
    }

    private String formatSchoolValue(S2CStatePacket.SchoolRow row) {
        return format(row.value(), 0);
    }
    private String sourceName(S2CStatePacket.AttributeRow row) {
        return switch (row.sourceKind()) {
            case AttributeSource.VANILLA -> Component.translatable("gui.playertuner.source.vanilla").getString();
            case AttributeSource.FORGE -> Component.translatable("gui.playertuner.source.forge").getString();
            case AttributeSource.MOD -> {
                String version = row.sourceModVersion().isBlank() ? "" : " " + row.sourceModVersion();
                yield ModNameTranslator.chineseName(row.sourceModId(), row.sourceModName()) + version;
            }
            default -> Component.translatable("gui.playertuner.source.unknown", row.sourceModId()).getString();
        };
    }

    private String sourceShort(S2CStatePacket.AttributeRow row) {
        String label = switch (row.sourceKind()) {
            case AttributeSource.VANILLA -> Component.translatable("gui.playertuner.source.vanilla_short").getString();
            case AttributeSource.FORGE -> "Forge基础";
            case AttributeSource.MOD -> ModNameTranslator.chineseName(row.sourceModId(), row.sourceModName());
            default -> row.sourceModId();
        };
        return "[" + label + "]";
    }

    private String sourceFull(S2CStatePacket.AttributeRow row) {
        return Component.translatable("gui.playertuner.source.full", sourceName(row)).getString();
    }
    private String displayName(S2CStatePacket.AttributeRow row) {
        String translated = Component.translatable(row.descriptionId()).getString();
        if (translated.equals(row.descriptionId())) {
            String path = row.id().substring(row.id().indexOf(':') + 1);
            return path.replace('_', ' ');
        }
        return translated;
    }

    private String shorten(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) {
            return value;
        }
        return font.plainSubstrByWidth(value, maxWidth - font.width("...")) + "...";
    }

    private boolean isIntegerKind(int kind) {
        return kind == ValueKind.INTEGER || kind == ValueKind.BOOLEAN;
    }

    private int kindDecimals(int kind, int fallback) {
        return switch (kind) {
            case ValueKind.INTEGER, ValueKind.BOOLEAN -> 0;
            case ValueKind.PERCENT, ValueKind.MULTIPLIER -> 2;
            default -> fallback;
        };
    }

    private double toDisplay(int kind, double raw) {
        return kind == ValueKind.PERCENT ? raw * 100.0D : raw;
    }

    private double fromDisplay(int kind, double display) {
        return kind == ValueKind.PERCENT ? display / 100.0D : display;
    }

    private double displayStep(int kind, double fallback) {
        return switch (kind) {
            case ValueKind.INTEGER, ValueKind.BOOLEAN, ValueKind.PERCENT -> 1.0D;
            case ValueKind.MULTIPLIER -> 0.05D;
            default -> fallback;
        };
    }

    private String formatCore(CoreSpec spec, double raw) {
        return spec == null ? "0" : formatKind(spec.kind(), raw, spec.decimals());
    }

    private String formatAttribute(S2CStatePacket.AttributeRow row, double raw) {
        return formatKind(row.kind(), raw, 2);
    }

    private String formatKind(int kind, double raw, int fallbackDecimals) {
        return switch (kind) {
            case ValueKind.PERCENT -> format(raw * 100.0D, 2) + "%";
            case ValueKind.MULTIPLIER -> format(raw, 2) + "×";
            case ValueKind.INTEGER -> Long.toString(Math.round(raw));
            case ValueKind.BOOLEAN -> Component.translatable(raw >= 0.5D
                    ? "gui.playertuner.boolean.on" : "gui.playertuner.boolean.off").getString();
            default -> format(raw, fallbackDecimals);
        };
    }

    private String editLabel(int kind) {
        String key = switch (kind) {
            case ValueKind.INTEGER -> "gui.playertuner.edit.integer";
            case ValueKind.PERCENT -> "gui.playertuner.edit.percent";
            case ValueKind.MULTIPLIER -> "gui.playertuner.edit.multiplier";
            case ValueKind.BOOLEAN -> "gui.playertuner.edit.boolean";
            default -> "gui.playertuner.edit.number";
        };
        return Component.translatable(key).getString();
    }
    private String format(double value, int decimals) {
        if (decimals <= 0) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%." + decimals + "f", value);
    }

    private double parseValue(String text) {
        return Double.parseDouble(text.trim().replace(',', '.'));
    }

    private enum Operation {
        ADD,
        SUBTRACT,
        MULTIPLY
    }
    private record CompositionLine(String text, int color, int indent) {
    }

    private record CoreSpec(String id, String translationKey, double min, double max, double step, int decimals, int kind, int lockBit) {
    }
}




























