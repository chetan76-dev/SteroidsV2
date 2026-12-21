package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

/** Slinky-inspired player hitbox expansion for Forge 1.8.9. */
public final class HitboxesModule extends ClientModule {
    private final NumberSetting expand = addSetting(
            new NumberSetting("Expand", 0.10, 0.0, 1.0, 0.01));
    private final Map<EntityPlayer, Double> applied =
            new IdentityHashMap<EntityPlayer, Double>();

    public HitboxesModule(ModuleSource source) {
        super("Hitboxes", "Expands other players' collision and targeting boxes.",
                ModuleCategory.COMBAT, source);
    }

    @Override
    public void onClientTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) {
            restoreApplied();
            return;
        }

        double amount = expand.getValue();
        for (Object object : mc.theWorld.playerEntities) {
            if (!(object instanceof EntityPlayer)) continue;
            EntityPlayer target = (EntityPlayer) object;
            if (target == mc.thePlayer || target.isDead || target.getHealth() <= 0.0F) {
                restoreTarget(target);
                continue;
            }
            if (TargetFilters.isFriend(target.getName())
                    || (TargetFilters.ignoreInvisible && target.isInvisible())
                    || (TargetFilters.ignoreTeams && mc.thePlayer.isOnSameTeam(target))
                    || (TargetFilters.ignoreBots && (mc.getNetHandler() == null
                    || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null))) {
                restoreTarget(target);
                continue;
            }

            Double previous = applied.get(target);
            if (previous != null) {
                target.setEntityBoundingBox(target.getEntityBoundingBox()
                        .expand(-previous.doubleValue(), 0.0D, -previous.doubleValue()));
            }
            if (amount > 0.0D) {
                target.setEntityBoundingBox(target.getEntityBoundingBox()
                        .expand(amount, 0.0D, amount));
                applied.put(target, amount);
            } else {
                applied.remove(target);
            }
        }
        Iterator<Map.Entry<EntityPlayer, Double>> iterator = applied.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<EntityPlayer, Double> entry = iterator.next();
            EntityPlayer target = entry.getKey();
            if (target == null || target.isDead || target.worldObj != mc.theWorld
                    || !mc.theWorld.playerEntities.contains(target)) {
                restoreBox(target, entry.getValue());
                iterator.remove();
            }
        }
    }

    private void restoreTarget(EntityPlayer target) {
        restoreBox(target, applied.remove(target));
    }

    private void restoreBox(EntityPlayer target, Double amount) {
        if (target != null && amount != null) {
            target.setEntityBoundingBox(target.getEntityBoundingBox()
                    .expand(-amount.doubleValue(), 0.0D, -amount.doubleValue()));
        }
    }

    private void restoreApplied() {
        for (Map.Entry<EntityPlayer, Double> entry : applied.entrySet()) {
            EntityPlayer target = entry.getKey();
            restoreBox(target, entry.getValue());
        }
        applied.clear();
    }

    @Override
    public void onDisable() {
        restoreApplied();
    }
}
