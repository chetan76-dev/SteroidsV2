package com.steroidsv2.client.util;

import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public final class DrawUtil {
    private DrawUtil() { }
    public static void roundedRect(int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(width / 2, height / 2)));
        if (r == 0) { Gui.drawRect(x, y, x + width, y + height, color); return; }
        Gui.drawRect(x + r, y, x + width - r, y + height, color);
        Gui.drawRect(x, y + r, x + width, y + height - r, color);
        circle(x + r, y + r, r, color);
        circle(x + width - r, y + r, r, color);
        circle(x + r, y + height - r, r, color);
        circle(x + width - r, y + height - r, r, color);
    }
    private static void circle(int cx, int cy, int radius, int color) {
        float a = (color >> 24 & 255) / 255.0F;
        float red = (color >> 16 & 255) / 255.0F;
        float green = (color >> 8 & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        GL11.glColor4f(red, green, blue, a);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(cx, cy);
        for (int i = 0; i <= 24; i++) {
            double angle = Math.PI * 2.0 * i / 24.0;
            GL11.glVertex2f((float)(cx + Math.cos(angle) * radius), (float)(cy + Math.sin(angle) * radius));
        }
        GL11.glEnd();
        GL11.glColor4f(1, 1, 1, 1);
    }
}
