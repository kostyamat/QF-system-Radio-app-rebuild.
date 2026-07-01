package com.qf.skin.manager.entity;

import android.view.View;
import com.qf.skin.manager.util.C0251L;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SkinItem {
    public List<SkinAttr> attrs = new ArrayList();
    public View view;

    public void apply() {
        if (this.attrs == null) {
            return;
        }
        C0251L.m12i("applySkin view id:" + this.view.getId());
        for (SkinAttr skinAttr : this.attrs) {
            C0251L.m12i("applySkin SkinAttr:" + skinAttr.toString());
            skinAttr.apply(this.view);
        }
    }

    public void clean() {
        List<SkinAttr> list = this.attrs;
        if (list == null) {
            return;
        }
        for (SkinAttr skinAttr : list) {
        }
    }

    public String toString() {
        return "SkinItem [view=" + this.view.getClass().getSimpleName() + ", attrs=" + this.attrs + "]";
    }
}

