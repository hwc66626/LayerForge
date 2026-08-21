/*
 * Decompiled with CFR 0.152.
 */
package com.layerforge.layerspace.client;

public final class UIConstants {
    public static final int COLOR_PRIMARY = -11891479;
    public static final int COLOR_SECONDARY = -11483016;
    public static final int COLOR_WARNING = -14592;
    public static final int COLOR_ERROR = -43691;
    public static final int COLOR_INFO = -16733492;
    public static final int COLOR_ACCENT = -32576;
    public static final int COLOR_BG_PANEL = -1072689131;
    public static final int COLOR_BG_DARK = -15198177;
    public static final int COLOR_BG_TOOLBAR = -534633936;
    public static final int COLOR_BG_HOVER = 0x40FFFFFF;
    public static final int COLOR_TEXT = -1;
    public static final int COLOR_TEXT_DIM = -5592406;
    public static final int COLOR_TEXT_TITLE = -8080;
    public static final int COLOR_BORDER = -12961206;
    public static final int COLOR_BORDER_SEL = -8080;
    public static final int COLOR_BORDER_HOVER = -7697665;
    public static final int SPACING_S = 4;
    public static final int SPACING_M = 8;
    public static final int SPACING_L = 16;
    public static final int SPACING_XL = 24;
    public static final int FONT_TITLE = 12;
    public static final int FONT_BODY = 9;
    public static final int FONT_CAPTION = 8;
    public static final int NODE_WIDTH = 140;
    public static final int NODE_HEIGHT = 60;
    public static final int HEADER_HEIGHT = 18;
    public static final int GRID_SIZE = 20;
    public static final int BTN_WIDTH = 90;
    public static final int BTN_HEIGHT = 20;
    public static final int HUD_OFFSET_X = 6;
    public static final int HUD_OFFSET_Y = 6;
    public static final int HUD_WIDTH = 220;
    public static final int HUD_LINE_HEIGHT = 11;
    public static final String MSG_PREFIX = "\u00a7e[LayerForge] ";
    public static final String MSG_SUCCESS = "\u00a7a";
    public static final String MSG_ERROR = "\u00a7c";
    public static final String MSG_INFO = "\u00a7b";
    public static final String MSG_DIM = "\u00a77";
    public static final String MSG_WARN = "\u00a76";

    private UIConstants() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String formatMessage(String prefix, String message) {
        return prefix + message;
    }

    public static String formatKeyHint(String key, String desc) {
        return MSG_DIM + key + " \u00a7r" + desc;
    }
}

