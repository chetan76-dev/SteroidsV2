package com.steroidsv2.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Screen-space geometry shared by ClickGuiScreen rendering and input handling. */
public final class ClickGuiLayout {
    public enum Mode { WIDE, MEDIUM, NARROW }
    public enum NarrowPage { CATEGORIES, MODULES, SETTINGS }

    public static final class Rect {
        public final int x, y, width, height;
        public Rect(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
        }
        public int right() { return x + width; }
        public int bottom() { return y + height; }
        public boolean contains(int px, int py) {
            return width > 0 && height > 0 && px >= x && px < right() && py >= y && py < bottom();
        }
        public boolean isEmpty() { return width <= 0 || height <= 0; }
        public Rect inset(int left, int top, int right, int bottom) {
            return new Rect(x + left, y + top,
                    Math.max(0, width - left - right), Math.max(0, height - top - bottom));
        }
    }

    public static final class SettingRow {
        public final Rect row;
        public final Rect value;
        public final Rect decrement;
        public final Rect increment;
        private SettingRow(Rect row, Rect value, Rect decrement, Rect increment) {
            this.row = row;
            this.value = value;
            this.decrement = decrement;
            this.increment = increment;
        }
    }

    public final Mode mode;
    public final NarrowPage narrowPage;
    public final Rect panel, header, categoryViewport, moduleHeader, moduleViewport, search, settingsToggle, guiKey, moduleKey;
    public final Rect settingsPanel, settingsViewport, closeSettings, pageTabs;
    public final List<Rect> categoryRows, moduleRows;
    public final List<SettingRow> settingRows;

    private ClickGuiLayout(Mode mode, NarrowPage narrowPage, Rect panel, Rect header,
                           Rect categoryViewport, Rect moduleViewport, Rect search,
                           Rect guiKey, Rect moduleKey, Rect settingsPanel, Rect settingsViewport,
                           Rect closeSettings, Rect pageTabs, List<Rect> categoryRows,
                           List<Rect> moduleRows, List<SettingRow> settingRows) {
        this.mode = mode;
        this.narrowPage = narrowPage;
        this.panel = panel;
        this.header = header;
        this.categoryViewport = categoryViewport;
        this.moduleViewport = moduleViewport;
        this.search = search;
        this.guiKey = guiKey;
        this.moduleKey = moduleKey;
        this.settingsPanel = settingsPanel;
        this.settingsViewport = settingsViewport;
        this.closeSettings = closeSettings;
        this.pageTabs = pageTabs;
        this.categoryRows = Collections.unmodifiableList(categoryRows);
        this.moduleRows = Collections.unmodifiableList(moduleRows);
        this.settingRows = Collections.unmodifiableList(settingRows);
    }

    public static ClickGuiLayout compute(int screenWidth, int screenHeight,
                                         int categoryCount, int moduleCount, int settingCount,
                                         int categoryScroll, int moduleScroll, int settingScroll,
                                         boolean settingsOpen, NarrowPage narrowPage) {
        int margin = Math.min(12, Math.max(2, Math.min(screenWidth, screenHeight) / 30));
        int panelWidth = Math.max(1, Math.min(940, screenWidth - margin * 2));
        int panelHeight = Math.max(1, Math.min(620, screenHeight - margin * 2));
        int panelX = Math.max(0, (screenWidth - panelWidth) / 2);
        int panelY = Math.max(0, (screenHeight - panelHeight) / 2);
        Rect panel = new Rect(panelX, panelY, panelWidth, panelHeight);
        Rect header = new Rect(panelX, panelY, panelWidth, Math.min(42, panelHeight));
        Mode mode = panelWidth >= 780 ? Mode.WIDE : panelWidth >= 560 ? Mode.MEDIUM : Mode.NARROW;
        NarrowPage page = narrowPage == null ? NarrowPage.MODULES : narrowPage;
        int bodyTop = Math.min(panel.bottom(), panelY + (mode == Mode.NARROW ? 78 : 52));
        int bodyBottom = Math.max(bodyTop, panel.bottom() - 12);
        int bodyHeight = bodyBottom - bodyTop;
        Rect categories = emptyAt(panelX, bodyTop);
        Rect modules = emptyAt(panelX, bodyTop);
        Rect search = emptyAt(panelX, bodyTop);
        Rect guiKey = emptyAt(panelX, bodyTop);
        Rect moduleKey = emptyAt(panelX, bodyTop);
        Rect settingsPanel = emptyAt(panelX, bodyTop);
        Rect settingsViewport = emptyAt(panelX, bodyTop);
        Rect closeSettings = emptyAt(panelX, bodyTop);
        Rect pageTabs = emptyAt(panelX, panelY + 45);

        if (mode == Mode.NARROW) {
            pageTabs = new Rect(panelX + 10, panelY + 46, Math.max(0, panelWidth - 20), 24);
            int contentX = panelX + 10;
            int contentWidth = Math.max(0, panelWidth - 20);
            Rect content = new Rect(contentX, bodyTop, contentWidth, bodyHeight);
            if (page == NarrowPage.CATEGORIES) {
                categories = content;
            } else if (page == NarrowPage.MODULES) {
                modules = content;
                search = new Rect(contentX, bodyTop, contentWidth, 25);
                modules = new Rect(contentX, Math.min(bodyBottom, bodyTop + 34),
                        contentWidth, Math.max(0, bodyHeight - 34));
            } else {
                settingsPanel = content;
            }
        } else {
            int navWidth = mode == Mode.WIDE ? 142 : 112;
            categories = new Rect(panelX + 10, bodyTop, navWidth, bodyHeight);
            int contentX = categories.right() + 10;
            int contentWidth = Math.max(0, panel.right() - contentX - 10);
            if (mode == Mode.WIDE) {
                int listWidth = Math.min(290, Math.max(220, contentWidth * 43 / 100));
                modules = new Rect(contentX, bodyTop, listWidth, bodyHeight);
                settingsPanel = new Rect(modules.right() + 10, bodyTop,
                        Math.max(0, panel.right() - (modules.right() + 10) - 10), bodyHeight);
                search = new Rect(modules.x, bodyTop, modules.width, 25);
                modules = new Rect(modules.x, Math.min(bodyBottom, bodyTop + 34),
                        modules.width, Math.max(0, bodyHeight - 34));
            } else {
                modules = new Rect(contentX, bodyTop, contentWidth, bodyHeight);
                search = new Rect(contentX, bodyTop, contentWidth, 25);
                modules = new Rect(contentX, Math.min(bodyBottom, bodyTop + 34),
                        contentWidth, Math.max(0, bodyHeight - 34));
                if (settingsOpen) {
                    int drawerWidth = Math.min(contentWidth, Math.max(210, contentWidth * 64 / 100));
                    settingsPanel = new Rect(panel.right() - 10 - drawerWidth, bodyTop,
                            drawerWidth, bodyHeight);
                    closeSettings = new Rect(settingsPanel.right() - 28, settingsPanel.y + 8, 20, 20);
                    modules = new Rect(modules.x, modules.y,
                            Math.max(0, settingsPanel.x - modules.x - 8), modules.height);
                }
            }
        }

        Rect categoriesContent = mode == Mode.NARROW && page != NarrowPage.CATEGORIES
                ? emptyAt(categories.x, categories.y) : categories.inset(0, 0, 0, 0);
        int categoryRowHeight = 29;
        int categoryVisible = categoriesContent.isEmpty() ? 0
                : Math.max(0, categoriesContent.height / categoryRowHeight);
        List<Rect> categoryRows = rows(categoriesContent, categoryCount, categoryScroll, categoryRowHeight, categoryVisible);

        Rect moduleContent = mode == Mode.NARROW && page != NarrowPage.MODULES
                ? emptyAt(modules.x, modules.y) : modules.inset(0, 0, 0, 0);
        int moduleRowHeight = mode == Mode.NARROW ? 34 : 31;
        int moduleVisible = moduleContent.isEmpty() ? 0
                : Math.max(0, moduleContent.height / moduleRowHeight);
        List<Rect> moduleRows = rows(moduleContent, moduleCount, moduleScroll, moduleRowHeight, moduleVisible);

        if (mode == Mode.WIDE || mode == Mode.NARROW && page == NarrowPage.SETTINGS
                || mode == Mode.MEDIUM && settingsOpen) {
            int inset = 12;
            guiKey = new Rect(settingsPanel.x + inset, settingsPanel.y + 39,
                    Math.max(0, settingsPanel.width - inset * 2), 27);
            moduleKey = new Rect(settingsPanel.x + inset, settingsPanel.y + 72,
                    Math.max(0, settingsPanel.width - inset * 2), 27);
            settingsViewport = new Rect(settingsPanel.x + inset,
                    Math.min(settingsPanel.bottom(), settingsPanel.y + 111),
                    Math.max(0, settingsPanel.width - inset * 2),
                    Math.max(0, settingsPanel.bottom() - (settingsPanel.y + 125)));
        }
        int settingRowHeight = 32;
        int settingVisible = settingsViewport.isEmpty() ? 0
                : Math.max(0, settingsViewport.height / settingRowHeight);
        List<SettingRow> settingRows = new ArrayList<SettingRow>();
        int settingEnd = Math.min(settingCount, Math.max(0, settingScroll) + settingVisible);
        for (int i = Math.max(0, settingScroll); i < settingEnd; i++) {
            int y = settingsViewport.y + (i - settingScroll) * settingRowHeight;
            Rect row = new Rect(settingsViewport.x, y, settingsViewport.width, settingRowHeight);
            int buttonWidth = Math.min(24, row.width / 4);
            Rect decrement = new Rect(row.x, y + 10, buttonWidth, 18);
            Rect increment = new Rect(Math.max(row.x, row.right() - buttonWidth), y + 10, buttonWidth, 18);
            Rect value = new Rect(decrement.right() + 4, y + 8,
                    Math.max(0, increment.x - decrement.right() - 8), 22);
            settingRows.add(new SettingRow(row, value, decrement, increment));
        }

        if (mode == Mode.NARROW && page == NarrowPage.SETTINGS) {
            guiKey = new Rect(settingsPanel.x, settingsPanel.y + 4,
                    settingsPanel.width, 27);
            moduleKey = new Rect(settingsPanel.x, settingsPanel.y + 36,
                    settingsPanel.width, 27);
            settingsViewport = new Rect(settingsPanel.x,
                    Math.min(settingsPanel.bottom(), settingsPanel.y + 72),
                    settingsPanel.width,
                    Math.max(0, settingsPanel.height - 72));
            settingRows.clear();
            settingVisible = settingsViewport.isEmpty() ? 0
                    : Math.max(0, settingsViewport.height / settingRowHeight);
            settingEnd = Math.min(settingCount, Math.max(0, settingScroll) + settingVisible);
            for (int i = Math.max(0, settingScroll); i < settingEnd; i++) {
                int y = settingsViewport.y + (i - settingScroll) * settingRowHeight;
                Rect row = new Rect(settingsViewport.x, y, settingsViewport.width, settingRowHeight);
                int buttonWidth = Math.min(24, row.width / 4);
                Rect decrement = new Rect(row.x, y + 10, buttonWidth, 18);
                Rect increment = new Rect(Math.max(row.x, row.right() - buttonWidth), y + 10, buttonWidth, 18);
                Rect value = new Rect(decrement.right() + 4, y + 8,
                        Math.max(0, increment.x - decrement.right() - 8), 22);
                settingRows.add(new SettingRow(row, value, decrement, increment));
            }
        }

        return new ClickGuiLayout(mode, page, panel, header, categoriesContent, moduleContent,
                search, guiKey, moduleKey, settingsPanel, settingsViewport, closeSettings,
                pageTabs, categoryRows, moduleRows, settingRows);
    }

    private static Rect emptyAt(int x, int y) { return new Rect(x, y, 0, 0); }

    private static List<Rect> rows(Rect viewport, int count, int scroll, int rowHeight, int visible) {
        List<Rect> rows = new ArrayList<Rect>();
        int first = Math.max(0, scroll);
        int end = Math.min(count, first + visible);
        for (int i = first; i < end; i++) {
            int y = viewport.y + (i - first) * rowHeight;
            int height = Math.max(0, Math.min(rowHeight, viewport.bottom() - y));
            rows.add(new Rect(viewport.x, y, viewport.width, height));
        }
        return rows;
    }
}
