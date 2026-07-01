package com.qf.clientsdk.utils;

import android.os.SystemProperties;

/* JADX INFO: loaded from: classes.dex */
public class SystemPropUtil {
    public static String getString(String str) {
        return SystemProperties.get(str);
    }

    public static String getString(String str, String str2) {
        return SystemProperties.get(str, str2);
    }

    public static int getInt(String str, int i) {
        return SystemProperties.getInt(str, i);
    }

    public static long getInt(String str, long j) {
        return SystemProperties.getLong(str, j);
    }

    public static boolean getBoolean(String str, boolean z) {
        return SystemProperties.getBoolean(str, z);
    }

    public static void setProperties(String str, String str2) {
        SystemProperties.set(str, str2);
    }
}

