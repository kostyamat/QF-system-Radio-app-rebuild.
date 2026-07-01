package com.qf.skin.manager.entity;

import android.content.Context;
import com.qf.skin.manager.util.C0251L;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class AttrFactory {
    public static final String ATTR_BACKGROUND = "background";
    public static final String ATTR_DIVIDER = "divider";
    public static final String ATTR_LISTSELECTOR = "listSelector";
    public static final String ATTR_SRC = "src";
    private static final String ATTR_STYLE = "style";
    public static final String ATTR_TEXT = "text";
    public static final String ATTR_TEXTCOLOR = "textColor";
    private static HashMap<String, Object> supportAttrMap = new HashMap<>();

    static {
        supportAttrMap.put(ATTR_BACKGROUND, new BackgroundAttr());
        supportAttrMap.put(ATTR_TEXTCOLOR, new TextColorAttr());
        supportAttrMap.put(ATTR_SRC, new ImageViewSrcAttr());
        supportAttrMap.put(ATTR_LISTSELECTOR, new ListSelectorAttr());
        supportAttrMap.put(ATTR_DIVIDER, new DividerAttr());
        supportAttrMap.put(ATTR_STYLE, new StyleAttr());
    }

    public static Object get(Context context, String str, int i, String str2, String str3, String str4) {
        C0251L.m12i("GET attrName:" + str + " attrValueRefId:" + i + " attrValueRefName:" + str2 + " typeName:" + str3 + " attrValue:" + str4);
        Object obj = supportAttrMap.get(str);
        if (obj == null) {
            return null;
        }
        if (obj instanceof SkinAttr) {
            SkinAttr skinAttrM20clone = ((SkinAttr) obj).m20clone();
            skinAttrM20clone.attrName = str;
            skinAttrM20clone.attrValueRefId = i;
            skinAttrM20clone.attrValueRefName = str2;
            skinAttrM20clone.attrValueTypeName = str3;
            return skinAttrM20clone;
        }
        if (obj instanceof StyleAttr) {
            return ((StyleAttr) obj).build(context, str4);
        }
        return null;
    }

    public static boolean isSupportedAttr(String str) {
        return supportAttrMap.containsKey(str);
    }

    public static HashMap<String, Object> getSupportAttr() {
        return supportAttrMap;
    }
}

