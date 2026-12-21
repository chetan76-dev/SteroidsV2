package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class CriticalsModule extends ClientModule {
    private final BooleanSetting onlyGround = addSetting(
            new BooleanSetting("Only on ground", true));
    private final BooleanSetting requireJump = addSetting(
            new BooleanSetting("Require jump key", false));
    private final NumberSetting offset = addSetting(
            new NumberSetting("Packet offset", 0.0625, 0.001, 0.1, 0.001));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    public CriticalsModule(ModuleSource source) {
        super("Criticals", "Sends a small airborne movement sequence before eligible attacks.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onEnable() { MinecraftForge.EVENT_BUS.register(this); }
    @Override public void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.entityPlayer != mc.thePlayer || !(event.target instanceof EntityLivingBase)
                || mc.thePlayer == null || mc.getNetHandler() == null) return;
        EntityLivingBase livingTarget = (EntityLivingBase) event.target;
        if (!livingTarget.isEntityAlive() || livingTarget.getHealth() <= 0.0F
                || mc.thePlayer.getDistanceToEntity(livingTarget) > range.getValue()
                || (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(livingTarget))) return;
        if (onlyGround.getValue() && !mc.thePlayer.onGround) return;
        if (requireJump.getValue() && !mc.gameSettings.keyBindJump.isKeyDown()) return;
        if (event.target instanceof EntityPlayer) {
            EntityPlayer target = (EntityPlayer) event.target;
            if (TargetFilters.isFriend(target.getName())
                    || TargetFilters.isTeammate(target) || TargetFilters.isBot(target)
                    || (TargetFilters.ignoreInvisible && target.isInvisible())) return;
        }
        // The two positional packets create a tiny airborne movement sequence;
        // a position-less packet here would not communicate the return movement.
        double y = mc.thePlayer.posY;
        double spoofOffset = offset.getValue();
        mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(
                mc.thePlayer.posX, y + spoofOffset, mc.thePlayer.posZ, false));
        mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(
                mc.thePlayer.posX, y, mc.thePlayer.posZ, false));
    }
}
