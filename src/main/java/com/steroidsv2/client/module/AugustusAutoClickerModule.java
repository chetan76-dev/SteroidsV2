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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.concurrent.ThreadLocalRandom;

public final class AugustusAutoClickerModule extends ClientModule {
    private final NumberSetting minimumCps = addSetting(
            new NumberSetting("Minimum CPS", 10.0, 1.0, 20.0, 0.5));
    private final NumberSetting maximumCps = addSetting(
            new NumberSetting("Maximum CPS", 14.0, 1.0, 25.0, 0.5));
    private final BooleanSetting randomize = addSetting(
            new BooleanSetting("Randomize CPS", true));
    private final BooleanSetting requireLeftMouse = addSetting(
            new BooleanSetting("Require left mouse", true));
    private final BooleanSetting pauseWhileRightMouse = addSetting(
            new BooleanSetting("Pause while right mouse", false));
    private final BooleanSetting onlyOnTarget = addSetting(
            new BooleanSetting("Only on target", true));
    private final BooleanSetting requireWeapon = addSetting(
            new BooleanSetting("Require sword or axe", false));
    private final BooleanSetting allowBlockBreak = addSetting(
            new BooleanSetting("Allow block breaking", false));
    private final NumberSetting targetRange = addSetting(
            new NumberSetting("Target range", 4.5, 1.0, 8.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private final BooleanSetting requireNotUsingItem = addSetting(
            new BooleanSetting("Not using item", false));
    private long nextClickNanos;

    public AugustusAutoClickerModule(ModuleSource source) {
        super("AutoClicker", "Augustus-style randomized click scheduler.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onEnable() {
        nextClickNanos = 0L;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        nextClickNanos = 0L;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            nextClickNanos = 0L;
            return;
        }
        int key = mc.gameSettings.keyBindAttack.getKeyCode();
        if (requireLeftMouse.getValue() && !mc.gameSettings.keyBindAttack.isKeyDown()) {
            nextClickNanos = 0L;
            return;
        }
        if (pauseWhileRightMouse.getValue() && org.lwjgl.input.Mouse.isButtonDown(1)) {
            nextClickNanos = 0L;
            return;
        }
        if (!allowBlockBreak.getValue() && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) { nextClickNanos = 0L; return; }
        if (onlyOnTarget.getValue()) {
            if (mc.objectMouseOver == null
                    || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY
                    || !(mc.objectMouseOver.entityHit instanceof EntityLivingBase)) { nextClickNanos = 0L; return; }
            EntityLivingBase target = (EntityLivingBase) mc.objectMouseOver.entityHit;
            if (target == mc.thePlayer || !target.isEntityAlive() || target.getHealth() <= 0.0F
                    || mc.thePlayer.getDistanceToEntity(target) > targetRange.getValue()
                    || (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(target))) { nextClickNanos = 0L; return; }
            if (target instanceof net.minecraft.entity.player.EntityPlayer) {
                net.minecraft.entity.player.EntityPlayer player =
                        (net.minecraft.entity.player.EntityPlayer) target;
                if (TargetFilters.isFriend(player.getName())
                        || TargetFilters.isTeammate(player) || TargetFilters.isBot(player)
                        || (TargetFilters.ignoreInvisible && player.isInvisible())) { nextClickNanos = 0L; return; }
            }
        }
        if (requireNotUsingItem.getValue() && mc.thePlayer.isUsingItem()) { nextClickNanos = 0L; return; }
        if (requireWeapon.getValue()) {
            ItemStack stack = mc.thePlayer.getHeldItem();
            if (stack == null || !(stack.getItem() instanceof ItemSword)
                    && !(stack.getItem() instanceof ItemAxe)) { nextClickNanos = 0L; return; }
        }
        long now = System.nanoTime();
        if (now < nextClickNanos) return;
        KeyBinding.onTick(key);
        double low = Math.min(minimumCps.getValue(), maximumCps.getValue());
        double high = Math.max(minimumCps.getValue(), maximumCps.getValue());
        double cps = randomize.getValue()
                ? ThreadLocalRandom.current().nextDouble(low, Math.max(low + 0.01D, high))
                : (low + high) * 0.5D;
        nextClickNanos = now + (long) (1_000_000_000.0D / Math.max(1.0D, cps));
    }
}
