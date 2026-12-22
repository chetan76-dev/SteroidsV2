package com.steroidsv2.client.gui;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleCategory;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.Setting;
import com.steroidsv2.client.setting.StringSetting;
import com.steroidsv2.client.util.DrawUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class ClickGuiScreen extends GuiScreen {
    private static int RED = 0xFFE34242;
    private static final int PANEL = 0xF214151A;
    private static final int HEADER = 0xFF1D1F25;
    private static final int SURFACE = 0xFF202228;
    private static final int SURFACE_HOVER = 0xFF2A2D35;
    private static final int TEXT = 0xFFF1F1F4;
    private static final int MUTED = 0xFF979AA4;
    private static final int GREEN = 0xFF67D99A;

    public static void setAccentColor(int color) { RED = color; }
    static int getAccentColor() { return RED; }

    private ModuleCategory selected = ModuleCategory.COMBAT;
    private ClientModule selectedModule;
    private ClickGuiLayout.NarrowPage narrowPage = ClickGuiLayout.NarrowPage.MODULES;
    private boolean settingsOpen;
    private boolean profilesOpen;
    private boolean profileNameFocused;
    private String profileNameText = "";
    private String selectedProfile = "default";
    private List<String> profileNames = new ArrayList<String>();
    private int profileScroll;
    private int categoryScroll;
    private int moduleScroll;
    private int settingsScroll;
    private String searchText = "";
    private boolean searchFocused;
    private StringSetting editingStringSetting;
    private boolean capturingGuiKey;
    private boolean capturingModuleKey;
    private final Map<ClientModule, Float> hoverAmount = new IdentityHashMap<ClientModule, Float>();

    public ClickGuiScreen() { }

    public ClickGuiScreen(boolean focusSearch) {
        searchFocused = focusSearch;
    }

    private ClickGuiLayout layout() {
        List<ClientModule> modules = getFilteredModules();
        int settingCount = selectedModule == null ? 0 : selectedModule.getSettings().size();
        int profileCount = profileNames.size();
        ClickGuiLayout result = ClickGuiLayout.compute(width, height, ModuleCategory.values().length,
                modules.size(), settingCount, categoryScroll, moduleScroll, settingsScroll,
                settingsOpen, narrowPage, profilesOpen, profileScroll, profileCount);
        int categoryVisible = result.categoryViewport.height / 29;
        int moduleVisible = result.moduleViewport.height / (result.mode == ClickGuiLayout.Mode.NARROW ? 34 : 31);
        int settingVisible = result.settingsViewport.height / 32;
        int nextCategoryScroll = clamp(categoryScroll, ModuleCategory.values().length, categoryVisible);
        int nextModuleScroll = clamp(moduleScroll, modules.size(), moduleVisible);
        int nextSettingsScroll = clamp(settingsScroll, settingCount, settingVisible);
        int profileVisible = result.profileViewport.height / 27;
        int nextProfileScroll = clamp(profileScroll, profileCount, profileVisible);
        if (nextCategoryScroll != categoryScroll || nextModuleScroll != moduleScroll
                || nextSettingsScroll != settingsScroll || nextProfileScroll != profileScroll) {
            categoryScroll = nextCategoryScroll;
            moduleScroll = nextModuleScroll;
            settingsScroll = nextSettingsScroll;
            profileScroll = nextProfileScroll;
            result = ClickGuiLayout.compute(width, height, ModuleCategory.values().length,
                    modules.size(), settingCount, categoryScroll, moduleScroll, settingsScroll,
                    settingsOpen, narrowPage, profilesOpen, profileScroll, profileCount);
        }
        return result;
    }

    private static int clamp(int value, int count, int visible) {
        return Math.max(0, Math.min(value, Math.max(0, count - Math.max(0, visible))));
    }

    @Override
    public void initGui() {
        categoryScroll = Math.max(0, categoryScroll);
        moduleScroll = Math.max(0, moduleScroll);
        settingsScroll = Math.max(0, settingsScroll);
        profileScroll = Math.max(0, profileScroll);
        refreshProfiles();
        selectedProfile = ClientCore.get().getConfigManager().getActiveProfile();
        profileNameText = selectedProfile;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ClickGuiLayout layout = layout();
        drawDefaultBackground();
        DrawUtil.roundedRect(layout.panel.x, layout.panel.y, layout.panel.width,
                layout.panel.height, 9, PANEL);
        DrawUtil.roundedRect(layout.header.x, layout.header.y, layout.header.width,
                layout.header.height, 9, HEADER);
        Gui.drawRect(layout.panel.x + 12, layout.panel.y + layout.header.height - 3,
                layout.panel.right() - 12, layout.panel.y + layout.header.height - 1, RED);

        fontRendererObj.drawString("SteroidsV2", layout.panel.x + 16,
                layout.panel.y + 13, TEXT);
        String modeLabel = layout.mode == ClickGuiLayout.Mode.WIDE ? "WIDE"
                : layout.mode == ClickGuiLayout.Mode.MEDIUM ? "COMPACT" : "FOCUSED";
        fontRendererObj.drawString(modeLabel, layout.panel.right() - 144,
                layout.panel.y + 15, MUTED);
        fontRendererObj.drawString("ESC  CLOSE", layout.panel.right() - 82,
                layout.panel.y + 15, MUTED);
        DrawUtil.roundedRect(layout.profileButton.x, layout.profileButton.y,
                layout.profileButton.width, layout.profileButton.height, 5,
                profilesOpen ? 0xFF352126 : SURFACE);
        fontRendererObj.drawString("PROFILES", layout.profileButton.x + 5,
                layout.profileButton.y + 8, profilesOpen ? RED : TEXT);

        if (layout.mode == ClickGuiLayout.Mode.NARROW) drawPageTabs(layout);
        if (!layout.categoryViewport.isEmpty()) drawCategories(layout, mouseX, mouseY);
        if (!layout.moduleHeader.isEmpty()) drawModules(layout, mouseX, mouseY);
        if (!layout.settingsPanel.isEmpty()) drawSettings(layout, mouseX, mouseY);
        if (profilesOpen) drawProfileDialog(layout, mouseX, mouseY);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawPageTabs(ClickGuiLayout layout) {
        ClickGuiLayout.NarrowPage[] pages = ClickGuiLayout.NarrowPage.values();
        String[] labels = {"CATEGORIES", "MODULES", "SETTINGS"};
        for (int i = 0; i < layout.pageTabRows.size(); i++) {
            ClickGuiLayout.Rect rect = layout.pageTabRows.get(i);
            boolean active = pages[i] == narrowPage;
            DrawUtil.roundedRect(rect.x, rect.y, rect.width, rect.height, 5,
                    active ? 0xFF332126 : SURFACE);
            fontRendererObj.drawString(labels[i], rect.x + 7, rect.y + 8,
                    active ? RED : MUTED);
        }
    }

    private void drawCategories(ClickGuiLayout layout, int mouseX, int mouseY) {
        List<ModuleCategory> categories = java.util.Arrays.asList(ModuleCategory.values());
        drawScissored(layout.categoryViewport, new Runnable() {
            @Override public void run() {
                for (int i = 0; i < layout.categoryRows.size(); i++) {
                    int categoryIndex = categoryScroll + i;
                    if (categoryIndex >= categories.size()) break;
                    ClickGuiLayout.Rect row = layout.categoryRows.get(i);
                    ModuleCategory category = categories.get(categoryIndex);
                    boolean active = category == selected;
                    boolean hovered = row.contains(mouseX, mouseY);
                    if (active || hovered) {
                        DrawUtil.roundedRect(row.x, row.y + 2, row.width, row.height - 4, 5,
                                active ? 0xFF352126 : SURFACE_HOVER);
                    }
                    if (active) Gui.drawRect(row.x, row.y + 7, row.x + 2, row.bottom() - 7, RED);
                    fontRendererObj.drawString(category.getDisplayName(),
                            row.x + 10, row.y + 10, active ? TEXT : MUTED);
                }
            }
        });
    }

    private void drawModules(final ClickGuiLayout layout, int mouseX, int mouseY) {
        fontRendererObj.drawString(selected.getDisplayName(), layout.moduleHeader.x,
                layout.moduleHeader.y + 8, TEXT);
        if (!layout.search.isEmpty()) {
            DrawUtil.roundedRect(layout.search.x, layout.search.y, layout.search.width,
                    layout.search.height, 5, searchFocused ? 0xFF302126 : SURFACE);
            String prompt = searchText.isEmpty() ? "SEARCH MODULES" : searchText;
            fontRendererObj.drawString(prompt, layout.search.x + 7, layout.search.y + 8,
                    searchText.isEmpty() ? MUTED : TEXT);
        }

        final List<ClientModule> modules = getFilteredModules();
        drawScissored(layout.moduleViewport, new Runnable() {
            @Override public void run() {
                for (int i = 0; i < layout.moduleRows.size(); i++) {
                    int index = moduleScroll + i;
                    if (index >= modules.size()) break;
                    ClientModule module = modules.get(index);
                    ClickGuiLayout.Rect row = layout.moduleRows.get(i);
                    boolean hovered = row.contains(mouseX, mouseY);
                    Float amount = hoverAmount.get(module);
                    float current = amount == null ? 0.0F : amount;
                    current += ((hovered ? 1.0F : 0.0F) - current) * 0.24F;
                    hoverAmount.put(module, current);
                    int base = module == selectedModule ? 0xFF342126
                            : module.isEnabled() ? 0xFF24272D : SURFACE;
                    int hover = blend(base, SURFACE_HOVER, current);
                    DrawUtil.roundedRect(row.x, row.y + 2, row.width, row.height - 4, 5, hover);
                    if (module.isEnabled()) {
                        DrawUtil.roundedRect(row.x + 5, row.y + 8, 3,
                                Math.max(1, row.height - 16), 2, RED);
                    }
                    fontRendererObj.drawString(module.getName(), row.x + 14,
                            row.y + (row.height - fontRendererObj.FONT_HEIGHT) / 2,
                            module.isEnabled() ? TEXT : 0xFFD0D1D6);
                    String source = module.getSource().name();
                    int sourceWidth = fontRendererObj.getStringWidth(source) + 10;
                    int sourceX = row.right() - 40 - sourceWidth;
                    DrawUtil.roundedRect(sourceX, row.y + 7, sourceWidth, 16, 4, 0xFF30333A);
                    fontRendererObj.drawString(source, sourceX + 5, row.y + 11, MUTED);
                    int statusColor = module.isEnabled() ? RED : MUTED;
                    fontRendererObj.drawString(module.isEnabled() ? "ON" : "OFF",
                            row.right() - 31, row.y + (row.height - fontRendererObj.FONT_HEIGHT) / 2,
                            statusColor);
                }
                if (modules.isEmpty()) {
                    fontRendererObj.drawString("No modules found", layout.moduleViewport.x + 6,
                            layout.moduleViewport.y + 10, MUTED);
                }
            }
        });

        if (layout.mode == ClickGuiLayout.Mode.MEDIUM) {
            DrawUtil.roundedRect(layout.settingsToggle.x, layout.settingsToggle.y,
                    layout.settingsToggle.width, layout.settingsToggle.height, 5,
                    settingsOpen ? 0xFF352126 : SURFACE);
            fontRendererObj.drawString(settingsOpen ? "CLOSE PANEL" : "SETTINGS",
                    layout.settingsToggle.x + 6, layout.settingsToggle.y + 8,
                    settingsOpen ? RED : TEXT);
        }
    }

    private void drawSettings(final ClickGuiLayout layout, int mouseX, int mouseY) {
        ClickGuiLayout.Rect panel = layout.settingsPanel;
        DrawUtil.roundedRect(panel.x, panel.y, panel.width, panel.height, 7, SURFACE);
        fontRendererObj.drawString("SETTINGS", panel.x + 12, panel.y + 12, RED);
        if (layout.mode == ClickGuiLayout.Mode.MEDIUM && !layout.closeSettings.isEmpty()) {
            DrawUtil.roundedRect(layout.closeSettings.x, layout.closeSettings.y,
                    layout.closeSettings.width, layout.closeSettings.height, 4,
                    rowColor(layout.closeSettings.contains(mouseX, mouseY)));
            fontRendererObj.drawString("x", layout.closeSettings.x + 7,
                    layout.closeSettings.y + 6, TEXT);
        }

        if (selectedModule == null && layout.mode != ClickGuiLayout.Mode.NARROW) {
            fontRendererObj.drawString("Choose a module to view its settings.",
                    panel.x + 12, panel.y + 63, MUTED);
        }
        String guiKey = capturingGuiKey ? "PRESS A KEY..."
                : Keyboard.getKeyName(ClientCore.get().getKeybindManager().getClickGuiKey());
        drawKeyRow(layout.guiKey, "GUI KEY", guiKey, capturingGuiKey, mouseX, mouseY);
        if (selectedModule != null) {
            String moduleKey = capturingModuleKey ? "PRESS A KEY..." : keyName(selectedModule.getKeyCode());
            drawKeyRow(layout.moduleKey, "MODULE KEY", moduleKey, capturingModuleKey, mouseX, mouseY);
            fontRendererObj.drawString(selectedModule.getName() + "  [" + selectedModule.getSource().name() + "]",
                    panel.x + 12, layout.settingsViewport.y - 18, TEXT);
            drawSettingRows(layout, mouseX, mouseY);
        } else if (layout.mode == ClickGuiLayout.Mode.NARROW) {
            fontRendererObj.drawString("Choose a module first.",
                    panel.x + 5, layout.settingsViewport.y, MUTED);
        }
    }

    private void drawKeyRow(ClickGuiLayout.Rect bounds, String label, String value,
                            boolean capturing, int mouseX, int mouseY) {
        if (bounds.isEmpty()) return;
        DrawUtil.roundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 5,
                rowColor(bounds.contains(mouseX, mouseY)));
        fontRendererObj.drawString(label, bounds.x + 8, bounds.y + 9, MUTED);
        int valueX = Math.max(bounds.x + 8,
                bounds.right() - fontRendererObj.getStringWidth(value) - 9);
        fontRendererObj.drawString(value, valueX, bounds.y + 9,
                capturing ? RED : TEXT);
    }

    private void drawSettingRows(final ClickGuiLayout layout, int mouseX, int mouseY) {
        final List<Setting<?>> settings = selectedModule.getSettings();
        drawScissored(layout.settingsViewport, new Runnable() {
            @Override public void run() {
                for (int i = 0; i < layout.settingRows.size(); i++) {
                    int settingIndex = settingsScroll + i;
                    if (settingIndex >= settings.size()) break;
                    Setting<?> setting = settings.get(settingIndex);
                    ClickGuiLayout.SettingRow geometry = layout.settingRows.get(i);
                    boolean hovered = geometry.row.contains(mouseX, mouseY);
                    if (hovered) {
                        DrawUtil.roundedRect(geometry.row.x, geometry.row.y + 1,
                                geometry.row.width, geometry.row.height - 2, 4, SURFACE_HOVER);
                    }
                    fontRendererObj.drawString(setting.getName(), geometry.row.x + 5,
                            geometry.row.y + 2, TEXT);
                    if (setting instanceof NumberSetting) {
                        NumberSetting number = (NumberSetting) setting;
                        DrawUtil.roundedRect(geometry.decrement.x, geometry.decrement.y,
                                geometry.decrement.width, geometry.decrement.height, 4, 0xFF352126);
                        DrawUtil.roundedRect(geometry.increment.x, geometry.increment.y,
                                geometry.increment.width, geometry.increment.height, 4, 0xFF352126);
                        fontRendererObj.drawString("-", geometry.decrement.x + 8,
                                geometry.decrement.y + 6, TEXT);
                        String value = String.valueOf(number.getValue());
                        int valueX = geometry.value.x
                                + Math.max(0, (geometry.value.width - fontRendererObj.getStringWidth(value)) / 2);
                        fontRendererObj.drawString(value, valueX, geometry.value.y + 6, GREEN);
                        fontRendererObj.drawString("+", geometry.increment.x + 7,
                                geometry.increment.y + 6, TEXT);
                    } else {
                        String value = setting.getValue() == null ? "?" : setting.getValue().toString();
                        int valueX = Math.max(geometry.row.x + 5,
                                geometry.row.right() - fontRendererObj.getStringWidth(value) - 6);
                        fontRendererObj.drawString(value, valueX, geometry.row.y + 18,
                                setting instanceof StringSetting ? GREEN : RED);
                    }
                }
            }
        });
    }

    private void drawProfileDialog(final ClickGuiLayout layout, int mouseX, int mouseY) {
        ClickGuiLayout.Rect panel = layout.profilePanel;
        Gui.drawRect(0, 0, width, height, 0x99000000);
        DrawUtil.roundedRect(panel.x, panel.y, panel.width, panel.height, 8, 0xFF181A20);
        fontRendererObj.drawString("CONFIGURATION PROFILES", panel.x + 14, panel.y + 12, TEXT);
        fontRendererObj.drawString("Active: " + ClientCore.get().getConfigManager().getActiveProfile(),
                panel.x + 14, panel.y + 27, MUTED);
        DrawUtil.roundedRect(layout.profileClose.x, layout.profileClose.y,
                layout.profileClose.width, layout.profileClose.height, 4,
                rowColor(layout.profileClose.contains(mouseX, mouseY)));
        fontRendererObj.drawString("x", layout.profileClose.x + 7, layout.profileClose.y + 6, TEXT);
        DrawUtil.roundedRect(layout.profileName.x, layout.profileName.y,
                layout.profileName.width, layout.profileName.height, 4,
                profileNameFocused ? 0xFF302126 : SURFACE);
        String name = profileNameText.isEmpty() ? "profile name" : profileNameText;
        fontRendererObj.drawString(name, layout.profileName.x + 7, layout.profileName.y + 8,
                profileNameText.isEmpty() ? MUTED : TEXT);

        final List<String> profiles = profileNames;
        drawScissored(layout.profileViewport, new Runnable() {
            @Override public void run() {
                for (int i = 0; i < layout.profileRows.size(); i++) {
                    int index = profileScroll + i;
                    if (index >= profiles.size()) break;
                    String profile = profiles.get(index);
                    ClickGuiLayout.Rect row = layout.profileRows.get(i);
                    boolean active = profile.equals(selectedProfile);
                    DrawUtil.roundedRect(row.x, row.y + 1, row.width, row.height - 2, 4,
                            active ? 0xFF352126 : rowColor(row.contains(mouseX, mouseY)));
                    fontRendererObj.drawString(profile, row.x + 8, row.y + 8,
                            active ? RED : TEXT);
                    if (profile.equals(ClientCore.get().getConfigManager().getActiveProfile())) {
                        fontRendererObj.drawString("ACTIVE", row.right() - 48, row.y + 8, MUTED);
                    }
                }
            }
        });
        drawProfileAction(layout.profileLoad, "LOAD", mouseX, mouseY);
        drawProfileAction(layout.profileSave, "SAVE", mouseX, mouseY);
        drawProfileAction(layout.profileCreate, "CREATE", mouseX, mouseY);
        drawProfileAction(layout.profileRename, "RENAME", mouseX, mouseY);
        drawProfileAction(layout.profileDelete, "DELETE", mouseX, mouseY);
    }

    private void drawProfileAction(ClickGuiLayout.Rect bounds, String label, int mouseX, int mouseY) {
        DrawUtil.roundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 4,
                rowColor(bounds.contains(mouseX, mouseY)));
        fontRendererObj.drawString(label, bounds.x + 6, bounds.y + 8, TEXT);
    }

    private void drawScissored(ClickGuiLayout.Rect rect, Runnable draw) {
        if (rect.isEmpty()) return;
        ScaledResolution resolution = new ScaledResolution(mc);
        int factor = resolution.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(rect.x * factor, (height - rect.bottom()) * factor,
                rect.width * factor, rect.height * factor);
        try {
            draw.run();
        } finally {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }

    private int rowColor(boolean hovered) {
        return hovered ? SURFACE_HOVER : SURFACE;
    }

    private static int blend(int from, int to, float amount) {
        float t = Math.max(0.0F, Math.min(1.0F, amount));
        int a = (int) (((from >>> 24) & 255) * (1.0F - t) + ((to >>> 24) & 255) * t);
        int r = (int) (((from >>> 16) & 255) * (1.0F - t) + ((to >>> 16) & 255) * t);
        int g = (int) (((from >>> 8) & 255) * (1.0F - t) + ((to >>> 8) & 255) * t);
        int b = (int) ((from & 255) * (1.0F - t) + (to & 255) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private List<ClientModule> getFilteredModules() {
        List<ClientModule> all = ClientCore.get().getModuleManager().getModules(selected);
        if (searchText.isEmpty()) return all;
        List<ClientModule> filtered = new ArrayList<ClientModule>();
        String query = searchText.toLowerCase(java.util.Locale.ROOT);
        for (ClientModule module : all) {
            if (module.getName().toLowerCase(java.util.Locale.ROOT).contains(query)) filtered.add(module);
        }
        return filtered;
    }

    private String keyName(int keyCode) {
        return keyCode == 0 ? "NONE" : Keyboard.getKeyName(keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (capturingGuiKey || capturingModuleKey) {
            int keyCode = com.steroidsv2.client.core.KeybindManager.mouseButtonKeyCode(mouseButton);
            if (capturingGuiKey) {
                ClientCore.get().setGuiKey(keyCode);
                capturingGuiKey = false;
            } else {
                if (selectedModule != null) {
                    ClientCore.get().getKeybindManager().setModuleKey(selectedModule, keyCode);
                    ClientCore.get().saveConfig();
                }
                capturingModuleKey = false;
            }
            return;
        }
        if (mouseButton != 0 && mouseButton != 1) return;
        ClickGuiLayout layout = layout();

        if (profilesOpen) {
            handleProfileClick(layout, mouseX, mouseY, mouseButton);
            return;
        }
        if (mouseButton == 0 && layout.profileButton.contains(mouseX, mouseY)) {
            profilesOpen = true;
            profileNameFocused = false;
            refreshProfiles();
            selectedProfile = ClientCore.get().getConfigManager().getActiveProfile();
            profileNameText = "";
            return;
        }
        if (layout.mode == ClickGuiLayout.Mode.NARROW && mouseButton == 0) {
            for (int i = 0; i < layout.pageTabRows.size(); i++) {
                if (layout.pageTabRows.get(i).contains(mouseX, mouseY)) {
                    narrowPage = ClickGuiLayout.NarrowPage.values()[i];
                    searchFocused = false;
                    capturingGuiKey = false;
                    capturingModuleKey = false;
                    return;
                }
            }
        }
        if (mouseButton == 0 && layout.settingsToggle.contains(mouseX, mouseY)) {
            settingsOpen = !settingsOpen;
            capturingGuiKey = false;
            capturingModuleKey = false;
            return;
        }
        if (mouseButton == 0 && layout.closeSettings.contains(mouseX, mouseY)) {
            settingsOpen = false;
            return;
        }
        if (mouseButton == 0 && layout.search.contains(mouseX, mouseY)) {
            searchFocused = true;
            capturingGuiKey = false;
            capturingModuleKey = false;
            return;
        }
        if (searchFocused) searchFocused = false;
        if (editingStringSetting != null) editingStringSetting = null;

        if (mouseButton == 0 && layout.guiKey.contains(mouseX, mouseY)) {
            capturingGuiKey = true;
            capturingModuleKey = false;
            return;
        }
        if (mouseButton == 0 && selectedModule != null && layout.moduleKey.contains(mouseX, mouseY)) {
            capturingModuleKey = true;
            capturingGuiKey = false;
            return;
        }

        List<ModuleCategory> categories = java.util.Arrays.asList(ModuleCategory.values());
        for (int i = 0; i < layout.categoryRows.size(); i++) {
            if (layout.categoryRows.get(i).contains(mouseX, mouseY)) {
                int index = categoryScroll + i;
                if (index < categories.size()) {
                    selected = categories.get(index);
                    selectedModule = null;
                    moduleScroll = 0;
                    settingsScroll = 0;
                    settingsOpen = false;
                    if (layout.mode == ClickGuiLayout.Mode.NARROW) {
                        narrowPage = ClickGuiLayout.NarrowPage.MODULES;
                    }
                }
                return;
            }
        }

        List<ClientModule> modules = getFilteredModules();
        for (int i = 0; i < layout.moduleRows.size(); i++) {
            if (!layout.moduleRows.get(i).contains(mouseX, mouseY)) continue;
            int index = moduleScroll + i;
            if (index >= modules.size()) return;
            ClientModule module = modules.get(index);
            if (mouseButton == 1) {
                selectedModule = module;
                settingsScroll = 0;
                capturingModuleKey = false;
                capturingGuiKey = false;
                if (layout.mode == ClickGuiLayout.Mode.MEDIUM) settingsOpen = true;
                if (layout.mode == ClickGuiLayout.Mode.NARROW) narrowPage = ClickGuiLayout.NarrowPage.SETTINGS;
            } else {
                module.toggle();
                ClientCore.get().saveConfig();
            }
            return;
        }

        if (mouseButton == 0 && selectedModule != null) {
            List<Setting<?>> settings = selectedModule.getSettings();
            for (int i = 0; i < layout.settingRows.size(); i++) {
                ClickGuiLayout.SettingRow row = layout.settingRows.get(i);
                if (!row.row.contains(mouseX, mouseY)) continue;
                int index = settingsScroll + i;
                if (index >= settings.size()) return;
                Setting<?> setting = settings.get(index);
                if (setting instanceof StringSetting) {
                    editingStringSetting = (StringSetting) setting;
                    capturingGuiKey = false;
                    capturingModuleKey = false;
                    return;
                }
                boolean changed = false;
                if (setting instanceof BooleanSetting) {
                    BooleanSetting value = (BooleanSetting) setting;
                    value.setValue(!value.getValue());
                    changed = true;
                } else if (setting instanceof ModeSetting) {
                    ModeSetting mode = (ModeSetting) setting;
                    List<String> modes = mode.getModes();
                    if (!modes.isEmpty()) {
                        int modeIndex = modes.indexOf(mode.getValue());
                        mode.setValue(modes.get((modeIndex + 1) % modes.size()));
                        changed = true;
                    }
                } else if (setting instanceof NumberSetting) {
                    NumberSetting number = (NumberSetting) setting;
                    if (row.decrement.contains(mouseX, mouseY)) {
                        number.setValue(number.getValue() - number.getStep());
                        changed = true;
                    } else if (row.increment.contains(mouseX, mouseY)) {
                        number.setValue(number.getValue() + number.getStep());
                        changed = true;
                    }
                }
                if (changed) selectedModule.onSettingChanged(setting);
                ClientCore.get().saveConfig();
                return;
            }
        }
    }

    private void refreshProfiles() {
        profileNames = ClientCore.get().getConfigManager().getProfiles();
    }

    private void handleProfileClick(ClickGuiLayout layout, int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) return;
        if (layout.profileClose.contains(mouseX, mouseY)) {
            profilesOpen = false;
            profileNameFocused = false;
            return;
        }
        if (layout.profileName.contains(mouseX, mouseY)) {
            profileNameFocused = true;
            return;
        }
        if (layout.profileViewport.contains(mouseX, mouseY)) {
            List<String> profiles = ClientCore.get().getConfigManager().getProfiles();
            for (int i = 0; i < layout.profileRows.size(); i++) {
                if (!layout.profileRows.get(i).contains(mouseX, mouseY)) continue;
                int index = profileScroll + i;
                if (index < profiles.size()) {
                    selectedProfile = profiles.get(index);
                    profileNameText = selectedProfile;
                    profileNameFocused = false;
                }
                return;
            }
            return;
        }
        profileNameFocused = false;
        com.steroidsv2.client.config.ConfigManager manager = ClientCore.get().getConfigManager();
        if (layout.profileLoad.contains(mouseX, mouseY)) {
            ClientCore.get().loadProfile(selectedProfile);
            selectedProfile = manager.getActiveProfile();
            profileNameText = selectedProfile;
        } else if (layout.profileSave.contains(mouseX, mouseY)) {
            if (manager.saveProfile(profileNameText)) selectedProfile = manager.getActiveProfile();
        } else if (layout.profileCreate.contains(mouseX, mouseY)) {
            if (manager.createProfile(profileNameText)) selectedProfile = manager.getActiveProfile();
        } else if (layout.profileRename.contains(mouseX, mouseY)) {
            if (manager.renameProfile(selectedProfile, profileNameText)) selectedProfile = profileNameText;
        } else if (layout.profileDelete.contains(mouseX, mouseY)) {
            if (manager.deleteProfile(selectedProfile)) {
                selectedProfile = manager.getActiveProfile();
                profileNameText = selectedProfile;
            }
        }
        refreshProfiles();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int mouseX = Mouse.getX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getY() * height / mc.displayHeight - 1;
        ClickGuiLayout layout = layout();
        int direction = wheel > 0 ? -1 : 1;
        if (profilesOpen && layout.profileViewport.contains(mouseX, mouseY)) {
            profileScroll += direction * 2;
        } else if (layout.settingsViewport.contains(mouseX, mouseY) && selectedModule != null) {
            settingsScroll += direction;
        } else if (layout.categoryViewport.contains(mouseX, mouseY)) {
            categoryScroll += direction * 3;
        } else if (layout.moduleViewport.contains(mouseX, mouseY)) {
            moduleScroll += direction * 3;
        }
        layout();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (profilesOpen && profileNameFocused) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                profileNameFocused = false;
            } else if (keyCode == Keyboard.KEY_BACK) {
                if (!profileNameText.isEmpty()) profileNameText = profileNameText.substring(0, profileNameText.length() - 1);
            } else if (profileNameText.length() < 24 && isProfileCharacter(typedChar)) {
                profileNameText += typedChar;
            }
            return;
        }
        if (profilesOpen && keyCode == Keyboard.KEY_ESCAPE) {
            profilesOpen = false;
            return;
        }
        if (editingStringSetting != null) {
            String value = editingStringSetting.getValue() == null ? "" : editingStringSetting.getValue();
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                editingStringSetting = null;
                ClientCore.get().saveConfig();
            } else if (keyCode == Keyboard.KEY_BACK) {
                if (!value.isEmpty()) {
                    editingStringSetting.setValue(value.substring(0, value.length() - 1));
                    if (selectedModule != null) selectedModule.onSettingChanged(editingStringSetting);
                }
                ClientCore.get().saveConfig();
            } else if (!Character.isISOControl(typedChar) && value.length() < 128) {
                editingStringSetting.setValue(value + typedChar);
                if (selectedModule != null) selectedModule.onSettingChanged(editingStringSetting);
                ClientCore.get().saveConfig();
            }
            return;
        }
        if (searchFocused) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                searchFocused = false;
            } else if (keyCode == Keyboard.KEY_BACK) {
                if (!searchText.isEmpty()) searchText = searchText.substring(0, searchText.length() - 1);
                moduleScroll = 0;
            } else if (!Character.isISOControl(typedChar) && searchText.length() < 32) {
                searchText += typedChar;
                moduleScroll = 0;
            }
            return;
        }
        if (capturingGuiKey) {
            if (keyCode != Keyboard.KEY_ESCAPE) ClientCore.get().setGuiKey(keyCode);
            capturingGuiKey = false;
            return;
        }
        if (capturingModuleKey) {
            if (selectedModule != null && keyCode != Keyboard.KEY_ESCAPE) {
                ClientCore.get().getKeybindManager().setModuleKey(selectedModule, keyCode);
                ClientCore.get().saveConfig();
            }
            capturingModuleKey = false;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
            ClientCore.get().saveConfig();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private boolean isProfileCharacter(char value) {
        return value >= 'a' && value <= 'z' || value >= 'A' && value <= 'Z'
                || value >= '0' && value <= '9' || value == '_' || value == '-';
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
