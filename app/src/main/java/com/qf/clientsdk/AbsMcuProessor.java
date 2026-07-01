package com.qf.clientsdk;

import android.content.Context;
import android.qf.mcu.McuListener;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbsMcuProessor implements McuListener {
    Context mContext;

    abstract boolean getHandBrakeState();

    abstract int getSeerKeyType();

    abstract int getpowerAmpVol();

    public AbsMcuProessor(Context context) {
        this.mContext = context;
    }
}

