package com.android.fmradio.views;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Point;
import android.qf.os.QFApi;
import android.util.AttributeSet;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.fmradio.FmMainActivity;
import com.android.fmradio.ext.R;
import com.android.fmradio.utils.LogUtils;
import com.qf.clientsdk.McuTunerConstant;

/* JADX INFO: loaded from: classes.dex */
public class RadioPresetItemView extends LinearLayout {
    private static final String TAG = RadioPresetItemView.class.getSimpleName();
    private Context mContext;
    private View mRootView;
    private float mScale;
    private TextView mTVPresetIndex;
    private TextView mTVPresetName;
    private TextView mTVPresetStation;
    private int mViewHeight;
    private int mViewWidth;

    public RadioPresetItemView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mScale = 1.0f;
        this.mContext = context;
        if (context instanceof Activity) {
            this.mScale = ((FmMainActivity) context).getScale();
        }
        initRootViewSize();
        this.mRootView = LayoutInflater.from(context).inflate(R.layout.radio_preset_item_layout, (ViewGroup) null, false);
        this.mRootView.setLayoutParams(new LinearLayout.LayoutParams(this.mViewWidth, this.mViewHeight));
        initView(this.mRootView);
        addView(this.mRootView);
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        initRootViewSize();
        View view = this.mRootView;
        if (view != null) {
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            layoutParams.width = this.mViewWidth;
            layoutParams.height = this.mViewHeight;
            this.mRootView.setLayoutParams(layoutParams);
        }
    }

    private void initRootViewSize() {
        int i;
        int i2;
        int i3;
        Display defaultDisplay = ((Activity) this.mContext).getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getRealSize(point);
        int i4 = point.x;
        int i5 = point.y;
        Configuration configuration = getResources().getConfiguration();
        int i6 = configuration.screenWidthDp;
        int i7 = configuration.screenHeightDp;
        int i8 = configuration.densityDpi;
        int i9 = configuration.orientation;
        LogUtils.print(TAG, "screenWidthDp: " + i6 + " - screenHeightDp: " + i7 + " - smallestScreenWidthDp: " + configuration.smallestScreenWidthDp + " - densityDpi: " + i8 + " - orientation: " + i9 + " - screenWidth: " + i4 + " - screenHeight: " + i5);
        int dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.dp_w48);
        int dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.dp_w188);
        int dimensionPixelOffset3 = getResources().getDimensionPixelOffset(R.dimen.dp_h122);
        int dimensionPixelOffset4 = getResources().getDimensionPixelOffset(R.dimen.dp_w10);
        if (((Activity) this.mContext).isInMultiWindowMode()) {
            int i10 = i6 * (i8 / McuTunerConstant.CMD_ARM2MCU_TUNER_SETTING_TUNE);
            int dimensionPixelOffset5 = getResources().getDimensionPixelOffset(R.dimen.dp_w18);
            if (QFApi.isShuPing() || QFApi.getProjectType().equals("navi4")) {
                i2 = (dimensionPixelOffset5 * 2) + (dimensionPixelOffset2 * 6);
                i3 = dimensionPixelOffset4 * 5;
            } else {
                i2 = (dimensionPixelOffset5 * 2) + (dimensionPixelOffset2 * 3);
                i3 = dimensionPixelOffset4 * 2;
            }
            int i11 = i2 + i3;
            float f = i10 / (i11 * 1.0f);
            i = (int) (dimensionPixelOffset2 * f);
            LogUtils.print(TAG, "screenWidthDp: " + i10 + " - viewDisplayWidth: " + i11 + " - widthScale: " + f);
        } else {
            int i12 = i6 * (i8 / McuTunerConstant.CMD_ARM2MCU_TUNER_SETTING_TUNE);
            int dimensionPixelOffset6 = (dimensionPixelOffset * 2) + (dimensionPixelOffset2 * 6) + (dimensionPixelOffset4 * 5);
            if (QFApi.isShuPing() || ((QFApi.isYaoTouJi() && QFApi.showNaviBar()) || QFApi.getProjectType().equals("navi4"))) {
                dimensionPixelOffset6 = (getResources().getDimensionPixelOffset(R.dimen.dp_w18) * 2) + (dimensionPixelOffset2 * 3) + (dimensionPixelOffset4 * 2);
            }
            float f2 = i12 / (dimensionPixelOffset6 * 1.0f);
            i = (int) (dimensionPixelOffset2 * f2);
            LogUtils.print(TAG, "screenWidthDp: " + i12 + " - viewDisplayWidth: " + dimensionPixelOffset6 + " - widthScale: " + f2);
        }
        int i13 = (int) (dimensionPixelOffset3 * this.mScale);
        this.mViewWidth = i;
        this.mViewHeight = i13;
        LogUtils.print(TAG, "viewWidth: " + i + " - viewHeight: " + i13);
    }

    private void initView(View view) {
        this.mTVPresetIndex = (TextView) view.findViewById(R.id.tv_preset_index);
        this.mTVPresetName = (TextView) view.findViewById(R.id.tv_preset_name);
        this.mTVPresetStation = (TextView) view.findViewById(R.id.tv_preset_station);
        initViewSize();
    }

    private void initViewSize() {
        float dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.dp_h30);
        this.mTVPresetIndex.setMaxHeight((int) (this.mScale * dimensionPixelOffset));
        this.mTVPresetIndex.setMinHeight((int) (this.mScale * dimensionPixelOffset));
        this.mTVPresetName.setMaxHeight((int) (this.mScale * dimensionPixelOffset));
        this.mTVPresetName.setMinHeight((int) (dimensionPixelOffset * this.mScale));
        float dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.dp_h42);
        this.mTVPresetStation.setMaxHeight((int) (this.mScale * dimensionPixelOffset2));
        this.mTVPresetStation.setMinHeight((int) (dimensionPixelOffset2 * this.mScale));
    }

    public void updatePresetIndex(int i) {
        this.mTVPresetIndex.setText("P" + (i + 1));
    }

    public void updatePresetName(String str) {
        this.mTVPresetName.setText(str);
    }

    public void updatePresetStation(String str) {
        this.mTVPresetStation.setText(str);
    }

    public TextView getTVPresetStation() {
        return this.mTVPresetStation;
    }
}

