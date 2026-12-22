package com.steroidsv2.client.module;

/** Screen-space constraints for the Coordinates text overlay. */
final class CoordinatesLayout {
    private CoordinatesLayout() { }

    static int maximumTextWidth(int screenWidth) {
        return Math.max(0, screenWidth - 8);
    }

    static int visibleLineCount(int lineCount, int screenHeight, int fontHeight) {
        if (lineCount <= 0 || fontHeight <= 0) return 0;
        int availableHeight = Math.max(0, screenHeight - 4);
        if (availableHeight < fontHeight) return 0;
        int lineHeight = fontHeight + 2;
        int visible = (availableHeight - fontHeight) / lineHeight + 1;
        return Math.min(lineCount, visible);
    }
}
