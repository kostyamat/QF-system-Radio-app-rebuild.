package com.qf.skin.manager.config;

import com.qf.skin.manager.util.C0251L;

/* JADX INFO: loaded from: classes.dex */
public class SkinConfig {
    public static final int CUSTOM_STYLE1 = 0;
    public static final int CUSTOM_STYLE2 = 1;
    public static final int CUSTOM_STYLE3 = 2;
    public static final int CUSTOM_STYLE4 = 3;
    public static final String CUSTOM_THEME_STYLE_SYS = "persist.sys.custom.theme";
    public static final String DISPLAY_THEME = "display_theme";
    public static final String UI_NIGHT_MODE = "ui_night_mode";
    public static boolean useSkinLib = true;

    public static void setDebug(boolean z) {
        C0251L.setDEBUG(z);
    }

    public static void setInfoDebug(boolean z) {
        C0251L.setInfoDEBUG(z);
    }
}

