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
    private final Map<EntityPlayer, AxisAlignedBB> originals =
            new IdentityHashMap<EntityPlayer, AxisAlignedBB>();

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
            if (!originals.containsKey(player)) originals.put(player, player.getEntityBoundingBox());
            AxisAlignedBB original = originals.get(player);
            player.setEntityBoundingBox(original.expand(expand.getValue(), 0.0D, expand.getValue()));
        }
    }

    @Override
    public void onDisable() {
        for (Map.Entry<EntityPlayer, AxisAlignedBB> entry : originals.entrySet()) {
            if (entry.getKey() != null) entry.getKey().setEntityBoundingBox(entry.getValue());
        }
        originals.clear();
    }
}
