package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.IdentityHashMap;
import java.util.Map;

/** Slinky-style player hitbox expansion for Forge 1.8.9. */
public final class HitboxesModule extends ClientModule {
    private final NumberSetting expand = addSetting(
            new NumberSetting("Expand", 0.10, 0.0, 1.0, 0.01));
    private final Map<Entity, Double> applied = new IdentityHashMap<Entity, Double>();

    public HitboxesModule(ModuleSource source) {
        super("Hitboxes", "Expands other players' collision and targeting boxes.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;

        double amount = expand.getValue();
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer || target.isDead) continue;

            Double previous = applied.get(target);
            if (previous != null && previous.doubleValue() > 0.0) {
                target.setEntityBoundingBox(target.getEntityBoundingBox().expand(
                        -previous.doubleValue(), -previous.doubleValue(), -previous.doubleValue()));
            }

            if (amount > 0.0) {
                target.setEntityBoundingBox(target.getEntityBoundingBox().expand(amount, amount, amount));
                applied.put(target, amount);
            } else {
                applied.remove(target);
            }
        }

        // Remove entities which have left the world without retaining references.
        applied.keySet().retainAll(mc.theWorld.playerEntities);
    }

    @Override
    public void onDisable() {
        for (Map.Entry<Entity, Double> entry : applied.entrySet()) {
            Entity entity = entry.getKey();
            double amount = entry.getValue();
            if (entity != null && amount > 0.0) {
                entity.setEntityBoundingBox(entity.getEntityBoundingBox().expand(-amount, -amount, -amount));
            }
        }
        applied.clear();
    }
}
