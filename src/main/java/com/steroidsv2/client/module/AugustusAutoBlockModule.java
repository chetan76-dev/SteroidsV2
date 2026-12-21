package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import com.steroidsv2.client.setting.ModeSetting;
import com.steroidsv2.client.network.PacketEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import org.lwjgl.input.Mouse;

public final class AugustusAutoBlockModule extends ClientModule {
    private final ModeSetting mode = addSetting(
            new ModeSetting("Mode", "Default", "Default", "Lag"));
    private final NumberSetting startBlockingAdditionalRange = addSetting(
            new NumberSetting("StartBlockingAdditionalRange", 0.5, 0.0, 2.0, 0.01));
    private final NumberSetting maximumPlayerHurtTime = addSetting(
            new NumberSetting("MaximumPlayerHurtTime", 4.0, 3.0, 10.0, 1.0));
    private final NumberSetting maximumHurtTime = addSetting(
            new NumberSetting("MaximumHurtTime", 1.0, 0.0, 4.0, 1.0));
    private final NumberSetting ticksToTryHitAfterUnblock = addSetting(
            new NumberSetting("TicksToTryHitAfterUnblock", 2.0, 0.0, 4.0, 1.0));
    private final NumberSetting maximumLagDurationMin = addSetting(
            new NumberSetting("MaximumLagDuration Min", 250.0, 0.0, 1000.0, 1.0));
    private final NumberSetting maximumLagDurationMax = addSetting(
            new NumberSetting("MaximumLagDuration Max", 350.0, 0.0, 1000.0, 1.0));
    private final BooleanSetting onlyOnRightClick = addSetting(
            new BooleanSetting("OnlyOnRightClick", true));
    private final BooleanSetting ignoreDeadTargets = addSetting(
            new BooleanSetting("IgnoreDeadTargets", true));
    private final BooleanSetting forceHit = addSetting(
            new BooleanSetting("ForceHit", true));
    private final BooleanSetting interactAutoBlock = addSetting(
            new BooleanSetting("InteractAutoBlock", true));
    private volatile long lagUntilNanos;
    private volatile boolean lagModeCached;

    private boolean ownsBlockUse;

    public AugustusAutoBlockModule(ModuleSource source) {
        super("Auto Block", "Automatically blocks with a sword during nearby combat.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() {
        lagUntilNanos = 0L;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        releaseOwnedBlock();
        lagUntilNanos = 0L;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            releaseOwnedBlock();
            lagUntilNanos = 0L;
            return;
        }
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) {
            releaseOwnedBlock();
            return;
        }
        if (onlyOnRightClick.getValue() && !isKeyBindingPressed(mc.gameSettings.keyBindUseItem)) {
            releaseOwnedBlock();
            return;
        }

        net.minecraft.entity.player.EntityPlayer target = null;
        if (mc.objectMouseOver != null
                && mc.objectMouseOver.entityHit instanceof net.minecraft.entity.player.EntityPlayer) {
            target = (net.minecraft.entity.player.EntityPlayer) mc.objectMouseOver.entityHit;
        }
        if (target == null || target == mc.thePlayer
                || (ignoreDeadTargets.getValue() && !target.isEntityAlive())
                || target.getDistanceToEntity(mc.thePlayer) > 3.0F + startBlockingAdditionalRange.getValue()
                || TargetFilters.isFriend(target.getName())
                || TargetFilters.isTeammate(target)
                || TargetFilters.isBot(target)
                || (TargetFilters.ignoreInvisible && target.isInvisible())) {
            releaseOwnedBlock();
            return;
        }
        if (mc.thePlayer.hurtTime == maximumPlayerHurtTime.getValue()
                || target.maxHurtTime == maximumHurtTime.getValue()) {
            releaseOwnedBlock();
            return;
        }

        long now = System.nanoTime();
        lagModeCached = "Lag".equals(mode.getValue());
        if (lagModeCached && now < lagUntilNanos) {
            releaseOwnedBlock();
            return;
        }
        if (lagModeCached && !ownsBlockUse) {
            double min = Math.min(maximumLagDurationMin.getValue(), maximumLagDurationMax.getValue());
            double max = Math.max(maximumLagDurationMin.getValue(), maximumLagDurationMax.getValue());
            lagUntilNanos = now + (long) ((min + Math.random() * (max - min)) * 1_000_000.0);
        }
        if (interactAutoBlock.getValue() || forceHit.getValue()) {
            mc.thePlayer.setItemInUse(held, 72000);
            ownsBlockUse = true;
        } else {
            releaseOwnedBlock();
        }
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (event.direction != PacketEvent.Direction.OUTBOUND || !lagModeCached) return;
        long remainingNanos = lagUntilNanos - System.nanoTime();
        if (remainingNanos <= 0L) return;
        long remainingMillis = (remainingNanos + 999_999L) / 1_000_000L;
        event.setDelayMillis(remainingMillis);
    }

    static boolean isKeyBindingPressed(KeyBinding binding) {
        return binding != null && binding.isKeyDown();
    }

    private void releaseOwnedBlock() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!ownsBlockUse) return;
        // Preserve a right-click use action that the player is still holding.
        if (mc.thePlayer != null && (mc.gameSettings == null
                || !isKeyBindingPressed(mc.gameSettings.keyBindUseItem))) {
            mc.thePlayer.clearItemInUse();
        }
        ownsBlockUse = false;
    }
}
