package com.qf.skin.manager.loader;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.qf.skin.manager.entity.AttrFactory;
import com.qf.skin.manager.entity.SkinAttr;
import com.qf.skin.manager.exception.LoadException;
import com.qf.skin.manager.hooks.ResourcesHooks;
import com.qf.skin.manager.hooks.SkinResouces;
import com.qf.skin.manager.interfaces.ISkinLoaderListener;
import com.qf.skin.manager.interfaces.ISkinUpdate;
import com.qf.skin.manager.util.C0251L;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SkinManager {
    private static final int MSG_CHANGE_RES = 1;
    private static final int MSG_NOTIF_UI = 2;
    private static final int MSG_PRELOADING = 3;
    private static SkinManager instance;
    private Context context;
    private Resources mResources;
    private List<ISkinUpdate> skinObservers;
    private String skinPackageName;
    private List<ISkinUpdate> windowSkinObservers;
    private static final Object LOCK = new Object();
    private static HandlerThread worker = new HandlerThread("skin-worker");
    private boolean isLoading = false;
    private boolean isPreloading = false;
    private ISkinLoaderListener mILoaderListener = null;
    private CopyOnWriteArrayList<Integer> preInflateLayouts = new CopyOnWriteArrayList<>();
    private Handler mainHandler = new Handler();
    private Handler workHandler = new Handler(worker.getLooper()) { // from class: com.qf.skin.manager.loader.SkinManager.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i != 2 && i == 3 && SkinManager.this.isPreloading) {
                SkinManager.this.preInfalteLayout();
            }
        }
    };
    private Runnable delayUpdateSkin = new Runnable() { // from class: com.qf.skin.manager.loader.SkinManager.4
        @Override // java.lang.Runnable
        public void run() {
            SkinManager.this.notifySkinUpdate(true);
        }
    };

    static {
        worker.setPriority(5);
        worker.start();
    }

    private void notifyLoadCallbackStart() {
        this.mainHandler.post(new Runnable() { // from class: com.qf.skin.manager.loader.SkinManager.2
            @Override // java.lang.Runnable
            public void run() {
                if (SkinManager.this.mILoaderListener != null) {
                    SkinManager.this.mILoaderListener.onStart();
                    C0251L.m8d("notifyLoadCallbackStart ");
                }
            }
        });
    }

    private void notifyLoadCallbackFailed(final LoadException loadException) {
        this.mainHandler.post(new Runnable() { // from class: com.qf.skin.manager.loader.SkinManager.3
            @Override // java.lang.Runnable
            public void run() {
                if (SkinManager.this.mILoaderListener != null) {
                    SkinManager.this.mILoaderListener.onFailed(loadException);
                    C0251L.m8d("notifyLoadCallbackFailed " + loadException.toString());
                }
            }
        });
    }

    public static SkinManager getInstance() {
        if (instance == null) {
            synchronized (LOCK) {
                if (instance == null) {
                    instance = new SkinManager();
                }
            }
        }
        return instance;
    }

    private SkinManager() {
    }

    public void init(Context context, boolean z) {
        this.context = context;
        this.isPreloading = z;
        initResources();
    }

    private void initResources() {
        C0251L.m8d("initResources getCurrSkin: ");
        Resources resources = this.context.getResources();
        SkinResouces skinResouces = new SkinResouces(this.context.getAssets(), resources.getDisplayMetrics(), resources.getConfiguration());
        this.skinPackageName = this.context.getPackageName();
        this.mResources = skinResouces;
        ResourcesHooks.hookResources(this.context, skinResouces);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preInfalteLayout() {
        C0251L.m8d("preInfalteLayout--begin");
        SkinLayoutInflater skinLayoutInflater = new SkinLayoutInflater(this.context);
        skinLayoutInflater.setFactory2(new SkinInflaterFactory2());
        Iterator<Integer> it = this.preInflateLayouts.iterator();
        while (it.hasNext()) {
            skinLayoutInflater.inflate(it.next().intValue(), (ViewGroup) null);
        }
        C0251L.m8d("preInfalteLayout--end");
    }

    public void attach(ISkinUpdate iSkinUpdate) {
        if (this.skinObservers == null) {
            this.skinObservers = new ArrayList();
        }
        if (this.skinObservers.contains(iSkinUpdate)) {
            return;
        }
        this.skinObservers.add(iSkinUpdate);
    }

    public void windowAttach(ISkinUpdate iSkinUpdate) {
        if (this.windowSkinObservers == null) {
            this.windowSkinObservers = new ArrayList();
        }
        if (this.windowSkinObservers.contains(iSkinUpdate)) {
            return;
        }
        this.windowSkinObservers.add(iSkinUpdate);
    }

    public void windowdetach(ISkinUpdate iSkinUpdate) {
        List<ISkinUpdate> list = this.windowSkinObservers;
        if (list != null && list.contains(iSkinUpdate)) {
            this.windowSkinObservers.remove(iSkinUpdate);
        }
    }

    public void addSupportAttrName(String str, SkinAttr skinAttr) {
        AttrFactory.getSupportAttr().put(str, skinAttr);
    }

    public void addSupportAttrName(String str, String str2) {
        Object obj = AttrFactory.getSupportAttr().get(str2);
        if (obj instanceof SkinAttr) {
            AttrFactory.getSupportAttr().put(str, obj);
            return;
        }
        C0251L.m10e("attrName:" + str + "-->nameType:" + str2 + " can not find nameType:" + str2);
    }

    public void addSkinEnableView(Activity activity, View view, String[] strArr, int[] iArr) {
        LayoutInflater.Factory factory = activity.getLayoutInflater().getFactory();
        if (factory instanceof SkinInflaterFactory) {
            ((SkinInflaterFactory) factory).dynamicAddSkinEnableView(activity, view, strArr, iArr);
        }
    }

    public void addSkinPreInflateLayout(int i) {
        if (this.preInflateLayouts.contains(Integer.valueOf(i))) {
            return;
        }
        this.preInflateLayouts.add(Integer.valueOf(i));
    }

    public void detach(ISkinUpdate iSkinUpdate) {
        List<ISkinUpdate> list = this.skinObservers;
        if (list != null && list.contains(iSkinUpdate)) {
            this.skinObservers.remove(iSkinUpdate);
        }
    }

    public void notifySkinUpdate() {
        notifySkinUpdate(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifySkinUpdate(boolean z) {
        if (this.skinObservers == null) {
            return;
        }
        this.mainHandler.removeCallbacks(this.delayUpdateSkin);
        Log.d("TTT", "notifySkinUpdate  fromObser=" + z);
        if (!z) {
            Iterator<ISkinUpdate> it = this.skinObservers.iterator();
            while (it.hasNext()) {
                it.next().onThemeUpdate(z);
            }
        }
        List<ISkinUpdate> list = this.windowSkinObservers;
        if (list == null) {
            return;
        }
        Iterator<ISkinUpdate> it2 = list.iterator();
        while (it2.hasNext()) {
            it2.next().onThemeUpdate(z);
        }
    }

    public void handlerNotifySkinUpdate() {
        this.mainHandler.removeCallbacks(this.delayUpdateSkin);
        this.mainHandler.postDelayed(this.delayUpdateSkin, 500L);
    }

    public String getSkinPackageName() {
        return this.skinPackageName;
    }

    public int getColor(int i) {
        return this.mResources.getColor(i);
    }

    public Drawable getDrawable(int i) {
        return this.mResources.getDrawable(i);
    }

    public ColorStateList convertToColorStateList(int i) {
        try {
            return this.mResources.getColorStateList(i);
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
            return new ColorStateList((int[][]) Array.newInstance((Class<?>) int.class, 1, 1), new int[]{this.mResources.getColor(i)});
        }
    }

    public Resources getResources() {
        return this.mResources;
    }

    public String getStringByResName(String str) {
        int resourceIdByName = getResourceIdByName("string", str);
        return resourceIdByName <= 0 ? str : getResources().getString(resourceIdByName);
    }

    public Drawable getDrawableByResName(String str) {
        return this.mResources.getDrawable(getResourceIdByName("drawable", str));
    }

    public int getResourceIdByName(String str, String str2) {
        if (str2 == null) {
            return 0;
        }
        try {
            return this.mResources.getIdentifier(str2, str, this.skinPackageName);
        } catch (Exception e) {
            C0251L.m8d(" cant not find <type> " + str + "  <resname> " + str2 + " id");
            e.printStackTrace();
            return 0;
        }
    }
}

