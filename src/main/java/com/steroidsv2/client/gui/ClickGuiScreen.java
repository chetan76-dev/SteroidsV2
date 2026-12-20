
package com.steroidsv2.client.gui;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleCategory;
import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.Setting;
import com.steroidsv2.client.util.DrawUtil;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.List;

public final class ClickGuiScreen extends GuiScreen {
    private static final int RED = 0xFFE34242;
    private static final int PANEL = 0xF21B1B22;
    private static final int PANEL_LIGHT = 0xFF292932;

    private ModuleCategory selected = ModuleCategory.COMBAT;
    private ClientModule selectedModule;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int scroll;

    private boolean capturingGuiKey;
    private boolean capturingModuleKey;

    @Override
    public void initGui() {
        panelWidth = Math.min(700, width - 24);
        panelHeight = Math.min(410, height - 24);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        scroll = 0;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        DrawUtil.roundedRect(panelX, panelY, panelWidth, panelHeight, 10, PANEL);
        DrawUtil.roundedRect(panelX, panelY, panelWidth, 36, 10, PANEL_LIGHT);

        fontRendererObj.drawString(
                "SteroidsV2",
                panelX + 14,
                panelY + 13,
                0xFFFFFFFF
        );

        fontRendererObj.drawString(
                "1.8.9  |  ESC to close",
                panelX + panelWidth - 150,
                panelY + 13,
                0xFFB8B8C2
        );

        drawCategories();
        drawModules();
        drawSettings();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawCategories() {
        int sideX = panelX + 14;
        int sideY = panelY + 52;

        for (ModuleCategory category : ModuleCategory.values()) {
            int color = category == selected ? RED : 0xFFB8B8C2;

            if (category == selected) {
                DrawUtil.roundedRect(
                        sideX - 5,
                        sideY - 5,
                        112,
                        23,
                        5,
                        0x553F2222
                );
            }

            fontRendererObj.drawString(
                    category.getDisplayName(),
                    sideX,
                    sideY + 3,
                    color
            );

            sideY += 30;
        }
    }

    private void drawModules() {
        int listX = panelX + 145;
        int listTop = panelY + 65;
        int listBottom = panelY + panelHeight - 18;

        fontRendererObj.drawString(
                selected.getDisplayName() + " Modules",
                listX,
                panelY + 49,
                RED
        );

        fontRendererObj.drawString(
                "Left click: toggle | Right click: settings",
                listX,
                panelY + 61,
                0xFF9999A3
        );

        List<ClientModule> entries =
                ClientCore.get().getModuleManager().getModules(selected);

        int visible = Math.max(1, (listBottom - listTop) / 29);
        int maxScroll = Math.max(0, entries.size() - visible);

        scroll = Math.max(0, Math.min(scroll, maxScroll));

        int end = Math.min(entries.size(), scroll + visible);
        int y = listTop;

        for (int i = scroll; i < end; i++) {
            ClientModule module = entries.get(i);

            DrawUtil.roundedRect(
                    listX - 5,
                    y - 4,
                    270,
                    24,
                    5,
                    module == selectedModule
                            ? 0xFF493039
                            : module.isEnabled()
                            ? 0xFF3A292D
                            : 0xFF25252D
            );

            fontRendererObj.drawString(
                    module.getName(),
                    listX + 4,
                    y + 4,
                    0xFFFFFFFF
            );

            fontRendererObj.drawString(
                    "[" + module.getSource().name() + "]",
                    listX + 145,
                    y + 4,
                    0xFFB8B8C2
            );

            fontRendererObj.drawString(
                    module.isEnabled() ? "ON" : "OFF",
                    listX + 225,
                    y + 4,
                    module.isEnabled() ? 0xFF65D98A : 0xFF888892
            );

            y += 29;
        }

        if (entries.isEmpty()) {
            fontRendererObj.drawString(
                    "No entries",
                    listX,
                    listTop + 4,
                    0xFF888892
            );
        }
    }

    private void drawSettings() {
        int settingsX = panelX + 435;
        int settingsWidth = panelWidth - 455;

        DrawUtil.roundedRect(
                settingsX - 10,
                panelY + 43,
                settingsWidth,
                panelHeight - 58,
                7,
                0xFF202027
        );

        fontRendererObj.drawString(
                "Settings",
                settingsX,
                panelY + 49,
                RED
        );

        String guiKey = capturingGuiKey
                ? "Press a key..."
                : Keyboard.getKeyName(
                        ClientCore.get().getKeybindManager().getClickGuiKey()
                );

        fontRendererObj.drawString(
                "GUI key: " + guiKey,
                settingsX,
                panelY + 70,
                capturingGuiKey ? RED : 0xFFFFFFFF
        );

        if (selectedModule == null) {
            fontRendererObj.drawString(
                    "Right-click a module",
                    settingsX,
                    panelY + 112,
                    0xFFB8B8C2
            );
            fontRendererObj.drawString(
                    "to view its settings.",
                    settingsX,
                    panelY + 125,
                    0xFFB8B8C2
            );
            return;
        }

        fontRendererObj.drawString(
                selectedModule.getName(),
                settingsX,
                panelY + 94,
                0xFFFFFFFF
        );

        String bindText = capturingModuleKey
                ? "Bind: Press a key..."
                : "Bind: " + keyName(selectedModule.getKeyCode());

        fontRendererObj.drawString(
                bindText,
                settingsX,
                panelY + 111,
                capturingModuleKey ? RED : 0xFF65D98A
        );

        List<Setting<?>> settings = selectedModule.getSettings();

        if (settings.isEmpty()) {
            fontRendererObj.drawString(
                    "No settings registered.",
                    settingsX,
                    panelY + 145,
                    0xFF888892
            );
            return;
        }

        int y = panelY + 139;

        for (Setting<?> setting : settings) {
            String value = setting.getValue() == null
                    ? "?"
                    : setting.getValue().toString();

            fontRendererObj.drawString(
                    setting.getName(),
                    settingsX,
                    y,
                    0xFFFFFFFF
            );

            fontRendererObj.drawString(
                    value,
                    settingsX,
                    y + 12,
                    0xFF65D98A
            );

            y += 32;

            if (y > panelY + panelHeight - 25) {
                break;
            }
        }

        fontRendererObj.drawString(
                "Click a setting to change it.",
                settingsX,
                panelY + panelHeight - 30,
                0xFF888892
        );
    }

    private String keyName(int keyCode) {
        if (keyCode == 0) {
            return "NONE";
        }

        return Keyboard.getKeyName(keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)
            throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        if (mouseButton != 0 && mouseButton != 1) {
            return;
        }

        if (mouseButton == 0
                && mouseX >= panelX + 435
                && mouseX <= panelX + panelWidth - 15
                && mouseY >= panelY + 63
                && mouseY <= panelY + 83) {
            capturingGuiKey = true;
            capturingModuleKey = false;
            return;
        }

        int sideX = panelX + 8;
        int sideY = panelY + 48;

        for (ModuleCategory category : ModuleCategory.values()) {
            if (mouseX >= sideX && mouseX <= sideX + 112
                    && mouseY >= sideY && mouseY <= sideY + 24) {
                selected = category;
                selectedModule = null;
                scroll = 0;
                return;
            }

            sideY += 30;
        }

        int listX = panelX + 140;
        int listTop = panelY + 65;
        int listBottom = panelY + panelHeight - 18;

        if (mouseX >= listX - 5
                && mouseX <= listX + 265
                && mouseY >= listTop
                && mouseY < listBottom) {

            List<ClientModule> entries =
                    ClientCore.get().getModuleManager().getModules(selected);

            int visible = Math.max(1, (listBottom - listTop) / 29);
            int maxScroll = Math.max(0, entries.size() - visible);

            scroll = Math.max(0, Math.min(scroll, maxScroll));

            int index = scroll + (mouseY - listTop) / 29;

            if (index >= 0 && index < entries.size()) {
                ClientModule module = entries.get(index);

                if (mouseButton == 1) {
                    selectedModule = module;
                    capturingModuleKey = false;
                    capturingGuiKey = false;
                } else {
                    module.toggle();
                    ClientCore.get().saveConfig();
                }
            }

            return;
        }

        if (mouseButton == 0 && selectedModule != null) {
            int settingsX = panelX + 435;

            if (mouseX >= settingsX - 10
                    && mouseX <= panelX + panelWidth - 15
                    && mouseY >= panelY + 104
                    && mouseY <= panelY + 128) {
                capturingModuleKey = true;
                capturingGuiKey = false;
                return;
            }

            int y = panelY + 139;

            for (Setting<?> setting : selectedModule.getSettings()) {
                if (mouseY >= y - 4 && mouseY < y + 27) {
                    changeSetting(setting, mouseX, settingsX);
                    ClientCore.get().saveConfig();
                    return;
                }

                y += 32;
            }
        }
    }

    private void changeSetting(
            Setting<?> setting,
            int mouseX,
            int settingsX
    ) {
        if (setting instanceof BooleanSetting) {
            BooleanSetting booleanSetting = (BooleanSetting) setting;
            booleanSetting.setValue(!booleanSetting.getValue());
            return;
        }

        if (setting instanceof ModeSetting) {
            ModeSetting modeSetting = (ModeSetting) setting;
            List<String> modes = modeSetting.getModes();

            int index = modes.indexOf(modeSetting.getValue());
            index = (index + 1) % modes.size();

            modeSetting.setValue(modes.get(index));
            return;
        }

        if (setting instanceof NumberSetting) {
            NumberSetting numberSetting = (NumberSetting) setting;

            double direction = mouseX < settingsX + 95 ? -1.0 : 1.0;

            numberSetting.setValue(
                    numberSetting.getValue()
                            + numberSetting.getStep() * direction
            );
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();

        if (wheel != 0) {
            List<ClientModule> entries =
                    ClientCore.get().getModuleManager().getModules(selected);

            int visible = Math.max(1, (panelHeight - 83) / 29);
            int maxScroll = Math.max(0, entries.size() - visible);

            scroll = Math.max(
                    0,
                    Math.min(maxScroll, scroll + (wheel > 0 ? -3 : 3))
            );
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode)
            throws IOException {

        if (capturingGuiKey) {
            if (keyCode != Keyboard.KEY_ESCAPE) {
                ClientCore.get().setGuiKey(keyCode);
            }

            capturingGuiKey = false;
            return;
        }

        if (capturingModuleKey) {
            if (selectedModule != null && keyCode != Keyboard.KEY_ESCAPE) {
                ClientCore.get().getKeybindManager()
                        .setModuleKey(selectedModule, keyCode);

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

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
