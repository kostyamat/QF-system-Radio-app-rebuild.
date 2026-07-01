package com.qf.skin.manager.entity;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public class BackgroundAttr extends SkinAttr {
    @Override // com.qf.skin.manager.entity.SkinAttr
    public void apply(View view) {
        if ("color".equals(this.attrValueTypeName)) {
            view.setBackgroundColor(view.getResources().getColor(this.attrValueRefId));
        } else if ("drawable".equals(this.attrValueTypeName) || "mipmap".equals(this.attrValueTypeName)) {
            view.setBackground(view.getResources().getDrawable(this.attrValueRefId));
        }
    }
}

