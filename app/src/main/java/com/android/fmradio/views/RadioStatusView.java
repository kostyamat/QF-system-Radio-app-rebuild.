package com.android.fmradio.views;

import android.app.Activity;
import android.content.Context;
import android.qf.os.QFApi;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.fmradio.FmMainActivity;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class RadioStatusView extends LinearLayout implements View.OnClickListener, View.OnLongClickListener {
    private static final String TAG = RadioStatusView.class.getSimpleName();
    private FmMainActivity mActivity;
    private ImageButton mBtnAf;
    private ImageButton mBtnPty;
    private ImageButton mBtnTa;
    private Context mContext;
    private TextView mTVLoc;
    private TextView mTVRdsRt;
    private TextView mTVST;

    private void initData() {
    }

    public void setActivity(FmMainActivity fmMainActivity) {
        this.mActivity = fmMainActivity;
    }

    public RadioStatusView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        View viewInflate;
        this.mContext = context;
        initData();
        if (((Activity) this.mContext).isInMultiWindowMode()) {
            viewInflate = LayoutInflater.from(context).inflate(R.layout.split_radio_status_layout, (ViewGroup) null, false);
        } else {
            viewInflate = LayoutInflater.from(context).inflate(R.layout.radio_status_layout, (ViewGroup) null, false);
        }
        viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        initView(viewInflate);
        addView(viewInflate);
    }

    private void initView(View view) {
        initRdsView(view);
        this.mTVLoc = (TextView) view.findViewById(R.id.tv_loc);
        this.mTVST = (TextView) view.findViewById(R.id.tv_st);
        updateStAndLocStatus(0, 0);
    }

    private void initRdsView(View view) {
        this.mBtnPty = (ImageButton) view.findViewById(R.id.btn_pty);
        this.mBtnAf = (ImageButton) view.findViewById(R.id.btn_af);
        this.mBtnTa = (ImageButton) view.findViewById(R.id.btn_ta);
        this.mBtnPty.setOnClickListener(this);
        this.mBtnAf.setOnClickListener(this);
        this.mBtnTa.setOnClickListener(this);
        this.mTVRdsRt = (TextView) view.findViewById(R.id.tv_rds_rt);
        updateRdsUIStatus();
    }

    public void updateRdsUIStatus() {
        if (((Activity) this.mContext).isInMultiWindowMode() || this.mBtnPty == null || this.mBtnAf == null || this.mBtnTa == null || this.mTVRdsRt == null) {
            return;
        }
        if (FmUtils.isRDSEnable() && FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            this.mBtnPty.setVisibility(0);
            this.mBtnAf.setVisibility(0);
            this.mBtnTa.setVisibility(0);
            this.mTVRdsRt.setVisibility(0);
            return;
        }
        this.mBtnPty.setVisibility(8);
        this.mBtnAf.setVisibility(8);
        this.mBtnTa.setVisibility(8);
        this.mTVRdsRt.setVisibility(4);
    }

    public void updateStAndLocStatus(int i, int i2) {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            if (i2 == 1) {
                this.mTVLoc.setVisibility(0);
            } else {
                this.mTVLoc.setVisibility(4);
            }
            this.mTVST.setVisibility(0);
            if (i == 1) {
                this.mTVST.setSelected(true);
                return;
            } else {
                this.mTVST.setSelected(false);
                return;
            }
        }
        this.mTVLoc.setVisibility(4);
        this.mTVST.setVisibility(4);
    }

    public void setPtyStatus(boolean z) {
        this.mBtnPty.setSelected(z);
    }

    private void onRdsTASwitch() {
        int rdsTASwitch = this.mActivity.getRdsTASwitch();
        LogUtils.print(TAG, "onRdsTASwitch - rdsTASwitch: " + rdsTASwitch);
        this.mActivity.setRdsTASwitch();
        if (!FmUtils.isPTYEnable()) {
            this.mActivity.stopScan();
        } else if (rdsTASwitch == 1) {
            this.mActivity.stopScan();
        }
    }

    private void onRdsAFSwitch() {
        int rdsAFSwitch = this.mActivity.getRdsAFSwitch();
        LogUtils.print(TAG, "onRdsAFSwitch - rdsAFSwitch: " + rdsAFSwitch);
        this.mActivity.setRdsAFSwitch();
        this.mActivity.stopScan();
    }

    public void updateRdsInfo(int i, int i2) {
        this.mBtnAf.setSelected(i == 1);
        this.mBtnTa.setSelected(i2 == 1);
    }

    public void updateRdsPtyTypeInfo(int i) {
        setPtyStatus(i != 0);
    }

    public void updateRdsRTInfo(String str) {
        this.mTVRdsRt.setText(str);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (QFApi.isBTPhoneStartup()) {
            return;
        }
        int id = view.getId();
        if (id == R.id.btn_pty) {
            this.mActivity.requestAudioFocus();
            this.mActivity.mGVRdsPtyAdapter.setPtyType(this.mActivity.mTunerManagerForExt.getRdsPtyType());
            this.mActivity.mGVRdsPtyAdapter.notifyDataSetInvalidated();
            this.mActivity.mGVRdsPty.setVisibility(0);
            return;
        }
        if (id == R.id.btn_af) {
            this.mActivity.requestAudioFocus();
            onRdsAFSwitch();
        } else if (id == R.id.btn_ta) {
            this.mActivity.requestAudioFocus();
            onRdsTASwitch();
        }
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View view) {
        FmUtils.onTest(this.mContext, false);
        FmMainActivity fmMainActivity = this.mActivity;
        if (fmMainActivity == null) {
            return true;
        }
        fmMainActivity.finish();
        return true;
    }
}
