package com.android.fmradio;

import android.content.Context;
import com.qf.skin.manager.base.SkinBaseApplication;
import com.qf.skin.manager.entity.SkinAttr;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class FMRadioApplication extends SkinBaseApplication {
    @Override // com.qf.skin.manager.base.SkinBaseApplication
    public HashMap<String, SkinAttr> addSupportAttrName() {
        return null;
    }

    @Override // com.qf.skin.manager.base.SkinBaseApplication, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        setUseSkinLib(BuildConfig.UseSkinLib.booleanValue());
        super.attachBaseContext(context);
    }
}

