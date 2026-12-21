package com.steroidsv2.client.setting;

import com.google.gson.JsonPrimitive;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public final class SettingTest {
    @Test
    public void numberSettingClampsAndSnapsToConfiguredStep() {
        NumberSetting range = new NumberSetting("Range", 2.0, 0.0, 10.0, 0.25);

        range.setValue(4.13);
        assertEquals(4.25, range.getValue(), 0.000001);

        range.setValue(20.0);
        assertEquals(10.0, range.getValue(), 0.000001);
    }

    @Test
    public void numberSettingRejectsNonFiniteBoundsAndSteps() {
        try {
            new NumberSetting("Range", 1.0, 0.0, 10.0, Double.NaN);
            fail("Expected a non-finite step to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Invalid number setting bounds", expected.getMessage());
        }
    }

    @Test
    public void steppedNumberValueDoesNotExposeBinaryFloatNoise() {
        NumberSetting range = new NumberSetting("Range", 3.5, 0.1, 8.0, 0.2);

        assertEquals("3.5", range.getValue().toString());
    }

    @Test
    public void modeSettingRejectsValuesOutsideItsModes() {
        ModeSetting mode = new ModeSetting("Mode", "Regular",
                "Regular", "Jump", "Reduce");

        mode.setValue("Unknown");
        assertEquals("Regular", mode.getValue());
        assertEquals(3, mode.getModes().size());
    }

    @Test
    public void booleanSettingRoundTripsJson() {
        BooleanSetting enabled = new BooleanSetting("Enabled", true);

        enabled.deserialize(new JsonPrimitive(false));

        assertFalse(enabled.getValue());
        assertEquals(Boolean.FALSE, enabled.serialize().getAsBoolean());
    }

    @Test
    public void stringSettingRoundTripsJson() {
        StringSetting label = new StringSetting("Label", "Default");

        label.deserialize(new JsonPrimitive("Custom"));

        assertEquals("Custom", label.getValue());
        assertTrue(label.serialize().getAsString().equals("Custom"));
    }
}
