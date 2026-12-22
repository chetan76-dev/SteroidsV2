package com.steroidsv2.client.module;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Pure formatting for the Coordinates overlay, separated from Minecraft rendering. */
final class CoordinatesText {
    static final class Line {
        final String text;
        final int color;
        Line(String text, int color) {
            this.text = text;
            this.color = color;
        }
    }

    private CoordinatesText() { }

    static List<Line> build(double x, double y, double z, int dimension, String facing,
                            boolean showFacing, boolean showDimension, boolean showPortalCoords) {
        List<Line> lines = new ArrayList<Line>();
        lines.add(new Line("XYZ: " + floor(x) + " / " + floor(y) + " / " + floor(z), 0xFFFFFFFF));
        if (showFacing && facing != null) {
            lines.add(new Line("Facing: " + facing.toUpperCase(Locale.US), 0xFFD1D3D8));
        }
        if (showDimension) {
            lines.add(new Line("Dimension: " + dimensionName(dimension), 0xFFD1D3D8));
        }
        if (showPortalCoords && dimension == 0) {
            lines.add(new Line("Nether: " + floor(x / 8.0D) + " / " + floor(z / 8.0D), 0xFFB9BBC3));
        } else if (showPortalCoords && dimension == -1) {
            lines.add(new Line("Overworld: " + floor(x * 8.0D) + " / " + floor(z * 8.0D), 0xFFB9BBC3));
        }
        return lines;
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }

    private static String dimensionName(int dimension) {
        if (dimension == 0) return "Overworld";
        if (dimension == -1) return "Nether";
        if (dimension == 1) return "The End";
        return "Dimension " + dimension;
    }
}
