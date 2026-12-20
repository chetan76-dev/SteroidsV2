package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;
import java.util.concurrent.ThreadLocalRandom;

public final class AugustusAutoClickerModule extends ClientModule {
    private final NumberSetting minimumCps = addSetting(
            new NumberSetting("Minimum CPS", 10.0, 1.0, 20.0, 0.5));
    private final NumberSetting maximumCps = addSetting(
            new NumberSetting("Maximum CPS", 14.0, 1.0, 25.0, 0.5));
    private final BooleanSetting randomize = addSetting(
            new BooleanSetting("Randomize CPS", true));
    private final BooleanSetting onlyOnTarget = addSetting(
            new BooleanSetting("Only on target", true));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Require sword or axe", false));
    private final BooleanSetting allowBlockBreak = addSetting(
            new BooleanSetting("Allow block breaking", false));
    private long nextClickNanos;

    public AugustusAutoClickerModule(ModuleSource source) {
        super("AutoClicker", "Augustus-style randomized click scheduler.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { nextClickNanos = 0L; }
    @Override public void onDisable() { nextClickNanos = 0L; }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            nextClickNanos = 0L;
            return;
        }
        int key = mc.gameSettings.keyBindAttack.getKeyCode();
        int mouse = key == -99 ? 1 : 0;
        if (!Mouse.isButtonDown(mouse)) {
            nextClickNanos = 0L;
            return;
        }
        if (!allowBlockBreak.getValue() && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) return;
        if (onlyOnTarget.getValue() && (mc.objectMouseOver == null
                || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                || !(mc.objectMouseOver.entityHit instanceof EntityLivingBase))) return;
        if (requireWeapon.getValue()) {
            ItemStack stack = mc.thePlayer.getHeldItem();
            if (stack == null || !(stack.getItem() instanceof ItemSword)
                    && !(stack.getItem() instanceof ItemAxe)) return;
        }
        long now = System.nanoTime();
        if (now < nextClickNanos) return;
        KeyBinding.onTick(key);
        double low = Math.min(minimumCps.getValue(), maximumCps.getValue());
        double high = Math.max(minimumCps.getValue(), maximumCps.getValue());
        double cps = randomize.getValue()
                ? ThreadLocalRandom.current().nextDouble(low, Math.max(low + 0.01D, high))
                : low;
        nextClickNanos = now + (long) (1_000_000_000.0D / Math.max(1.0D, cps));
    }
}
