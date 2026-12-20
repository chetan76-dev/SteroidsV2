
package com.steroidsv2.client.gui;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleBindType;
import com.steroidsv2.client.module.ModuleCategory;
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

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int scroll;

    @Override
    public void initGui() {
        panelWidth = Math.min(650, width - 24);
        panelHeight = Math.min(390, height - 24);

        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;

        scroll = 0;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        DrawUtil.roundedRect(
                panelX, panelY, panelWidth, panelHeight, 10, PANEL
        );

        DrawUtil.roundedRect(
                panelX, panelY, panelWidth, 36, 10, PANEL_LIGHT
        );

        fontRendererObj.drawString(
                "SteroidsV2",
                panelX + 14,
                panelY + 13,
                0xFFFFFFFF
        );

        fontRendererObj.drawString(
                "1.8.9  |  Right Shift / Esc to close",
                panelX + panelWidth - 205,
                panelY + 13,
                0xFFB8B8C2
        );

        drawCategories();
        drawModules();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawCategories() {
        int sideX = panelX + 14;
        int sideY = panelY + 52;

        for (ModuleCategory category : ModuleCategory.values()) {
            int color = category == selected
                    ? RED
                    : 0xFFB8B8C2;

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
                "Click a row to activate or toggle",
                listX + 125,
                panelY + 49,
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
                    panelWidth - 165,
                    24,
                    5,
                    module.isActionModule()
                            ? 0xFF302B3A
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
                    listX + 112,
                    y + 4,
                    0xFFB8B8C2
            );

            String state = module.isActionModule()
                    ? "ACTION"
                    : module.isEnabled() ? "ON" : "OFF";

            int stateColor = module.isActionModule()
                    ? RED
                    : module.isEnabled()
                    ? 0xFF65D98A
                    : 0xFF888892;

            fontRendererObj.drawString(
                    state,
                    panelX + panelWidth - 75,
                    y + 4,
                    stateColor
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

        if (maxScroll > 0) {
            fontRendererObj.drawString(
                    "Scroll to browse (" + (scroll + 1)
                            + "-" + end + "/" + entries.size() + ")",
                    listX,
                    panelY + panelHeight - 12,
                    0xFF888892
            );
        }
    }

    @Override
    protected void mouseClicked(
            int mouseX,
            int mouseY,
            int mouseButton
    ) throws IOException {

        super.mouseClicked(mouseX, mouseY, mouseButton);

        if (mouseButton != 0) {
            return;
        }

        int sideX = panelX + 8;
        int sideY = panelY + 48;

        for (ModuleCategory category : ModuleCategory.values()) {
            if (mouseX >= sideX
                    && mouseX <= sideX + 112
                    && mouseY >= sideY
                    && mouseY <= sideY + 24) {

                selected = category;
                scroll = 0;
                return;
            }

            sideY += 30;
        }

        int listX = panelX + 140;
        int listTop = panelY + 65;
        int listBottom = panelY + panelHeight - 18;

        if (mouseX < listX - 5
                || mouseX > panelX + panelWidth - 20
                || mouseY < listTop
                || mouseY >= listBottom) {
            return;
        }

        List<ClientModule> entries =
                ClientCore.get().getModuleManager().getModules(selected);

        int visible = Math.max(1, (listBottom - listTop) / 29);
        int maxScroll = Math.max(0, entries.size() - visible);

        scroll = Math.max(0, Math.min(scroll, maxScroll));

        int index = scroll + (mouseY - listTop) / 29;

        if (index < 0 || index >= entries.size()) {
            return;
        }

        ClientModule module = entries.get(index);

        if (module.getBindType() == ModuleBindType.ACTION) {
            module.onAction();
        } else {
            module.toggle();
        }

        ClientCore.get().saveConfig();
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

        if (keyCode == Keyboard.KEY_ESCAPE
                || keyCode == Keyboard.KEY_RSHIFT) {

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
