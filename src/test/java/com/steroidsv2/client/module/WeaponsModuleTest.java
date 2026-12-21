package com.steroidsv2.client.module;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WeaponsModuleTest {
    @Test
    public void emptyDamageModifiersAreNotScored() {
        assertTrue(Float.isNaN(WeaponsModule.calculateAttackDamage(Collections.<AttributeModifier>emptyList())));
    }

    @Test
    public void additionModifierIsScoredDirectly() {
        assertEquals(6.0F, score(modifier(6.0D, 0)), 0.0001F);
    }

    @Test
    public void baseMultiplierModifierIsAppliedToVanillaBaseDamage() {
        assertEquals(0.25F, score(modifier(0.25D, 1)), 0.0001F);
    }

    @Test
    public void totalUsesVanillaAttributeOperationOrder() {
        assertEquals(6.92F, score(modifier(5.0D, 0), modifier(0.2D, 1),
                modifier(0.1D, 2)), 0.0001F);
    }

    private float score(AttributeModifier... modifiers) {
        return WeaponsModule.calculateAttackDamage(Arrays.asList(modifiers));
    }

    private AttributeModifier modifier(double amount, int operation) {
        return new AttributeModifier(UUID.randomUUID(), "test", amount, operation);
    }
}
