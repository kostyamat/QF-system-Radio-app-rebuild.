package com.qf.skin.manager.hooks;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.Display;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public class ResourcesHooks {
    public static void hookResources(Context context, Resources resources) {
        try {
            Log.d("TTTT", "--hookAppResources--" + resources + " origin=" + context.getResources());
            Field declaredField = context.getClass().getDeclaredField("mResources");
            declaredField.setAccessible(true);
            declaredField.set(context, resources);
            Log.d("TTTT", "--end hookAppResources--" + context.getResources());
            Field declaredField2 = context.getClass().getDeclaredField("mPackageInfo");
            declaredField2.setAccessible(true);
            Object obj = declaredField2.get(context);
            Log.d("TTTT", "--hook loadedApk--" + obj);
            Field declaredField3 = obj.getClass().getDeclaredField("mResources");
            declaredField3.setAccessible(true);
            declaredField3.set(obj, resources);
            Field declaredField4 = obj.getClass().getDeclaredField("mResources");
            declaredField4.setAccessible(true);
            Log.d("TTTT", "--end hook loadapk resources--" + declaredField4.get(obj));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void hookAppCompatActivityResources(AppCompatActivity appCompatActivity) {
        try {
            Resources resources = appCompatActivity.getResources();
            Field declaredField = resources.getClass().getDeclaredField("mResourcesImpl");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(resources);
            Resources resources2 = appCompatActivity.getResources();
            SkinResouces skinResouces = new SkinResouces(appCompatActivity.getAssets(), resources2.getDisplayMetrics(), resources2.getConfiguration());
            Field declaredField2 = Resources.class.getDeclaredField("mResourcesImpl");
            declaredField2.setAccessible(true);
            declaredField2.set(skinResouces, obj);
            Field declaredField3 = AppCompatActivity.class.getDeclaredField("mResources");
            declaredField3.setAccessible(true);
            declaredField3.set(appCompatActivity, skinResouces);
            Log.d("TTTT", "--end hookAppCompatActivityResources--" + appCompatActivity.getResources());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void hookActivityResources(Activity activity) {
        try {
            Resources resources = activity.getResources();
            Field declaredField = resources.getClass().getDeclaredField("mResourcesImpl");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(resources);
            Resources resources2 = activity.getResources();
            SkinResouces skinResouces = new SkinResouces(activity.getAssets(), resources2.getDisplayMetrics(), resources2.getConfiguration());
            Field declaredField2 = Resources.class.getDeclaredField("mResourcesImpl");
            declaredField2.setAccessible(true);
            declaredField2.set(skinResouces, obj);
            Field declaredField3 = ContextThemeWrapper.class.getDeclaredField("mResources");
            declaredField3.setAccessible(true);
            declaredField3.set(activity, skinResouces);
            Log.d("TTTT", "--end hookActivityResources--" + activity.getResources());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateResourcesConfig(Context context, Configuration configuration) {
        try {
            Resources resources = context.getResources();
            Field declaredField = Resources.class.getDeclaredField("mResourcesImpl");
            declaredField.setAccessible(true);
            Object resourcesImpl = declaredField.get(resources);
            DisplayMetrics displayMetrics = new DisplayMetrics();
            Display defaultDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
            if (defaultDisplay != null) {
                defaultDisplay.getMetrics(displayMetrics);
            } else {
                displayMetrics.setToDefaults();
            }
            Object displayAdjustments = resourcesImpl.getClass().getMethod("getDisplayAdjustments").invoke(resourcesImpl);
            Object compatibilityInfo = displayAdjustments.getClass().getMethod("getCompatibilityInfo").invoke(displayAdjustments);
            resourcesImpl.getClass().getMethod("updateConfiguration", Configuration.class, DisplayMetrics.class, compatibilityInfo.getClass()).invoke(resourcesImpl, configuration, displayMetrics, compatibilityInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void releaseResourceCache(Context context) {
        try {
            Resources resources = context.getResources();
            Field declaredField = Resources.class.getDeclaredField("mResourcesImpl");
            declaredField.setAccessible(true);
            Class.forName("android.content.res.ResourcesImpl").getMethod("clearAllCaches", new Class[0]).invoke(declaredField.get(resources), new Object[0]);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

