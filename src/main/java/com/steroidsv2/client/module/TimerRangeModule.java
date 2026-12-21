package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Timer;
import java.lang.reflect.Field;

public final class TimerRangeModule extends ClientModule {
    private static Field timerField;
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 4.0, 1.0, 8.0, 0.25));
    private final NumberSetting timerSpeed = addSetting(
            new NumberSetting("Timer speed", 1.1, 1.0, 1.5, 0.01));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));

    public TimerRangeModule(String name, ModuleSource source) {
        super(name, "Adjusts client timer speed while another player is within range.",
                ModuleCategory.COMBAT, source);
    }

    @Override public void onDisable() {
        Timer timer = getTimer(Minecraft.getMinecraft());
        if (timer != null) timer.timerSpeed = 1.0F;
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        Timer timer = getTimer(mc);
        if (timer == null) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            timer.timerSpeed = 1.0F;
            return;
        }
        boolean targetNearby = false;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer || target.isDead || target.getHealth() <= 0.0F) continue;
            if (TargetFilters.ignoreInvisible && target.isInvisible()) continue;
            if (TargetFilters.isFriend(target.getName())) continue;
            if (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(target)) continue;
            if (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null)) continue;
            if (visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(target)) continue;
            if (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null)) continue;
            if (mc.thePlayer.getDistanceToEntity(target) <= range.getValue()) {
                targetNearby = true;
                break;
            }
        }
        timer.timerSpeed = targetNearby ? timerSpeed.getValue().floatValue() : 1.0F;
    }

    private static Timer getTimer(Minecraft mc) {
        try {
            if (timerField == null) {
                try { timerField = Minecraft.class.getDeclaredField("timer"); }
                catch (NoSuchFieldException ignored) {
                    timerField = Minecraft.class.getDeclaredField("field_71428_T");
                }
                timerField.setAccessible(true);
            }
            return (Timer) timerField.get(mc);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
