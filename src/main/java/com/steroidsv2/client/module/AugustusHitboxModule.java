package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import java.util.IdentityHashMap;
import java.util.Map;

public final class AugustusHitboxModule extends ClientModule {
    private final NumberSetting expandXZ = addSetting(
            new NumberSetting("Expand XZ", 0.2, 0.0, 1.0, 0.05));
    private final NumberSetting expandY = addSetting(
            new NumberSetting("Expand Y", 0.0, 0.0, 1.0, 0.05));
    private final NumberSetting range = addSetting(
            new NumberSetting("Range", 8.0, 2.0, 16.0, 0.5));
    private final BooleanSetting visibleOnly = addSetting(
            new BooleanSetting("Visible only", true));
    private final Map<EntityPlayer, double[]> applied =
            new IdentityHashMap<EntityPlayer, double[]>();

    public AugustusHitboxModule(ModuleSource source) {
        super("Hitboxes", "Expands nearby player collision boxes.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer player = (EntityPlayer) object;
            if (player == mc.thePlayer) continue;
            boolean valid = !player.isDead && player.getHealth() > 0.0F
                    && mc.thePlayer.getDistanceToEntity(player) <= range.getValue()
                    && !TargetFilters.isFriend(player.getName())
                    && !(TargetFilters.ignoreInvisible && player.isInvisible())
                    && !(TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(player))
                    && !(TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(player.getUniqueID()) == null))
                    && !(visibleOnly.getValue() && !mc.thePlayer.canEntityBeSeen(player));
            if (!valid) {
                double[] old = applied.remove(player);
                if (old != null) player.setEntityBoundingBox(player.getEntityBoundingBox()
                        .expand(-old[0], -old[1], -old[0]));
                continue;
            }
            double[] previous = applied.get(player);
            if (previous != null) {
                player.setEntityBoundingBox(player.getEntityBoundingBox()
                        .expand(-previous[0], -previous[1], -previous[0]));
            }
            double xz = expandXZ.getValue();
            double y = expandY.getValue();
            player.setEntityBoundingBox(player.getEntityBoundingBox().expand(xz, y, xz));
            if (xz > 0.0 || y > 0.0) applied.put(player, new double[]{xz, y});
            else applied.remove(player);
        }
    }

    @Override
    public void onDisable() {
        for (Map.Entry<EntityPlayer, double[]> entry : applied.entrySet()) {
            EntityPlayer player = entry.getKey();
            double[] amount = entry.getValue();
            if (player != null && amount != null) {
                player.setEntityBoundingBox(player.getEntityBoundingBox()
                        .expand(-amount[0], -amount[1], -amount[0]));
            }
        }
        applied.clear();
    }
}
