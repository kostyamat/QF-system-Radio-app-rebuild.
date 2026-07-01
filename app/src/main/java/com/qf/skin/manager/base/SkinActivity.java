package com.qf.skin.manager.base;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.qf.os.QFApi;
import android.util.Log;
import android.view.View;
import com.qf.skin.manager.config.SkinConfig;
import com.qf.skin.manager.hooks.LayoutInflaterHelper;
import com.qf.skin.manager.hooks.ResourcesHooks;
import com.qf.skin.manager.interfaces.ISkinUpdate;
import com.qf.skin.manager.loader.SkinInflaterFactory;
import com.qf.skin.manager.loader.SkinManager;
import com.qf.skin.manager.util.C0251L;

/* JADX INFO: loaded from: classes.dex */
public class SkinActivity extends Activity implements ISkinUpdate {
    private int lastUpdateUiMode = -1;
    private SkinInflaterFactory skinInflaterFactory;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        if (SkinConfig.useSkinLib) {
            ResourcesHooks.hookActivityResources(this);
            this.skinInflaterFactory = new SkinInflaterFactory(this);
            LayoutInflaterHelper.hookLayoutInflaterFactory(getLayoutInflater(), this.skinInflaterFactory);
        }
        super.onCreate(bundle);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (SkinConfig.useSkinLib) {
            SkinManager.getInstance().attach(this);
            C0251L.m8d("SkinActivity onResume:" + this);
            Configuration configuration = getResources().getConfiguration();
            UiModeManager uiModeManager = (UiModeManager) getSystemService(UiModeManager.class);
            if (uiModeManager != null) {
                boolean z = uiModeManager.getNightMode() == 1;
                boolean z2 = (configuration.uiMode & 32) != 32;
                boolean z3 = (configuration.uiMode & 16) == 16;
                Log.d("TTTT", "SkinActivity onResume nowDayMode:" + z2 + " nowDayModeSure=" + z3);
                if (z2 == z3 && z != z2) {
                    Log.d("TTTT", "SkinActivity onResume daymode has changed!!");
                    if (z) {
                        configuration.uiMode &= -33;
                        configuration.uiMode |= 16;
                    } else {
                        configuration.uiMode |= 32;
                        configuration.uiMode &= -17;
                    }
                    ResourcesHooks.updateResourcesConfig(this, configuration);
                }
                int i = this.lastUpdateUiMode;
                if (i == -1 || i == configuration.uiMode) {
                    return;
                }
                Log.d("TTTT", "SkinActivity lastUpdateUiMode=" + this.lastUpdateUiMode + " newConfig.uiMode=" + configuration.uiMode);
                SkinManager.getInstance().notifySkinUpdate();
            }
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (SkinConfig.useSkinLib) {
            SkinManager.getInstance().detach(this);
            this.skinInflaterFactory.clean();
            this.skinInflaterFactory = null;
            C0251L.m8d("SkinActivity onDestroy:" + this);
        }
    }

    public final void removeSkinView(View view) {
        if (SkinConfig.useSkinLib) {
            this.skinInflaterFactory.clean(view);
        }
    }

    @Override // com.qf.skin.manager.interfaces.ISkinUpdate
    public void onThemeUpdate(boolean z) {
        if (!SkinConfig.useSkinLib || z) {
            return;
        }
        this.lastUpdateUiMode = getResources().getConfiguration().uiMode;
        this.skinInflaterFactory.applySkin();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        Configuration configuration2 = getResources().getConfiguration();
        super.onConfigurationChanged(configuration);
        if (SkinConfig.useSkinLib && isOnlyUImodeChange(configuration, configuration2)) {
            ResourcesHooks.updateResourcesConfig(this, configuration);
            ResourcesHooks.releaseResourceCache(this);
            SkinManager.getInstance().notifySkinUpdate();
            Log.d("TTTT", "SkinActivity onConfigurationChanged:" + this + " newConfig=" + getResources().getConfiguration().toString());
        }
    }

    private boolean isOnlyUImodeChange(Configuration configuration, Configuration configuration2) {
        boolean z;
        if (configuration.smallestScreenWidthDp != configuration2.smallestScreenWidthDp) {
            Log.d("TTTT", "step1 SkinActivity smallestScreenWidthDp not same");
            z = false;
        } else {
            z = true;
        }
        if (configuration.screenWidthDp != configuration2.screenWidthDp) {
            Log.d("TTTT", "step2 SkinActivity screenWidthDp not same " + configuration.screenWidthDp + "," + configuration2.screenWidthDp);
            z = false;
        }
        if (configuration.screenHeightDp != configuration2.screenHeightDp) {
            Log.d("TTTT", "step3 SkinActivity screenHeightDp not same");
            z = false;
        }
        if (QFApi.isYaoTouJi()) {
            Log.d("TTTT", "SkinActivity isYaoTouJi force ret = true");
            z = true;
        }
        Log.d("TTTT", "SkinActivity isOnlyUImodeChange =" + z);
        return z;
    }
}

