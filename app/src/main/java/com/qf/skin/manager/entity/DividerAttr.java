package com.qf.skin.manager.entity;

import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.ListView;

/* JADX INFO: loaded from: classes.dex */
public class DividerAttr extends SkinAttr {
    public int dividerHeight = 1;

    @Override // com.qf.skin.manager.entity.SkinAttr
    public void apply(View view) {
        if (view instanceof ListView) {
            ListView listView = (ListView) view;
            if ("color".equals(this.attrValueTypeName)) {
                listView.setDivider(new ColorDrawable(view.getResources().getColor(this.attrValueRefId)));
                listView.setDividerHeight(this.dividerHeight);
            } else if ("drawable".equals(this.attrValueTypeName) || "mipmap".equals(this.attrValueTypeName)) {
                listView.setDivider(view.getResources().getDrawable(this.attrValueRefId));
            }
        }
    }
}

