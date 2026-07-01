package com.android.fmradio.views;

import android.app.Activity;
import android.content.Context;
import android.qf.os.QFApi;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.android.fmradio.FmConstants;
import com.android.fmradio.ext.R;
import com.android.fmradio.utils.AllStationInfoUtil;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class RadioPresetListView extends LinearLayout implements View.OnClickListener, View.OnLongClickListener {
    private static final String EMPTY_STATION_TEXT = "-";
    private Context mContext;
    public RadioPresetItemView[] mPresetListBtn;
    private PresetListCallback mPresetListCallback;
    private static final String TAG = RadioPresetListView.class.getSimpleName();
    private static final int[] PRESET_FREQ_ID_ARRAY = {R.id.btn_preset_item1, R.id.btn_preset_item2, R.id.btn_preset_item3, R.id.btn_preset_item4, R.id.btn_preset_item5, R.id.btn_preset_item6};

    public interface PresetListCallback {
        void onClickItem(int i);

        void onLongClickItem(int i);
    }

    public RadioPresetListView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        View viewInflate;
        this.mPresetListBtn = new RadioPresetItemView[6];
        this.mContext = context;
        if (((Activity) this.mContext).isInMultiWindowMode()) {
            if (QFApi.isShuPing() || QFApi.getProjectType().equals("navi4")) {
                viewInflate = LayoutInflater.from(context).inflate(R.layout.split_radio_preset_list_layout_port, (ViewGroup) null, false);
            } else {
                viewInflate = LayoutInflater.from(context).inflate(R.layout.split_radio_preset_list_layout, (ViewGroup) null, false);
            }
        } else {
            viewInflate = LayoutInflater.from(context).inflate(R.layout.radio_preset_list_layout, (ViewGroup) null, false);
        }
        viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        initView(viewInflate);
        addView(viewInflate);
    }

    private void initView(View view) {
        LogUtils.print(TAG, "start");
        int i = getResources().getConfiguration().uiMode;
        int i2 = 0;
        while (true) {
            RadioPresetItemView[] radioPresetItemViewArr = this.mPresetListBtn;
            if (i2 >= radioPresetItemViewArr.length) {
                return;
            }
            radioPresetItemViewArr[i2] = (RadioPresetItemView) view.findViewById(PRESET_FREQ_ID_ARRAY[i2]);
            this.mPresetListBtn[i2].setOnClickListener(this);
            this.mPresetListBtn[i2].setOnLongClickListener(this);
            this.mPresetListBtn[i2].updatePresetIndex(i2);
            this.mPresetListBtn[i2].updatePresetName("");
            this.mPresetListBtn[i2].updatePresetStation(EMPTY_STATION_TEXT);
            i2++;
        }
    }

    public void setPresetListCallback(PresetListCallback presetListCallback) {
        this.mPresetListCallback = presetListCallback;
    }

    public void setFreq(int i, int i2, String str) {
        LogUtils.print(TAG, "setFreq - position: " + i + " - freq: " + i2 + " - unit: " + str);
        RadioPresetItemView[] radioPresetItemViewArr = this.mPresetListBtn;
        if (i >= radioPresetItemViewArr.length || i < 0) {
            return;
        }
        if (i2 == 0) {
            radioPresetItemViewArr[i].updatePresetIndex(i);
            this.mPresetListBtn[i].updatePresetName("");
            this.mPresetListBtn[i].updatePresetStation(EMPTY_STATION_TEXT);
            return;
        }
        radioPresetItemViewArr[i].updatePresetIndex(i);
        this.mPresetListBtn[i].updatePresetStation(FmUtils.formatStation(this.mContext, i2));
        this.mPresetListBtn[i].updatePresetName("");
        String allStationInfoData = AllStationInfoUtil.getAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY);
        if (TextUtils.isEmpty(allStationInfoData)) {
            return;
        }
        for (String str2 : allStationInfoData.split("#")) {
            String[] strArrSplit = str2.split(",");
            if (Integer.valueOf(strArrSplit[1]).intValue() == i2) {
                this.mPresetListBtn[i].updatePresetName(strArrSplit[2]);
                return;
            }
        }
    }

    public void setFreq(int i, String str) {
        LogUtils.print(TAG, "setFreq - position: " + i + " - rdsPs: " + str);
        if (i >= this.mPresetListBtn.length || i < 0) {
            return;
        }
        if (TextUtils.isEmpty(str)) {
            this.mPresetListBtn[i].updatePresetIndex(i);
            this.mPresetListBtn[i].updatePresetName("");
            this.mPresetListBtn[i].updatePresetStation(EMPTY_STATION_TEXT);
        } else {
            this.mPresetListBtn[i].updatePresetIndex(i);
            this.mPresetListBtn[i].updatePresetName("");
            this.mPresetListBtn[i].updatePresetStation(str);
        }
    }

    public void setStationName(int i, String str) {
        LogUtils.print(TAG, "setStationName - position: " + i + " - stationName: " + str);
        RadioPresetItemView[] radioPresetItemViewArr = this.mPresetListBtn;
        if (i >= radioPresetItemViewArr.length || i < 0) {
            return;
        }
        radioPresetItemViewArr[i].updatePresetName(str);
    }

    public void clearButtonBackground() {
        int i = 0;
        while (true) {
            RadioPresetItemView[] radioPresetItemViewArr = this.mPresetListBtn;
            if (i >= radioPresetItemViewArr.length) {
                return;
            }
            radioPresetItemViewArr[i].setSelected(false);
            i++;
        }
    }

    public void setButtonBackground(int i) {
        clearButtonBackground();
        if (i >= 0) {
            RadioPresetItemView[] radioPresetItemViewArr = this.mPresetListBtn;
            if (i < radioPresetItemViewArr.length) {
                String string = radioPresetItemViewArr[i].getTVPresetStation().getText().toString();
                LogUtils.print(TAG, "presetStation: " + string);
                if (string.length() == 0 || string.equals(EMPTY_STATION_TEXT)) {
                    return;
                }
                this.mPresetListBtn[i].setSelected(true);
            }
        }
    }

    public void onClickItem(int i) {
        PresetListCallback presetListCallback = this.mPresetListCallback;
        if (presetListCallback != null) {
            presetListCallback.onClickItem(i);
            setButtonBackground(i);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id = view.getId();
        for (int i = 0; i < this.mPresetListBtn.length; i++) {
            if (id == PRESET_FREQ_ID_ARRAY[i]) {
                onClickItem(i);
                return;
            }
        }
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View view) {
        int id = view.getId();
        for (int i = 0; i < this.mPresetListBtn.length; i++) {
            if (id == PRESET_FREQ_ID_ARRAY[i]) {
                PresetListCallback presetListCallback = this.mPresetListCallback;
                if (presetListCallback == null) {
                    return true;
                }
                presetListCallback.onLongClickItem(i);
                return true;
            }
        }
        return true;
    }
}
