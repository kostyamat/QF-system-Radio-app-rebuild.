package com.qf.skin.manager.hooks;

import android.content.res.AssetManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.SystemProperties;
import android.util.DisplayMetrics;
import com.qf.skin.manager.config.SkinConfig;
import com.qf.skin.manager.loader.SkinManager;

/* JADX INFO: loaded from: classes.dex */
public class SkinResouces extends Resources {
    private String TAG;

    public SkinResouces(AssetManager assetManager, DisplayMetrics displayMetrics, Configuration configuration) {
        super(assetManager, displayMetrics, configuration);
        this.TAG = SkinResouces.class.getSimpleName();
    }

    @Override // android.content.res.Resources
    public Drawable getDrawable(int i) throws Resources.NotFoundException {
        int identifier;
        int i2 = SystemProperties.getInt(SkinConfig.CUSTOM_THEME_STYLE_SYS, 0);
        if (i2 != 0 && (identifier = getIdentifier(getNewResName(i, i2), "drawable", SkinManager.getInstance().getSkinPackageName())) > 0) {
            return super.getDrawable(identifier);
        }
        return super.getDrawable(i);
    }

    @Override // android.content.res.Resources
    public Drawable getDrawable(int i, Resources.Theme theme) throws Resources.NotFoundException {
        int identifier;
        int i2 = SystemProperties.getInt(SkinConfig.CUSTOM_THEME_STYLE_SYS, 0);
        if (i2 != 0 && (identifier = getIdentifier(getNewResName(i, i2), "drawable", SkinManager.getInstance().getSkinPackageName())) > 0) {
            return super.getDrawable(identifier, theme);
        }
        return super.getDrawable(i, theme);
    }

    @Override // android.content.res.Resources
    public int getColor(int i, Resources.Theme theme) throws Resources.NotFoundException {
        int identifier;
        int i2 = SystemProperties.getInt(SkinConfig.CUSTOM_THEME_STYLE_SYS, 0);
        if (i2 != 0 && (identifier = getIdentifier(getNewResName(i, i2), "color", SkinManager.getInstance().getSkinPackageName())) > 0) {
            return super.getColor(identifier, theme);
        }
        return super.getColor(i, theme);
    }

    @Override // android.content.res.Resources
    public int getColor(int i) throws Resources.NotFoundException {
        int identifier;
        int i2 = SystemProperties.getInt(SkinConfig.CUSTOM_THEME_STYLE_SYS, 0);
        if (i2 != 0 && (identifier = getIdentifier(getNewResName(i, i2), "color", SkinManager.getInstance().getSkinPackageName())) > 0) {
            return super.getColor(identifier);
        }
        return super.getColor(i);
    }

    @Override // android.content.res.Resources
    public ColorStateList getColorStateList(int i) throws Resources.NotFoundException {
        int identifier;
        int i2 = SystemProperties.getInt(SkinConfig.CUSTOM_THEME_STYLE_SYS, 0);
        if (i2 != 0 && (identifier = getIdentifier(getNewResName(i, i2), "color", SkinManager.getInstance().getSkinPackageName())) > 0) {
            return super.getColorStateList(identifier);
        }
        return super.getColorStateList(i);
    }

    @Override // android.content.res.Resources
    public ColorStateList getColorStateList(int i, Resources.Theme theme) throws Resources.NotFoundException {
        int identifier;
        int i2 = SystemProperties.getInt(SkinConfig.CUSTOM_THEME_STYLE_SYS, 0);
        if (i2 != 0 && (identifier = getIdentifier(getNewResName(i, i2), "color", SkinManager.getInstance().getSkinPackageName())) > 0) {
            return super.getColorStateList(identifier, theme);
        }
        return super.getColorStateList(i, theme);
    }

    private String getNewResName(int i, int i2) {
        String resourceEntryName = getResourceEntryName(i);
        if (resourceEntryName.contains("_style")) {
            return resourceEntryName;
        }
        String str = resourceEntryName + "_style2";
        if (i2 == 2) {
            return resourceEntryName + "_style3";
        }
        if (i2 != 3) {
            return str;
        }
        return resourceEntryName + "_style4";
    }
}

