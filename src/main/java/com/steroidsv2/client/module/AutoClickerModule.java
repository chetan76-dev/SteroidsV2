package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemStack;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

public final class AutoClickerModule extends ClientModule {
    private final NumberSetting minCps = addSetting(
            new NumberSetting("Min CPS", 8.0, 1.0, 20.0, 1.0));
    private final NumberSetting maxCps = addSetting(
            new NumberSetting("Max CPS", 12.0, 1.0, 20.0, 1.0));
    private final BooleanSetting weaponOnly = addSetting(
            new BooleanSetting("Weapon Only", false));
    private long nextClickNanos;

    public AutoClickerModule(ModuleSource source) {
        super("AutoClicker", "Automatically clicks while the attack button is held.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        nextClickNanos = 0L;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;
        if (!Mouse.isButtonDown(0)) return;

        if (weaponOnly.getValue()) {
            ItemStack held = mc.thePlayer.getHeldItem();
            if (held == null || !(held.getItem() instanceof ItemSword)) return;
        }

        long now = System.nanoTime();
        if (now < nextClickNanos) return;

        int low = (int) Math.round(Math.min(minCps.getValue(), maxCps.getValue()));
        int high = (int) Math.round(Math.max(minCps.getValue(), maxCps.getValue()));
        int cps = ThreadLocalRandom.current().nextInt(low, high + 1);
        nextClickNanos = now + 1000000000L / cps;
        KeyBinding.onTick(mc.gameSettings.keyBindAttack.getKeyCode());
    }
}