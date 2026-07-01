package com.qf.skin.manager.loader;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.view.View;
import com.qf.skin.manager.entity.AttrFactory;
import com.qf.skin.manager.entity.SkinAttr;
import com.qf.skin.manager.entity.SkinItem;
import com.qf.skin.manager.entity.StyleAttr;
import com.qf.skin.manager.util.C0251L;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SkinInflaterFactory implements LayoutInflater.Factory {
    private static final String[] CLASS_LIST = {"android.widget.", "android.view.", "android.webkit."};
    private Context activityContext;
    private CopyOnWriteArrayList<SkinItem> mSkinItems = new CopyOnWriteArrayList<>();
    private Object[] mConstructorArgs = new Object[2];
    private Map<String, Constructor<? extends View>> sConstructorMap = new HashMap();
    private Class<?>[] sConstructorSignature = {Context.class, AttributeSet.class};

    public SkinInflaterFactory(Context context) {
        this.activityContext = context;
    }

    private View createViewFromTag(Context context, String str, AttributeSet attributeSet) {
        if (str.equals("view")) {
            str = attributeSet.getAttributeValue(null, "class");
        }
        try {
            this.mConstructorArgs[0] = context;
            this.mConstructorArgs[1] = attributeSet;
            if (-1 != str.indexOf(46)) {
                return createView(context, str, null);
            }
            for (int i = 0; i < CLASS_LIST.length; i++) {
                View viewCreateView = createView(context, str, CLASS_LIST[i]);
                if (viewCreateView != null) {
                    return viewCreateView;
                }
            }
            return null;
        } catch (Exception unused) {
            return null;
        } finally {
            Object[] objArr = this.mConstructorArgs;
            objArr[0] = null;
            objArr[1] = null;
        }
    }

    private View createView(Context context, String str, String str2) throws InflateException, ClassNotFoundException {
        String str3;
        Constructor<? extends View> constructor = this.sConstructorMap.get(str);
        if (constructor == null) {
            try {
                ClassLoader classLoader = context.getClassLoader();
                if (str2 != null) {
                    str3 = str2 + str;
                } else {
                    str3 = str;
                }
                constructor = classLoader.loadClass(str3).asSubclass(View.class).getConstructor(this.sConstructorSignature);
                this.sConstructorMap.put(str, constructor);
            } catch (Exception unused) {
                return null;
            }
        }
        constructor.setAccessible(true);
        try {
            return constructor.newInstance(this.mConstructorArgs);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void parseSkinAttr(Context context, AttributeSet attributeSet, View view) {
        int identifier = -1;
        Object obj = null;
        ArrayList arrayList = new ArrayList();
        int id = view.getId();
        if (id != -1) {
            try {
                C0251L.m12i("parseSkinAttr viewIdName:" + context.getResources().getResourceName(id));
            } catch (Resources.NotFoundException unused) {
                C0251L.m12i("parseSkinAttr Unable to find resource ID:" + id);
            }
        }
        for (int i = 0; i < attributeSet.getAttributeCount(); i++) {
            String attributeName = attributeSet.getAttributeName(i);
            String attributeValue = attributeSet.getAttributeValue(i);
            if (AttrFactory.isSupportedAttr(attributeName) && attributeValue.startsWith("@")) {
                if ("style".equals(attributeName)) {
                    obj = AttrFactory.get(context, attributeName, -1, null, null, attributeValue);
                } else {
                    try {
                        identifier = Integer.parseInt(attributeValue.substring(1));
                    } catch (Exception unused2) {
                        String[] strArrSplit = attributeValue.substring(1).split("/");
                        if (strArrSplit.length == 2) {
                            identifier = context.getResources().getIdentifier(strArrSplit[1], strArrSplit[0], context.getPackageName());
                        }
                    }
                    int i2 = identifier;
                    if (i2 != -1 && i2 != 0) {
                        obj = AttrFactory.get(context, attributeName, i2, context.getResources().getResourceEntryName(i2), context.getResources().getResourceTypeName(i2), attributeValue);
                    }
                }
                if (obj != null) {
                    if (obj instanceof SkinAttr) {
                        arrayList.add((SkinAttr) obj);
                    } else if (obj instanceof StyleAttr) {
                        arrayList.addAll(((StyleAttr) obj).getSkinAttr());
                    }
                }
            }
        }
        SkinItem skinItem = new SkinItem();
        skinItem.view = view;
        skinItem.attrs = arrayList;
        skinItem.apply();
        if (noHave(view, this.mSkinItems)) {
            this.mSkinItems.add(skinItem);
        }
        C0251L.m12i("parseSkinAttr add:" + skinItem.toString() + "  mSkinItems size:" + this.mSkinItems.size());
    }

    private boolean noHave(View view, CopyOnWriteArrayList<SkinItem> copyOnWriteArrayList) {
        Iterator<SkinItem> it = copyOnWriteArrayList.iterator();
        while (it.hasNext()) {
            if (it.next().view.equals(view)) {
                return false;
            }
        }
        return true;
    }

    public void applySkin() {
        if (this.mSkinItems == null) {
            return;
        }
        C0251L.m12i("applySkin size:" + this.mSkinItems.size());
        for (SkinItem skinItem : this.mSkinItems) {
            if (skinItem.view != null) {
                skinItem.apply();
            }
        }
    }

    public void dynamicAddSkinEnableView(Context context, View view, String[] strArr, int[] iArr) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < strArr.length && i < iArr.length; i++) {
            int i2 = iArr[i];
            Object obj = AttrFactory.get(context, strArr[i], i2, context.getResources().getResourceEntryName(i2), context.getResources().getResourceTypeName(i2), null);
            if (obj instanceof SkinAttr) {
                arrayList.add((SkinAttr) obj);
            } else if (obj instanceof StyleAttr) {
                arrayList.addAll(((StyleAttr) obj).getSkinAttr());
            }
        }
        SkinItem skinItem = new SkinItem();
        skinItem.view = view;
        skinItem.attrs = arrayList;
        skinItem.apply();
        this.mSkinItems.add(skinItem);
    }

    public void clean() {
        CopyOnWriteArrayList<SkinItem> copyOnWriteArrayList = this.mSkinItems;
        if (copyOnWriteArrayList == null) {
            return;
        }
        for (SkinItem skinItem : copyOnWriteArrayList) {
            if (skinItem.view != null) {
                skinItem.clean();
            }
        }
        this.mSkinItems.clear();
    }

    public void clean(View view) {
        CopyOnWriteArrayList<SkinItem> copyOnWriteArrayList = this.mSkinItems;
        if (copyOnWriteArrayList == null) {
            return;
        }
        SkinItem skinItem = null;
        Iterator<SkinItem> it = copyOnWriteArrayList.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            SkinItem next = it.next();
            if (next.view != null && next.view == view) {
                next.clean();
                skinItem = next;
                break;
            }
        }
        this.mSkinItems.remove(skinItem);
        C0251L.m12i("clean size:" + this.mSkinItems.size());
    }

    @Override // android.view.LayoutInflater.Factory
    public View onCreateView(String str, Context context, AttributeSet attributeSet) {
        View viewCreateViewFromTag = createViewFromTag(context, str, attributeSet);
        if (viewCreateViewFromTag == null) {
            return null;
        }
        parseSkinAttr(context, attributeSet, viewCreateViewFromTag);
        return viewCreateViewFromTag;
    }
}

