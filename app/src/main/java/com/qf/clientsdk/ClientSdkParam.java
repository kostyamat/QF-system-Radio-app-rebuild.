package com.qf.clientsdk;

import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
public class ClientSdkParam {
    protected boolean isSetIMcuListener = true;
    private Context sContext;

    public enum SDKAPI {
        DEFALUT,
        SDK_XXXXX
    }

    public ClientSdkParam(Context context, String str, SDKAPI sdkapi) {
        this.sContext = context;
    }

    public ClientSdkParam setNotMcuListener() {
        this.isSetIMcuListener = false;
        return this;
    }

    public Context getContext() {
        return this.sContext;
    }
}

