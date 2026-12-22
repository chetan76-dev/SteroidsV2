package com.steroidsv2.client.gui;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ClickGuiLayoutTest {
    @Test
    public void wideLayoutKeepsColumnsAndControlsInsidePanel() {
        ClickGuiLayout layout = layout(1280, 720, false, ClickGuiLayout.NarrowPage.MODULES);

        assertEquals(ClickGuiLayout.Mode.WIDE, layout.mode);
        assertInside(layout.panel, layout.header);
        assertInside(layout.panel, layout.categoryViewport);
        assertInside(layout.panel, layout.moduleViewport);
        assertInside(layout.panel, layout.settingsPanel);
        assertInside(layout.moduleHeader, layout.search);
        assertInside(layout.settingsPanel, layout.guiKey);
        assertInside(layout.settingsPanel, layout.moduleKey);
        assertInside(layout.settingsPanel, layout.settingsViewport);
        assertRowsInside(layout.categoryViewport, layout.categoryRows);
        assertRowsInside(layout.moduleViewport, layout.moduleRows);
        for (ClickGuiLayout.SettingRow row : layout.settingRows) {
            assertInside(layout.settingsViewport, row.row);
            assertInside(row.row, row.decrement);
            assertInside(row.row, row.increment);
            assertInside(row.row, row.value);
        }
    }

    @Test
    public void mediumDrawerReservesModuleHitAreaAndStaysInPanel() {
        ClickGuiLayout closed = layout(700, 600, false, ClickGuiLayout.NarrowPage.MODULES);
        ClickGuiLayout open = layout(700, 600, true, ClickGuiLayout.NarrowPage.MODULES);

        assertEquals(ClickGuiLayout.Mode.MEDIUM, open.mode);
        assertTrue(open.moduleViewport.width < closed.moduleViewport.width);
        assertInside(open.panel, open.settingsPanel);
        assertInside(open.panel, open.settingsToggle);
        assertInside(open.settingsPanel, open.closeSettings);
        assertInside(open.settingsPanel, open.settingsViewport);
        for (ClickGuiLayout.Rect row : open.moduleRows) assertInside(open.moduleViewport, row);
    }

    @Test
    public void narrowPagesExposeOnlyTheSelectedAreaAndTabs() {
        ClickGuiLayout categories = layout(480, 360, false, ClickGuiLayout.NarrowPage.CATEGORIES);
        ClickGuiLayout modules = layout(480, 360, false, ClickGuiLayout.NarrowPage.MODULES);
        ClickGuiLayout settings = layout(480, 360, false, ClickGuiLayout.NarrowPage.SETTINGS);

        assertEquals(ClickGuiLayout.Mode.NARROW, categories.mode);
        assertEquals(3, categories.pageTabRows.size());
        assertTrue(!categories.categoryViewport.isEmpty());
        assertTrue(modules.categoryViewport.isEmpty());
        assertTrue(!modules.moduleViewport.isEmpty());
        assertTrue(settings.moduleViewport.isEmpty());
        assertTrue(!settings.settingsPanel.isEmpty());
        assertInside(settings.settingsPanel, settings.guiKey);
        assertInside(settings.settingsPanel, settings.moduleKey);
        assertInside(settings.settingsPanel, settings.settingsViewport);
    }

    @Test
    public void scrollingRowsRemainClippedAndUseSharedControlBounds() {
        ClickGuiLayout layout = ClickGuiLayout.compute(900, 650, 8, 60, 40,
                3, 15, 7, true, ClickGuiLayout.NarrowPage.MODULES);

        assertRowsInside(layout.categoryViewport, layout.categoryRows);
        assertRowsInside(layout.moduleViewport, layout.moduleRows);
        assertRowsInside(layout.settingsViewport, settingRowRects(layout));
        if (!layout.settingRows.isEmpty()) {
            ClickGuiLayout.SettingRow first = layout.settingRows.get(0);
            assertInside(first.row, first.decrement);
            assertInside(first.row, first.increment);
            assertInside(first.row, first.value);
        }
    }


    @Test
    public void profileDialogControlsShareClippedPanelGeometry() {
        ClickGuiLayout layout = ClickGuiLayout.compute(1280, 720, 8, 40, 12,
                0, 0, 0, false, ClickGuiLayout.NarrowPage.MODULES, true, 2, 9);

        assertInside(layout.panel, layout.profileButton);
        assertInside(layout.panel, layout.profilePanel);
        assertInside(layout.profilePanel, layout.profileName);
        assertInside(layout.profilePanel, layout.profileViewport);
        assertInside(layout.profilePanel, layout.profileClose);
        assertInside(layout.profilePanel, layout.profileLoad);
        assertInside(layout.profilePanel, layout.profileSave);
        assertInside(layout.profilePanel, layout.profileCreate);
        assertInside(layout.profilePanel, layout.profileRename);
        assertInside(layout.profilePanel, layout.profileDelete);
        assertRowsInside(layout.profileViewport, layout.profileRows);
    }

    private static ClickGuiLayout layout(int width, int height, boolean settingsOpen,
                                         ClickGuiLayout.NarrowPage page) {
        return ClickGuiLayout.compute(width, height, 8, 60, 40, 0, 0, 0, settingsOpen, page);
    }

    private static java.util.List<ClickGuiLayout.Rect> settingRowRects(ClickGuiLayout layout) {
        java.util.List<ClickGuiLayout.Rect> rows = new java.util.ArrayList<ClickGuiLayout.Rect>();
        for (ClickGuiLayout.SettingRow row : layout.settingRows) rows.add(row.row);
        return rows;
    }

    private static void assertRowsInside(ClickGuiLayout.Rect viewport,
                                         java.util.List<ClickGuiLayout.Rect> rows) {
        for (ClickGuiLayout.Rect row : rows) assertInside(viewport, row);
    }

    private static void assertInside(ClickGuiLayout.Rect outer, ClickGuiLayout.Rect inner) {
        assertTrue("inner rect must not escape the parent viewport",
                inner.x >= outer.x && inner.y >= outer.y
                        && inner.right() <= outer.right() && inner.bottom() <= outer.bottom());
    }
}
