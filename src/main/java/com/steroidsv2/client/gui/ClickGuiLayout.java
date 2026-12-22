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
        public boolean isEmpty() { return width == 0 || height == 0; }
        public Rect inset(int left, int top, int right, int bottom) {
            return new Rect(x + left, y + top,
                    Math.max(0, width - left - right), Math.max(0, height - top - bottom));
        }
    }

    public static final class SettingRow {
        public final Rect row, value, decrement, increment;
        private SettingRow(Rect row, Rect value, Rect decrement, Rect increment) {
            this.row = row;
            this.value = value;
            this.decrement = decrement;
            this.increment = increment;
        }
    }

    public final Mode mode;
    public final NarrowPage narrowPage;
    public final Rect panel, header, pageTabs, categoryViewport, moduleHeader, moduleViewport;
    public final Rect search, settingsToggle, settingsPanel, closeSettings;
    public final Rect guiKey, moduleKey, settingsViewport;
    public final Rect profileButton, profilePanel, profileName, profileViewport, profileClose;
    public final Rect profileLoad, profileSave, profileCreate, profileRename, profileDelete;
    public final List<Rect> pageTabRows, categoryRows, moduleRows, profileRows;
    public final List<SettingRow> settingRows;

    private ClickGuiLayout(Mode mode, NarrowPage narrowPage, Rect panel, Rect header, Rect pageTabs,
                           Rect categoryViewport, Rect moduleHeader, Rect moduleViewport,
                           Rect search, Rect settingsToggle, Rect settingsPanel, Rect closeSettings,
                           Rect guiKey, Rect moduleKey, Rect settingsViewport,
                           Rect profileButton, Rect profilePanel, Rect profileName, Rect profileViewport,
                           Rect profileClose, Rect profileLoad, Rect profileSave, Rect profileCreate,
                           Rect profileRename, Rect profileDelete,
                           List<Rect> pageTabRows, List<Rect> categoryRows, List<Rect> moduleRows, List<Rect> profileRows, List<SettingRow> settingRows) {
        this.mode = mode;
        this.narrowPage = narrowPage;
        this.panel = panel;
        this.header = header;
        this.pageTabs = pageTabs;
        this.categoryViewport = categoryViewport;
        this.moduleHeader = moduleHeader;
        this.moduleViewport = moduleViewport;
        this.search = search;
        this.settingsToggle = settingsToggle;
        this.settingsPanel = settingsPanel;
        this.closeSettings = closeSettings;
        this.guiKey = guiKey;
        this.moduleKey = moduleKey;
        this.settingsViewport = settingsViewport;
        this.profileButton = profileButton;
        this.profilePanel = profilePanel;
        this.profileName = profileName;
        this.profileViewport = profileViewport;
        this.profileClose = profileClose;
        this.profileLoad = profileLoad;
        this.profileSave = profileSave;
        this.profileCreate = profileCreate;
        this.profileRename = profileRename;
        this.profileDelete = profileDelete;
        this.pageTabRows = Collections.unmodifiableList(pageTabRows);
        this.categoryRows = Collections.unmodifiableList(categoryRows);
        this.moduleRows = Collections.unmodifiableList(moduleRows);
        this.profileRows = Collections.unmodifiableList(profileRows);
        this.settingRows = Collections.unmodifiableList(settingRows);
    }

    public static ClickGuiLayout compute(int screenWidth, int screenHeight,
                                         int categoryCount, int moduleCount, int settingCount,
                                         int categoryScroll, int moduleScroll, int settingScroll,
                                         boolean settingsOpen, NarrowPage requestedPage) {
        return compute(screenWidth, screenHeight, categoryCount, moduleCount, settingCount,
                categoryScroll, moduleScroll, settingScroll, settingsOpen, requestedPage,
                false, 0, 0);
    }

    public static ClickGuiLayout compute(int screenWidth, int screenHeight,
                                         int categoryCount, int moduleCount, int settingCount,
                                         int categoryScroll, int moduleScroll, int settingScroll,
                                         boolean settingsOpen, NarrowPage requestedPage,
                                         boolean profilesOpen, int profileScroll, int profileCount) {
        int safeWidth = Math.max(1, screenWidth);
        int safeHeight = Math.max(1, screenHeight);
        int margin = Math.min(12, Math.max(2, Math.min(safeWidth, safeHeight) / 30));
        int panelWidth = Math.max(1, Math.min(940, safeWidth - margin * 2));
        int panelHeight = Math.max(1, Math.min(620, safeHeight - margin * 2));
        int px = Math.max(0, (safeWidth - panelWidth) / 2);
        int py = Math.max(0, (safeHeight - panelHeight) / 2);
        Rect panel = new Rect(px, py, panelWidth, panelHeight);
        Rect header = new Rect(px, py, panelWidth, Math.min(42, panelHeight));
        int profileButtonX = Math.max(px + 2, panel.right() - 212);
        Rect profileButton = new Rect(profileButtonX, py + 9,
                Math.max(0, Math.min(52, panel.right() - 12 - profileButtonX)), 24);
        Mode mode = panelWidth >= 780 ? Mode.WIDE : panelWidth >= 560 ? Mode.MEDIUM : Mode.NARROW;
        NarrowPage page = requestedPage == null ? NarrowPage.MODULES : requestedPage;

        Rect pageTabs = empty(px, py + 45);
        List<Rect> pageTabRows = new ArrayList<Rect>();
        Rect categories = empty(px, py);
        Rect moduleHeader = empty(px, py);
        Rect modules = empty(px, py);
        Rect search = empty(px, py);
        Rect settingsToggle = empty(px, py);
        Rect settings = empty(px, py);
        Rect closeSettings = empty(px, py);
        Rect profilePanel = empty(px, py);
        Rect profileName = empty(px, py);
        Rect profileViewport = empty(px, py);
        Rect profileClose = empty(px, py);
        Rect profileLoad = empty(px, py);
        Rect profileSave = empty(px, py);
        Rect profileCreate = empty(px, py);
        Rect profileRename = empty(px, py);
        Rect profileDelete = empty(px, py);

        int bodyTop = Math.min(panel.bottom(), py + (mode == Mode.NARROW ? 78 : 52));
        int bodyBottom = Math.max(bodyTop, panel.bottom() - 12);
        int bodyHeight = Math.max(0, bodyBottom - bodyTop);

        if (mode == Mode.NARROW) {
            pageTabs = new Rect(px + 10, py + 46, Math.max(0, panelWidth - 20), 24);
            int tabWidth = pageTabs.width / 3;
            for (int i = 0; i < 3; i++) {
                int x = pageTabs.x + i * tabWidth;
                int width = i == 2 ? pageTabs.right() - x : tabWidth;
                pageTabRows.add(new Rect(x, pageTabs.y, width, pageTabs.height));
            }
            int x = px + 10;
            int width = Math.max(0, panelWidth - 20);
            if (page == NarrowPage.CATEGORIES) {
                categories = new Rect(x, bodyTop, width, bodyHeight);
            } else if (page == NarrowPage.MODULES) {
                moduleHeader = new Rect(x, bodyTop, width, 28);
                search = searchRect(moduleHeader, 130);
                modules = new Rect(x, Math.min(bodyBottom, bodyTop + 34),
                        width, Math.max(0, bodyHeight - 34));
            } else {
                settings = new Rect(x, bodyTop, width, bodyHeight);
            }
        } else {
            int navWidth = mode == Mode.WIDE ? 142 : 112;
            categories = new Rect(px + 10, bodyTop, navWidth, bodyHeight);
            int contentX = categories.right() + 10;
            int contentWidth = Math.max(0, panel.right() - contentX - 10);
            settingsToggle = mode == Mode.MEDIUM
                    ? new Rect(panel.right() - 84, py + 9, 72, 24) : empty(px, py);

            if (mode == Mode.WIDE) {
                int listWidth = Math.min(290, Math.max(220, contentWidth * 43 / 100));
                moduleHeader = new Rect(contentX, bodyTop, listWidth, 28);
                search = searchRect(moduleHeader, 145);
                modules = new Rect(contentX, Math.min(bodyBottom, bodyTop + 34),
                        listWidth, Math.max(0, bodyHeight - 34));
                int settingsX = contentX + listWidth + 10;
                settings = new Rect(settingsX, bodyTop,
                        Math.max(0, panel.right() - settingsX - 10), bodyHeight);
            } else {
                moduleHeader = new Rect(contentX, bodyTop, contentWidth, 28);
                search = searchRect(moduleHeader, 145);
                modules = new Rect(contentX, Math.min(bodyBottom, bodyTop + 34),
                        contentWidth, Math.max(0, bodyHeight - 34));
                if (settingsOpen) {
                    int drawerWidth = Math.min(contentWidth, Math.max(210, contentWidth * 64 / 100));
                    settings = new Rect(panel.right() - 10 - drawerWidth, bodyTop, drawerWidth, bodyHeight);
                    closeSettings = new Rect(settings.right() - 28, settings.y + 8, 20, 20);
                    modules = new Rect(modules.x, modules.y,
                            Math.max(0, settings.x - modules.x - 8), modules.height);
                }
            }
        }

        Rect categoryViewport = mode == Mode.NARROW && page != NarrowPage.CATEGORIES
                ? empty(categories.x, categories.y) : categories;
        Rect moduleViewport = mode == Mode.NARROW && page != NarrowPage.MODULES
                ? empty(modules.x, modules.y) : modules;
        List<Rect> categoryRows = buildRows(categoryViewport, categoryCount, categoryScroll, 29);
        List<Rect> moduleRows = buildRows(moduleViewport, moduleCount, moduleScroll,
                mode == Mode.NARROW ? 34 : 31);

        Rect guiKey = empty(settings.x, settings.y);
        Rect moduleKey = empty(settings.x, settings.y);
        Rect settingsViewport = empty(settings.x, settings.y);
        if (!settings.isEmpty()) {
            if (mode == Mode.NARROW) {
                guiKey = new Rect(settings.x, settings.y + 4, settings.width, 25);
                moduleKey = new Rect(settings.x, settings.y + 34, settings.width, 25);
                settingsViewport = new Rect(settings.x, Math.min(settings.bottom(), settings.y + 68),
                        settings.width, Math.max(0, settings.bottom() - (settings.y + 68)));
            } else {
                int inset = 12;
                guiKey = new Rect(settings.x + inset, settings.y + 39,
                        Math.max(0, settings.width - inset * 2), 25);
                moduleKey = new Rect(settings.x + inset, settings.y + 70,
                        Math.max(0, settings.width - inset * 2), 25);
                settingsViewport = new Rect(settings.x + inset, Math.min(settings.bottom(), settings.y + 106),
                        Math.max(0, settings.width - inset * 2),
                        Math.max(0, settings.bottom() - (settings.y + 118)));
            }
        }
        List<Rect> profileRows = new ArrayList<Rect>();
        if (profilesOpen) {
            int modalWidth = Math.min(460, Math.max(0, panel.width - 20));
            int modalHeight = Math.min(360, Math.max(0, panel.height - 20));
            int modalX = panel.x + (panel.width - modalWidth) / 2;
            int modalY = panel.y + (panel.height - modalHeight) / 2;
            profilePanel = new Rect(modalX, modalY, modalWidth, modalHeight);
            profileClose = new Rect(profilePanel.right() - 30, profilePanel.y + 8, 22, 22);
            profileName = new Rect(modalX + 14, modalY + 42, Math.max(0, modalWidth - 28), 25);
            profileViewport = new Rect(modalX + 14, modalY + 76, Math.max(0, modalWidth - 28),
                    Math.max(0, modalHeight - 146));
            profileRows = buildRows(profileViewport, profileCount, profileScroll, 27);
            int gap = 5;
            int buttonWidth = Math.max(0, (modalWidth - 28 - gap * 2) / 3);
            int firstY = profilePanel.bottom() - 62;
            profileLoad = new Rect(modalX + 14, firstY, buttonWidth, 24);
            profileSave = new Rect(profileLoad.right() + gap, firstY, buttonWidth, 24);
            profileCreate = new Rect(profileSave.right() + gap, firstY, buttonWidth, 24);
            profileRename = new Rect(modalX + 14, firstY + 29, buttonWidth, 24);
            profileDelete = new Rect(profileRename.right() + gap, firstY + 29, buttonWidth, 24);
        }
        List<SettingRow> settingRows = buildSettingRows(settingsViewport, settingCount, settingScroll, 32);
        return new ClickGuiLayout(mode, page, panel, header, pageTabs, categoryViewport,
                moduleHeader, moduleViewport, search, settingsToggle, settings, closeSettings,
                guiKey, moduleKey, settingsViewport, profileButton, profilePanel, profileName,
                profileViewport, profileClose, profileLoad, profileSave, profileCreate, profileRename,
                profileDelete, pageTabRows, categoryRows, moduleRows, profileRows, settingRows);
    }

    private static Rect searchRect(Rect header, int preferredWidth) {
        int width = Math.min(preferredWidth, header.width);
        return new Rect(header.right() - width, header.y + 2, width, Math.max(0, header.height - 4));
    }

    private static Rect empty(int x, int y) { return new Rect(x, y, 0, 0); }

    private static List<Rect> buildRows(Rect viewport, int count, int scroll, int rowHeight) {
        List<Rect> result = new ArrayList<Rect>();
        int visible = viewport.isEmpty() ? 0 : viewport.height / rowHeight;
        int first = Math.max(0, Math.min(scroll, Math.max(0, count - visible)));
        int end = Math.min(count, first + visible);
        for (int i = first; i < end; i++) {
            int y = viewport.y + (i - first) * rowHeight;
            result.add(new Rect(viewport.x, y, viewport.width,
                    Math.max(0, Math.min(rowHeight, viewport.bottom() - y))));
        }
        return result;
    }

    private static List<SettingRow> buildSettingRows(Rect viewport, int count, int scroll, int rowHeight) {
        List<SettingRow> result = new ArrayList<SettingRow>();
        int visible = viewport.isEmpty() ? 0 : viewport.height / rowHeight;
        int first = Math.max(0, Math.min(scroll, Math.max(0, count - visible)));
        int end = Math.min(count, first + visible);
        for (int i = first; i < end; i++) {
            int y = viewport.y + (i - first) * rowHeight;
            Rect row = new Rect(viewport.x, y, viewport.width,
                    Math.max(0, Math.min(rowHeight, viewport.bottom() - y)));
            int buttonWidth = Math.min(24, row.width / 4);
            Rect decrement = new Rect(row.x, y + 8, buttonWidth, 20);
            Rect increment = new Rect(Math.max(row.x, row.right() - buttonWidth), y + 8, buttonWidth, 20);
            Rect value = new Rect(decrement.right() + 4, y + 8,
                    Math.max(0, increment.x - decrement.right() - 8), 20);
            result.add(new SettingRow(row, value, decrement, increment));
        }
        return result;
    }
}
