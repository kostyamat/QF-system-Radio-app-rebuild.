package com.qf.skin.manager.util;

import android.util.Log;

/* JADX INFO: renamed from: com.qf.skin.manager.util.L */
/* JADX INFO: loaded from: classes.dex */
public class C0251L {
    public static boolean DEBUG = true;
    public static boolean INFO_LEVEL_DEBUG = false;
    private static final String LINE = "________________________________________________________";
    private static final String TAG = "SkinLoader";

    private C0251L() {
        throw new AssertionError();
    }

    public static void setDEBUG(boolean z) {
        DEBUG = z;
    }

    public static void setInfoDEBUG(boolean z) {
        INFO_LEVEL_DEBUG = z;
    }

    /* JADX INFO: renamed from: i */
    public static void m12i(String str) {
        if (DEBUG && INFO_LEVEL_DEBUG) {
            Log.i(TAG, LINE);
            Log.i(TAG, str);
        }
    }

    /* JADX INFO: renamed from: d */
    public static void m8d(String str) {
        if (DEBUG) {
            Log.d(TAG, LINE);
            Log.d(TAG, str);
        }
    }

    /* JADX INFO: renamed from: w */
    public static void m14w(String str) {
        if (DEBUG) {
            Log.w(TAG, LINE);
            Log.w(TAG, str);
        }
    }

    /* JADX INFO: renamed from: e */
    public static void m10e(String str) {
        if (DEBUG) {
            Log.e(TAG, LINE);
            Log.e(TAG, str);
        }
    }

    /* JADX INFO: renamed from: i */
    public static void m13i(String str, String str2) {
        if (DEBUG) {
            Log.i(str, LINE);
            Log.i(str, str2);
        }
    }

    /* JADX INFO: renamed from: d */
    public static void m9d(String str, String str2) {
        if (DEBUG) {
            Log.d(str, LINE);
            Log.d(str, str2);
        }
    }

    /* JADX INFO: renamed from: w */
    public static void m15w(String str, String str2) {
        if (DEBUG) {
            Log.w(str, LINE);
            Log.w(str, str2);
        }
    }

    /* JADX INFO: renamed from: e */
    public static void m11e(String str, String str2) {
        if (DEBUG) {
            Log.e(str, LINE);
            Log.e(str, str2);
        }
    }
}

