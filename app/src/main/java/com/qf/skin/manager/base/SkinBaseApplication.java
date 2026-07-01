package com.qf.skin.manager.base;

import android.app.Application;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import com.qf.skin.manager.config.SkinConfig;
import com.qf.skin.manager.entity.SkinAttr;
import com.qf.skin.manager.loader.SkinManager;
import java.util.HashMap;
import java.util.function.BiConsumer;

/* JADX INFO: loaded from: classes.dex */
public abstract class SkinBaseApplication extends Application {
    private SkinChangeObserver skinChangeObserver;
    private boolean useSkinLib = false;

    public abstract HashMap<String, SkinAttr> addSupportAttrName();

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        if (this.useSkinLib) {
            this.skinChangeObserver = new SkinChangeObserver();
            getContentResolver().registerContentObserver(Settings.Secure.getUriFor(SkinConfig.UI_NIGHT_MODE), false, this.skinChangeObserver);
        }
    }

    @Override // android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        if (this.useSkinLib) {
            initSkinLoader(context);
        }
        super.attachBaseContext(context);
    }

    public void setUseSkinLib(boolean z) {
        this.useSkinLib = z;
        SkinConfig.setDebug(this.useSkinLib);
    }

    private void initSkinLoader(Context context) {
        HashMap<String, SkinAttr> mapAddSupportAttrName = addSupportAttrName();
        if (mapAddSupportAttrName != null && mapAddSupportAttrName.size() > 0) {
            mapAddSupportAttrName.forEach(new BiConsumer<String, SkinAttr>() { // from class: com.qf.skin.manager.base.SkinBaseApplication.1
                @Override // java.util.function.BiConsumer
                public void accept(String str, SkinAttr skinAttr) {
                    SkinManager.getInstance().addSupportAttrName(str, skinAttr);
                }
            });
        }
        SkinConfig.setInfoDebug(false);
        SkinConfig.setDebug(false);
        SkinManager.getInstance().init(context, true);
    }

    private class SkinChangeObserver extends ContentObserver {
        private SkinChangeObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean z, Uri uri) {
            super.onChange(z, uri);
            uri.getLastPathSegment();
            SkinManager.getInstance().handlerNotifySkinUpdate();
        }
    }

    @Override // android.app.Application
    public void onTerminate() {
        super.onTerminate();
        if (this.skinChangeObserver != null) {
            getContentResolver().unregisterContentObserver(this.skinChangeObserver);
        }
    }
}

