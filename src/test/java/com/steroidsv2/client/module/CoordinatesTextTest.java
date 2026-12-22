package com.steroidsv2.client.module;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class CoordinatesTextTest {
    @Test
    public void formatsNegativeBlockCoordinatesWithFloorAndNetherPortalCoordinates() {
        List<CoordinatesText.Line> lines = CoordinatesText.build(-0.1D, 64.9D, 8.0D,
                0, "north", true, true, true);

        assertEquals("XYZ: -1 / 64 / 8", lines.get(0).text);
        assertEquals("Facing: NORTH", lines.get(1).text);
        assertEquals("Dimension: Overworld", lines.get(2).text);
        assertEquals("Nether: -1 / 1", lines.get(3).text);
    }

    @Test
    public void respectsOptionalDetailsAndOnlyShowsPortalCounterpartInLinkedDimensions() {
        List<CoordinatesText.Line> minimal = CoordinatesText.build(1.2D, 70.0D, 3.4D,
                1, "south", false, false, true);
        assertEquals(1, minimal.size());
        assertEquals("XYZ: 1 / 70 / 3", minimal.get(0).text);

        List<CoordinatesText.Line> nether = CoordinatesText.build(-1.2D, 70.0D, 1.2D,
                -1, "west", false, true, true);
        assertEquals(3, nether.size());
        assertEquals("Dimension: Nether", nether.get(1).text);
        assertEquals("Overworld: -10 / 9", nether.get(2).text);
    }
}
