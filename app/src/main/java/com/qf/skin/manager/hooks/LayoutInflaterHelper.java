package com.qf.skin.manager.hooks;

import android.util.Log;
import android.view.LayoutInflater;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public class LayoutInflaterHelper {
    public static void hookLayoutInflaterFactory(LayoutInflater layoutInflater, LayoutInflater.Factory factory) {
        try {
            Field declaredField = LayoutInflater.class.getDeclaredField("mFactory");
            declaredField.setAccessible(true);
            declaredField.set(layoutInflater, factory);
        } catch (Exception e) {
            Log.e("TTTT", "forceSetFactory2 Could not find field 'mFactory2' on class " + LayoutInflater.class.getName() + "; inflation may have unexpected results.", e);
        }
    }
}

