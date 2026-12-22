package com.steroidsv2.client.module;

/** Screen-space placement for the Ping overlay after text fitting. */
final class PingLayout {
    static final class Position {
        final int x, y;
        Position(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private PingLayout() { }

    static int maximumTextWidth(int screenWidth) {
        return Math.max(0, screenWidth - 8);
    }

    static Position position(int screenWidth, int screenHeight,
                             int requestedX, int requestedY, int textWidth, int textHeight) {
        int width = Math.max(0, screenWidth);
        int height = Math.max(0, screenHeight);
        int maxX = Math.max(0, width - Math.max(0, textWidth) - 4);
        int maxY = Math.max(0, height - Math.max(0, textHeight));
        return new Position(Math.max(0, Math.min(requestedX, maxX)),
                Math.max(0, Math.min(requestedY, maxY)));
    }
}
