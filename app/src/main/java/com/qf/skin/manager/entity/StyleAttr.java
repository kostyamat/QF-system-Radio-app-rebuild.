package com.qf.skin.manager.entity;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import com.qf.skin.manager.util.C0251L;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class StyleAttr {
    private BackgroundAttr backgroundAttr = null;
    private TextColorAttr textColorAttr = null;

    public BackgroundAttr getBackgroundAttr() {
        return this.backgroundAttr;
    }

    public StyleAttr build(Context context, String str) {
        int identifier;
        Object obj;
        Object obj2;
        if (str == null) {
            return this;
        }
        this.textColorAttr = null;
        this.backgroundAttr = null;
        if (Build.VERSION.SDK_INT > 22) {
            identifier = context.getResources().getIdentifier(str.substring(str.indexOf("/") + 1), "style", context.getPackageName());
        } else {
            identifier = Integer.parseInt(str.substring(1));
        }
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(identifier, new int[]{R.attr.textColor, R.attr.background});
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(0, -1);
        int resourceId2 = typedArrayObtainStyledAttributes.getResourceId(1, -1);
        C0251L.m13i("style build", identifier + "  " + str + " " + resourceId + " " + resourceId2);
        if (resourceId != -1 && (obj2 = AttrFactory.get(context, AttrFactory.ATTR_TEXTCOLOR, resourceId, context.getResources().getResourceEntryName(resourceId), context.getResources().getResourceTypeName(resourceId), str)) != null) {
            this.textColorAttr = (TextColorAttr) obj2;
        }
        if (resourceId2 != -1 && (obj = AttrFactory.get(context, AttrFactory.ATTR_BACKGROUND, resourceId2, context.getResources().getResourceEntryName(resourceId2), context.getResources().getResourceTypeName(resourceId2), str)) != null) {
            this.backgroundAttr = (BackgroundAttr) obj;
        }
        return this;
    }

    public TextColorAttr getTextColorAttr() {
        return this.textColorAttr;
    }

    public List<SkinAttr> getSkinAttr() {
        ArrayList arrayList = new ArrayList();
        BackgroundAttr backgroundAttr = this.backgroundAttr;
        if (backgroundAttr != null) {
            arrayList.add(backgroundAttr);
        }
        TextColorAttr textColorAttr = this.textColorAttr;
        if (textColorAttr != null) {
            arrayList.add(textColorAttr);
        }
        return arrayList;
    }
}

