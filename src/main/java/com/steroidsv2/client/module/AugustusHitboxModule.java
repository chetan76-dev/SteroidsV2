package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import java.util.IdentityHashMap;
import java.util.Map;

public final class AugustusHitboxModule extends ClientModule {
    private final NumberSetting expand = addSetting(
            new NumberSetting("Expand", 0.2, 0.0, 1.0, 0.05));
    private final Map<EntityPlayer, Double> applied =
            new IdentityHashMap<EntityPlayer, Double>();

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
            double previous = applied.containsKey(player) ? applied.get(player) : 0.0D;
            AxisAlignedBB base = player.getEntityBoundingBox().expand(-previous, 0.0D, -previous);
            double current = expand.getValue();
            player.setEntityBoundingBox(base.expand(current, 0.0D, current));
            applied.put(player, current);
        }
    }

    @Override
    public void onDisable() {
        for (Map.Entry<EntityPlayer, Double> entry : applied.entrySet()) {
            EntityPlayer player = entry.getKey();
            if (player != null) {
                double amount = entry.getValue();
                player.setEntityBoundingBox(
                        player.getEntityBoundingBox().expand(-amount, 0.0D, -amount));
            }
        }
        applied.clear();
    }
}
