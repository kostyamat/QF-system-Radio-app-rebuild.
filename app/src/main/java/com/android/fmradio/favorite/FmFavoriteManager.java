package com.android.fmradio.favorite;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.android.fmradio.info.FmFreqInfo;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FmFavoriteManager {
    private static final String TAG = FmFavoriteManager.class.getSimpleName();
    private static FmFavoriteManager instance;
    private Context mContext;
    private List<FmFreqInfo> mFavoriteList = new ArrayList();

    public FmFavoriteManager(Context context) {
        this.mContext = context;
        onLoad();
    }

    public static FmFavoriteManager getInstance(Context context) {
        if (instance == null) {
            instance = new FmFavoriteManager(context);
        }
        return instance;
    }

    public List<FmFreqInfo> getFavoriteList(boolean z) {
        ArrayList arrayList = new ArrayList();
        for (FmFreqInfo fmFreqInfo : this.mFavoriteList) {
            int band = fmFreqInfo.getBand();
            if (z && FmUtils.isFMBand(band)) {
                arrayList.add(fmFreqInfo);
            } else if (!z && !FmUtils.isFMBand(band)) {
                arrayList.add(fmFreqInfo);
            }
        }
        return arrayList;
    }

    public boolean isFavorite(int i) {
        for (FmFreqInfo fmFreqInfo : this.mFavoriteList) {
            if (i == fmFreqInfo.getFreq()) {
                LogUtils.print(TAG, "freq: " + i + " is favorite station");
                return fmFreqInfo.isFavorite();
            }
        }
        LogUtils.print(TAG, "freq: " + i + " is not favorite station");
        return false;
    }

    public void onAdd(FmFreqInfo fmFreqInfo) {
        int freq = fmFreqInfo.getFreq();
        int band = fmFreqInfo.getBand();
        LogUtils.print(TAG, "freq: " + freq + " - band: " + band);
        FmFreqInfo fmFreqInfo2 = new FmFreqInfo();
        fmFreqInfo2.setFreq(freq);
        fmFreqInfo2.setBand(band);
        fmFreqInfo2.setFavorite(true);
        this.mFavoriteList.add(fmFreqInfo2);
        onSave();
    }

    public void onRemove(int i) {
        for (int i2 = 0; i2 < this.mFavoriteList.size(); i2++) {
            if (this.mFavoriteList.get(i2).getFreq() == i) {
                this.mFavoriteList.remove(i2);
                onSave();
                return;
            }
        }
    }

    public void onClear() {
        this.mFavoriteList.clear();
        onSave();
    }

    public void onLoad() {
        this.mFavoriteList.clear();
        String string = getSharedPreferences().getString("fm_favorite_key", null);
        if (string != null) {
            LogUtils.print(TAG, "str: " + string);
            String[] strArrSplit = string.split("-");
            int length = strArrSplit.length;
            for (int i = 0; i < length; i++) {
                String str = strArrSplit[i];
                LogUtils.print(TAG, "value: " + str);
                if (!TextUtils.isEmpty(str)) {
                    String[] strArrSplit2 = str.split(":");
                    FmFreqInfo fmFreqInfo = new FmFreqInfo();
                    fmFreqInfo.setBand(Integer.parseInt(strArrSplit2[0]));
                    fmFreqInfo.setFreq(Integer.parseInt(strArrSplit2[1]));
                    fmFreqInfo.setFavorite(true);
                    this.mFavoriteList.add(fmFreqInfo);
                }
            }
        }
        LogUtils.print(TAG, "mFavoriteList size: " + this.mFavoriteList.size());
    }

    private void onSave() {
        StringBuilder sb = new StringBuilder();
        for (FmFreqInfo fmFreqInfo : this.mFavoriteList) {
            sb.append(fmFreqInfo.getBand());
            sb.append(":");
            sb.append(fmFreqInfo.getFreq());
            sb.append(":");
            sb.append(fmFreqInfo.isFavorite());
            sb.append("-");
        }
        LogUtils.print(TAG, "str: " + sb.toString());
        SharedPreferences.Editor editorEdit = getSharedPreferences().edit();
        editorEdit.putString("fm_favorite_key", sb.toString());
        editorEdit.apply();
    }

    private SharedPreferences getSharedPreferences() {
        return this.mContext.getSharedPreferences("fm_favorite", 0);
    }
}
