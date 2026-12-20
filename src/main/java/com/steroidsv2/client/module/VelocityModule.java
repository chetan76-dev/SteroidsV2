package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;

import java.util.concurrent.ThreadLocalRandom;

/** Slinky-style knockback reduction, applied once per received hurt window. */
public final class VelocityModule extends ClientModule {
    private final ModeSetting mode = addSetting(new ModeSetting(
            "Mode", "Regular", "Regular", "Jump", "Reduce", "Ignore"));
    private final NumberSetting chance = addSetting(
            new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0));
    private final BooleanSetting requireForward = addSetting(
            new BooleanSetting("Moving forward", false));
    private final BooleanSetting requireMouse = addSetting(
            new BooleanSetting("Mouse pressed", false));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Holding weapon", false));
    private final BooleanSetting requireTarget = addSetting(
            new BooleanSetting("Looking at player", false));
    private final ModeSetting ignoreVertical = addSetting(new ModeSetting(
            "Ignore vertical", "Never", "Never", "Only in air", "Always"));
    private final BooleanSetting reduceMultiple = addSetting(
            new BooleanSetting("Allow for double-clicks", false));
    private final NumberSetting reduceChance = addSetting(
            new NumberSetting("Reduce chance", 100.0, 0.0, 100.0, 1.0));
    private final NumberSetting reduceDelay = addSetting(
            new NumberSetting("Reduce delay", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting reduceTo = addSetting(
            new NumberSetting("Reduce to", 35.0, 0.0, 100.0, 1.0));
    private final NumberSetting fov = addSetting(
            new NumberSetting("FOV", 90.0, 0.0, 180.0, 1.0));
    private final NumberSetting jumpChance = addSetting(
            new NumberSetting("Jump chance", 100.0, 0.0, 100.0, 1.0));
    private final BooleanSetting requireSprintingJump = addSetting(
            new BooleanSetting("Sprinting", true));

    private boolean handledHurtWindow;
    private int pendingDelayTicks = -1;

    public VelocityModule(ModuleSource source) {
        super("Velocity", "Reduces incoming player knockback.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        handledHurtWindow = false;
        pendingDelayTicks = -1;
    }

    @Override
    public void onDisable() {
        handledHurtWindow = false;
        pendingDelayTicks = -1;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            handledHurtWindow = false;
            pendingDelayTicks = -1;
            return;
        }

        if (mc.thePlayer.hurtTime <= 0) {
            handledHurtWindow = false;
            pendingDelayTicks = -1;
            return;
        }

        if (pendingDelayTicks >= 0) {
            if (pendingDelayTicks > 0) {
                pendingDelayTicks--;
                return;
            }
            pendingDelayTicks = -1;
            applyVelocity(mc);
            return;
        }

        if (handledHurtWindow) return;
        handledHurtWindow = true;

        if (requireForward.getValue() && !mc.gameSettings.keyBindForward.isKeyDown()) return;
        if (requireMouse.getValue() && !Mouse.isButtonDown(0)) return;
        if (requireWeapon.getValue() && !isHoldingWeapon(mc.thePlayer.getHeldItem())) return;
        if (requireTarget.getValue() && !isLookingAtPlayer(mc)) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble(100.0) > chance.getValue()) return;

        if ("Reduce".equals(mode.getValue())) {
            if (random.nextDouble(100.0) > reduceChance.getValue()) return;
            pendingDelayTicks = (int) Math.round(reduceDelay.getValue());
            if (pendingDelayTicks > 0) return;
        }

        applyVelocity(mc);
    }

    private void applyVelocity(Minecraft mc) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double horizontalFactor;
        if ("Ignore".equals(mode.getValue())) {
            horizontalFactor = 0.0;
        } else if ("Reduce".equals(mode.getValue())) {
            horizontalFactor = reduceTo.getValue() / 100.0;
        } else if ("Jump".equals(mode.getValue())) {
            if (requireSprintingJump.getValue() && !mc.thePlayer.isSprinting()) return;
            if (random.nextDouble(100.0) <= jumpChance.getValue() && mc.thePlayer.onGround) {
                mc.thePlayer.jump();
            }
            horizontalFactor = 0.35;
        } else {
            horizontalFactor = 0.35;
        }

        mc.thePlayer.motionX *= horizontalFactor;
        mc.thePlayer.motionZ *= horizontalFactor;

        boolean ignoreY = "Always".equals(ignoreVertical.getValue())
                || ("Only in air".equals(ignoreVertical.getValue()) && !mc.thePlayer.onGround);
        if (ignoreY) mc.thePlayer.motionY = 0.0;

        // This setting allows repeated reduction during the same hurt window.
        if (reduceMultiple.getValue() && "Reduce".equals(mode.getValue())) {
            mc.thePlayer.motionX *= horizontalFactor;
            mc.thePlayer.motionZ *= horizontalFactor;
        }
    }

    private boolean isLookingAtPlayer(Minecraft mc) {
        if (mc.objectMouseOver == null || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)) {
            return false;
        }
        EntityPlayer target = (EntityPlayer) mc.objectMouseOver.entityHit;
        double dx = target.posX - mc.thePlayer.posX;
        double dz = target.posZ - mc.thePlayer.posZ;
        double dy = target.posY + target.getEyeHeight() - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) (-Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        float yawDiff = Math.abs(MathHelper.wrapAngleTo180_float(yaw - mc.thePlayer.rotationYaw));
        float pitchDiff = Math.abs(pitch - mc.thePlayer.rotationPitch);
        return Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff) <= fov.getValue();
    }

    private boolean isHoldingWeapon(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemSword
                || stack.getItem() instanceof ItemAxe || stack.getItem() instanceof ItemBow);
    }
}
