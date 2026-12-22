package com.steroidsv2.client.module;

/** Screen-space row and text constraints for the ArrayList HUD. */
final class ArrayListLayout {
    private ArrayListLayout() { }

    static int maximumTextWidth(int screenWidth) {
        return Math.max(0, screenWidth - 8);
    }

    static int visibleRows(int itemCount, int screenHeight, int fontHeight) {
        if (itemCount <= 0 || fontHeight <= 0) return 0;
        int availableHeight = Math.max(0, screenHeight - 8);
        int rowHeight = fontHeight + 2;
        return Math.min(itemCount, availableHeight / rowHeight);
    }
}
