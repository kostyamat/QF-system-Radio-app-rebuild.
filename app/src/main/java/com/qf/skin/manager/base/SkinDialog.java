package com.qf.skin.manager.base;

import android.app.Dialog;
import android.content.Context;
import com.qf.skin.manager.interfaces.ISkinUpdate;
import com.qf.skin.manager.loader.SkinManager;

/* JADX INFO: loaded from: classes.dex */
public abstract class SkinDialog extends Dialog implements ISkinUpdate {
    public SkinDialog(Context context) {
        super(context);
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        SkinManager.getInstance().attach(this);
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        SkinManager.getInstance().detach(this);
    }
}

