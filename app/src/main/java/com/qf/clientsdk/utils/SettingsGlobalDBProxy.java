package com.qf.clientsdk.utils;

import android.content.Context;
import android.provider.Settings;

/* JADX INFO: loaded from: classes.dex */
public class SettingsGlobalDBProxy {
    private static SettingsGlobalDBProxy instance;
    private Context context;

    public static SettingsGlobalDBProxy getInstance() {
        if (instance == null) {
            instance = new SettingsGlobalDBProxy();
        }
        return instance;
    }

    public void initContext(Context context) {
        this.context = context;
    }

    public void putInt(String str, int i) {
        Settings.Global.putInt(this.context.getContentResolver(), str, i);
    }

    public void putString(String str, String str2) {
        Settings.Global.putString(this.context.getContentResolver(), str, str2);
    }

    public void putFloat(String str, float f) {
        Settings.Global.putFloat(this.context.getContentResolver(), str, f);
    }

    public void putLong(String str, long j) {
        Settings.Global.putLong(this.context.getContentResolver(), str, j);
    }

    public int getInt(String str, int i) {
        return Settings.Global.getInt(this.context.getContentResolver(), str, i);
    }

    public String getString(String str) {
        return Settings.Global.getString(this.context.getContentResolver(), str);
    }

    public String getString(String str, String str2) {
        try {
            String string = Settings.Global.getString(this.context.getContentResolver(), str);
            return string == null ? str2 : string;
        } catch (Exception unused) {
            return str2;
        }
    }

    public float getFloat(String str, float f) {
        return Settings.Global.getFloat(this.context.getContentResolver(), str, f);
    }

    public long getLong(String str, long j) {
        return Settings.Global.getLong(this.context.getContentResolver(), str, j);
    }
}

