package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

/** Slinky-style player hitbox expansion for Forge 1.8.9. */
public final class HitboxesModule extends ClientModule {
    private final NumberSetting expand = addSetting(
            new NumberSetting("Expand", 0.10, 0.0, 1.0, 0.01));
    private double lastExpand;

    public HitboxesModule(ModuleSource source) {
        super("Hitboxes", "Expands other players' collision and targeting boxes.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;

        double amount = expand.getValue();
        lastExpand = amount;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer || target.isDead) continue;

            // Rebuild from entity dimensions and position every tick. Expanding
            // the previous AABB repeatedly causes runaway growth.
            double half = target.width * 0.5D + amount;
            double minY = target.posY - amount;
            AxisAlignedBB box = new AxisAlignedBB(
                    target.posX - half, minY, target.posZ - half,
                    target.posX + half, target.posY + target.height + amount,
                    target.posZ + half);
            target.setEntityBoundingBox(box);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer) continue;
            double half = target.width * 0.5D;
            target.setEntityBoundingBox(new AxisAlignedBB(
                    target.posX - half, target.posY, target.posZ - half,
                    target.posX + half, target.posY + target.height,
                    target.posZ + half));
        }
        lastExpand = 0.0D;
    }
}
}
