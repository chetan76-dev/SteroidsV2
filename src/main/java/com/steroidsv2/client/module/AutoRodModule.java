package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Action-bound rod/throwable helper. It temporarily selects the item, uses it,
 * then restores the user's previous slot without overriding a manual slot change.
 */
public final class AutoRodModule extends ClientModule {
    private final BooleanSetting allowThrowables = addSetting(
            new BooleanSetting("Allow snowballs / eggs", false));
    private final BooleanSetting restoreSlot = addSetting(
            new BooleanSetting("Restore previous slot", true));
    private final NumberSetting returnDelay = addSetting(
            new NumberSetting("Return delay (ticks)", 2.0, 1.0, 8.0, 1.0));
    private final NumberSetting cooldown = addSetting(
            new NumberSetting("Action cooldown (ms)", 150.0, 0.0, 1000.0, 25.0));

    private boolean pending;
    private int ticksRemaining;
    private int selectedSlot = -1;
    private int previousSlot = -1;
    private int playerEntityId = -1;
    private long lastActionAt;

    public AutoRodModule(ModuleSource source) {
        this("AutoRod", source);
    }

    public AutoRodModule(String name, ModuleSource source) {
        super(name, "Action-bound rod casting with safe hotbar restoration.",
                ModuleCategory.COMBAT, source);
        setBindType(ModuleBindType.ACTION);
    }

    @Override
    public void onAction() {
        Minecraft mc = Minecraft.getMinecraft();
        if (pending || mc.thePlayer == null || mc.theWorld == null
                || mc.currentScreen != null || mc.thePlayer.isUsingItem()) return;

        long now = System.currentTimeMillis();
        if (now - lastActionAt < cooldown.getValue().longValue()) return;

        int itemSlot = findUsableSlot(mc.thePlayer);
        if (itemSlot < 0) return;

        EntityPlayerSP player = mc.thePlayer;
        previousSlot = player.inventory.currentItem;
        selectedSlot = itemSlot;
        playerEntityId = player.getEntityId();

        if (selectedSlot != previousSlot) {
            player.inventory.currentItem = selectedSlot;
            mc.playerController.updateController();
        }

        ItemStack stack = player.inventory.getStackInSlot(selectedSlot);
        boolean used = stack != null && mc.playerController.sendUseItem(player, mc.theWorld, stack);
        if (!used) {
            restoreIfSafe(mc);
            clearPending();
            return;
        }

        lastActionAt = now;
        ticksRemaining = (int) Math.round(returnDelay.getValue());
        pending = true;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!pending || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.thePlayer == null || mc.theWorld == null
                || mc.thePlayer.getEntityId() != playerEntityId) {
            clearPending();
            return;
        }

        if (--ticksRemaining <= 0) {
            restoreIfSafe(mc);
            clearPending();
        }
    }

    private int findUsableSlot(EntityPlayerSP player) {
        int rodSlot = -1;
        int throwableSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (stack == null) continue;
            if (stack.getItem() instanceof ItemFishingRod) {
                rodSlot = slot;
                break;
            }
            if (throwableSlot < 0 && allowThrowables.getValue()
                    && (stack.getItem() instanceof ItemSnowball
                    || stack.getItem() instanceof ItemEgg)) {
                throwableSlot = slot;
            }
        }
        return rodSlot >= 0 ? rodSlot : throwableSlot;
    }

    private void restoreIfSafe(Minecraft mc) {
        if (!restoreSlot.getValue() || mc.thePlayer == null) return;
        // Never steal the hotbar back if the player changed it during the action.
        if (mc.thePlayer.getEntityId() == playerEntityId
                && mc.thePlayer.inventory.currentItem == selectedSlot
                && previousSlot >= 0 && previousSlot < 9) {
            mc.thePlayer.inventory.currentItem = previousSlot;
            mc.playerController.updateController();
        }
    }

    private void clearPending() {
        if (pending) MinecraftForge.EVENT_BUS.unregister(this);
        pending = false;
        ticksRemaining = 0;
        selectedSlot = -1;
        previousSlot = -1;
        playerEntityId = -1;
    }
}
