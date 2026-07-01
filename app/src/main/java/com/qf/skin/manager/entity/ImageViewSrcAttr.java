package com.qf.skin.manager.entity;

import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.ImageView;

/* JADX INFO: loaded from: classes.dex */
public class ImageViewSrcAttr extends SkinAttr {
    @Override // com.qf.skin.manager.entity.SkinAttr
    public void apply(View view) {
        if (view instanceof ImageView) {
            ImageView imageView = (ImageView) view;
            if ("color".equals(this.attrValueTypeName)) {
                imageView.setImageDrawable(new ColorDrawable(view.getResources().getColor(this.attrValueRefId)));
            } else if ("drawable".equals(this.attrValueTypeName) || "mipmap".equals(this.attrValueTypeName)) {
                imageView.setImageDrawable(view.getResources().getDrawable(this.attrValueRefId));
            }
        }
    }
}

