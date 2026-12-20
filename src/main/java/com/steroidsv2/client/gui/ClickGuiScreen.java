package com.steroidsv2.client.gui;

import com.steroidsv2.client.core.ClientCore;
import com.steroidsv2.client.module.ClientModule;
import com.steroidsv2.client.module.ModuleCategory;
import com.steroidsv2.client.util.DrawUtil;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.util.List;

/** Red-accent module catalogue GUI. Toggle state is shown for each registered module. */
public final class ClickGuiScreen extends GuiScreen {
    private static final int RED = 0xFFE34242;
    private static final int PANEL = 0xF21B1B22;
    private static final int PANEL_LIGHT = 0xFF292932;
    private ModuleCategory selected = ModuleCategory.COMBAT;
    private int panelX, panelY, panelWidth, panelHeight;
    private int scroll;

    @Override public void initGui() {
        panelWidth = Math.min(650, width - 24);
        panelHeight = Math.min(390, height - 24);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        scroll = 0;
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        DrawUtil.roundedRect(panelX, panelY, panelWidth, panelHeight, 10, PANEL);
        DrawUtil.roundedRect(panelX, panelY, panelWidth, 36, 10, PANEL_LIGHT);
        fontRendererObj.drawString("SteroidsV2", panelX + 14, panelY + 13, 0xFFFFFFFF);
