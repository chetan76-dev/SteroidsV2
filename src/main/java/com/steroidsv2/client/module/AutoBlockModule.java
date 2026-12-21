package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import org.lwjgl.input.Mouse;
import org.lwjgl.input.Keyboard;

import java.util.concurrent.ThreadLocalRandom;

/** Slinky-inspired sword blocking for the Forge 1.8.9 client. */
public final class AutoBlockModule extends ClientModule {
    private final NumberSetting maxHoldTime = addSetting(
            new NumberSetting("Maximum hold duration", 5.0, 1.0, 10.0, 1.0));
    private final NumberSetting lagChance = addSetting(
            new NumberSetting("Chance", 0.0, 0.0, 100.0, 1.0));
    private final NumberSetting lagDuration = addSetting(
            new NumberSetting("Maximum duration", 2.0, 1.0, 10.0, 1.0));
    private final NumberSetting maxHurtTime = addSetting(
            new NumberSetting("Maximum hurt time", 6.0, 1.0, 10.0, 1.0));
    private final BooleanSetting requireLeftMouse = addSetting(
            new BooleanSetting("Left mouse pressed", true));
    private final BooleanSetting requireRightMouse = addSetting(
            new BooleanSetting("Right mouse pressed", false));
    private final BooleanSetting requireDamage = addSetting(
            new BooleanSetting("Damaged", false));
    private final BooleanSetting fakeBlockAnimation = addSetting(
            new BooleanSetting("Fake block animation", false));
    private final BooleanSetting fakeAnimationRange = addSetting(
            new BooleanSetting("Only within range", false));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 3.1, 2.0, 6.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    private long blockStarted;
    private long pauseUntil;
    private boolean blocking;
    private boolean fakeBlockActive;

    public AutoBlockModule(ModuleSource source) {
        super("Auto Block", "Automatically blocks with a sword during combat.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onDisable() {
        releaseBlock();
        blocking = false;
        blockStarted = 0L;
        pauseUntil = 0L;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            releaseBlock();
            blocking = false;
            return;
        }

        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) {
            releaseBlock();
            blocking = false;
            return;
        }

        EntityPlayer target = mc.objectMouseOver != null
                && mc.objectMouseOver.entityHit instanceof EntityPlayer
                ? (EntityPlayer) mc.objectMouseOver.entityHit : null;
        boolean inRange = target != null && target != mc.thePlayer
                && target.isEntityAlive()
                && target.getHealth() > 0.0F
                && mc.thePlayer.getDistanceToEntity(target) <= range.getValue()
                && !TargetFilters.isFriend(target.getName())
                && !(TargetFilters.ignoreInvisible && target.isInvisible())
                && !(TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(target))
                && !(TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null))
                && (!visibleOnly.getValue() || mc.thePlayer.canEntityBeSeen(target));
        boolean conditions = (!requireLeftMouse.getValue() || Mouse.isButtonDown(0))
                && (!requireRightMouse.getValue() || Mouse.isButtonDown(1))
                && (!requireDamage.getValue()
                    || (mc.thePlayer.hurtTime > 0
                        && mc.thePlayer.hurtTime <= maxHurtTime.getValue()));

        long now = System.nanoTime();
        if (now < pauseUntil) {
            releaseBlock();
            blocking = false;
            return;
        }

        if (!conditions || !inRange) {
            releaseBlock();
            blocking = false;
            return;
        }

        if (!blocking) {
            blockStarted = now;
            blocking = true;
        }

        long heldMs = (now - blockStarted) / 1_000_000L;
        if (heldMs >= maxHoldTime.getValue() * 50.0) {
            if (ThreadLocalRandom.current().nextDouble(100.0) < lagChance.getValue()) {
                pauseUntil = now + (long) (lagDuration.getValue() * 50_000_000.0);
                releaseBlock();
                blocking = false;
                return;
            }
            blockStarted = now;
        }

        if (fakeBlockAnimation.getValue()
                && (!fakeAnimationRange.getValue() || inRange)) {
            mc.thePlayer.setItemInUse(held, 72000);
            fakeBlockActive = true;
            setUseKey(false);
        } else {
            releaseFakeAnimation();
            setUseKey(true);
        }
    }

    private void releaseBlock() {
        // Preserve the user's real use-item input when Auto Block stops.
        setUseKey(isUseKeyPhysicallyDown());
        releaseFakeAnimation();
    }

    private boolean isUseKeyPhysicallyDown() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return false;
        int keyCode = mc.gameSettings.keyBindUseItem.getKeyCode();
        return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100)
                : keyCode != 0 && Keyboard.isKeyDown(keyCode);
    }

    private void releaseFakeAnimation() {
        Minecraft mc = Minecraft.getMinecraft();
        if (fakeBlockActive && mc.thePlayer != null) {
            mc.thePlayer.clearItemInUse();
        }
        fakeBlockActive = false;
    }

    private void setUseKey(boolean down) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), down);
        }
    }
}
