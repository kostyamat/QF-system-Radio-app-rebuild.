package com.qf.skin.manager.interfaces;

import com.qf.skin.manager.exception.LoadException;

/* JADX INFO: loaded from: classes.dex */
public interface ISkinLoaderListener {
    void onFailed(LoadException loadException);

    void onStart();

    void onSuccess();
}

