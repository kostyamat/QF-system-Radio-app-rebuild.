package com.qf.skin.manager.entity;

import android.view.View;
import android.widget.AbsListView;

/* JADX INFO: loaded from: classes.dex */
public class ListSelectorAttr extends SkinAttr {
    @Override // com.qf.skin.manager.entity.SkinAttr
    public void apply(View view) {
        if (view instanceof AbsListView) {
            AbsListView absListView = (AbsListView) view;
            if ("color".equals(this.attrValueTypeName)) {
                int color = view.getResources().getColor(this.attrValueRefId);
                if (color > 0) {
                    absListView.setSelector(color);
                    return;
                }
                return;
            }
            if ("drawable".equals(this.attrValueTypeName) || "mipmap".equals(this.attrValueTypeName)) {
                absListView.setSelector(view.getResources().getDrawable(this.attrValueRefId));
            }
        }
    }
}

