package com.qf.skin.manager.entity;

import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class TextColorAttr extends SkinAttr {
    @Override // com.qf.skin.manager.entity.SkinAttr
    public void apply(View view) {
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            if ("color".equals(this.attrValueTypeName)) {
                textView.setTextColor(view.getResources().getColorStateList(this.attrValueRefId));
            }
        }
    }
}

