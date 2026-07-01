package com.qf.skin.manager.base;

import android.app.UiModeManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import com.qf.skin.manager.hooks.ResourcesHooks;
import com.qf.skin.manager.interfaces.ISkinUpdate;
import com.qf.skin.manager.loader.SkinInflaterFactory2;
import com.qf.skin.manager.loader.SkinLayoutInflater;
import com.qf.skin.manager.loader.SkinManager;

/* JADX INFO: loaded from: classes.dex */
public class SkinWindow extends ContextWrapper implements ISkinUpdate {
    Context appContext;
    Context baseContext;
    private ISkinUpdate iSkinUpdate;
    private SkinLayoutInflater mSkinLayoutInflater;
    private SkinInflaterFactory2 skinInflaterFactory;
    private int viewCount;
    private boolean viewOnlyInflateOneTime;

    public SkinWindow(Context context, boolean z) {
        super(null);
        this.viewCount = 0;
        this.appContext = null;
        this.baseContext = null;
        this.viewOnlyInflateOneTime = false;
        this.viewOnlyInflateOneTime = z;
        this.appContext = context.getApplicationContext();
        try {
            this.baseContext = context.createPackageContext(context.getPackageName(), 1);
            attachBaseContext(this.baseContext);
            this.skinInflaterFactory = new SkinInflaterFactory2();
            this.mSkinLayoutInflater = new SkinLayoutInflater(this.appContext);
            this.mSkinLayoutInflater.setFactory2(this.skinInflaterFactory);
            SkinManager.getInstance().windowAttach(this);
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException("skinWindow create fail:" + e);
        }
    }

    public LayoutInflater getLayoutInflater() {
        return this.mSkinLayoutInflater;
    }

    private void addView_() {
        this.viewCount++;
        if (this.viewOnlyInflateOneTime || this.viewCount != 1) {
            return;
        }
        SkinManager.getInstance().windowAttach(this);
    }

    private void removeView_(View view) {
        this.viewCount--;
        if (this.viewOnlyInflateOneTime) {
            return;
        }
        this.skinInflaterFactory.removeViewString(view);
        if (this.viewCount == 0) {
            SkinManager.getInstance().windowdetach(this);
        }
    }

    public void addView(View view, WindowManager.LayoutParams layoutParams) {
        ((WindowManager) getSystemService("window")).addView(view, layoutParams);
        addView_();
    }

    public void removeView(View view) {
        ((WindowManager) getSystemService("window")).removeView(view);
        removeView_(view);
    }

    public void removeViewImmediate(View view) {
        ((WindowManager) getSystemService("window")).removeViewImmediate(view);
        removeView_(view);
    }

    public void updateViewLayout(View view, WindowManager.LayoutParams layoutParams) {
        ((WindowManager) getSystemService("window")).updateViewLayout(view, layoutParams);
    }

    @Override // com.qf.skin.manager.interfaces.ISkinUpdate
    public void onThemeUpdate(boolean z) {
        changeRes();
        this.skinInflaterFactory.applySkin();
        ISkinUpdate iSkinUpdate = this.iSkinUpdate;
        if (iSkinUpdate != null) {
            iSkinUpdate.onThemeUpdate(z);
        }
    }

    private void changeRes() {
        Configuration configuration = this.baseContext.getResources().getConfiguration();
        Log.d("TTT", "-----onThemeUpdate--------" + configuration);
        boolean z = ((UiModeManager) this.appContext.getSystemService(UiModeManager.class)).getNightMode() == 1;
        if (((configuration.uiMode & 32) != 32) == ((configuration.uiMode & 16) == 16)) {
            if (z) {
                configuration.uiMode &= -33;
                configuration.uiMode |= 16;
            } else {
                configuration.uiMode |= 32;
                configuration.uiMode &= -17;
            }
            Log.d("TTT", "-----force update--------" + configuration);
        }
        Log.d("SkinWindow", "-----onThemeUpdate---baseContext-" + configuration);
        if (this.appContext != null) {
            Log.d("SkinWindow", "-----onThemeUpdate --appContext--" + this.appContext.getResources().getConfiguration());
            ResourcesHooks.updateResourcesConfig(this.appContext, configuration);
        }
    }

    public boolean mayBeChangeRotation() {
        if (this.baseContext.getResources().getConfiguration().orientation == this.appContext.getResources().getConfiguration().orientation) {
            return false;
        }
        changeRes();
        return true;
    }

    public void setOnSkinUpdate(ISkinUpdate iSkinUpdate) {
        this.iSkinUpdate = iSkinUpdate;
    }
}

