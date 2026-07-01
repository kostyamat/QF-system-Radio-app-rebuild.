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
import com.android.fmradio.FmAllStationInfoFragment;
import com.android.fmradio.FmConstants;
import com.android.fmradio.FmMainActivity;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.favorite.FmFavoriteManager;
import com.android.fmradio.info.FmFreqInfo;
import com.android.fmradio.utils.AllStationInfoUtil;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import com.android.fmradio.utils.RdsPsInfoUtil;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class RadioFreqInfoView extends LinearLayout implements View.OnClickListener, View.OnLongClickListener, FmAllStationInfoFragment.OnFmStationInfoListener {
    private static final String TAG = RadioFreqInfoView.class.getSimpleName();
    private FmMainActivity mActivity;
    private ImageButton mBtnDecrease;
    private ImageButton mBtnIncrease;
    private Context mContext;
    private ImageButton mIBFavorite;
    private float mScale;
    private TextView mTVFreqBand;
    private TextView mTVFreqUnit;
    private TextView mTVStation;

    public void setActivity(FmMainActivity fmMainActivity) {
        this.mActivity = fmMainActivity;
    }

    public RadioFreqInfoView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        int i;
        this.mScale = 1.0f;
        this.mContext = context;
        FmFavoriteManager.getInstance(this.mContext).onLoad();
        if (context instanceof Activity) {
            this.mScale = ((FmMainActivity) context).getScale();
            LogUtils.print(TAG, "mScale: " + this.mScale);
        }
        if (((Activity) this.mContext).isInMultiWindowMode()) {
            i = (QFApi.isShuPing() || QFApi.getProjectType().equals("navi4")) ? R.layout.split_radio_freq_info_layout_port : R.layout.split_radio_freq_info_layout;
        } else {
            i = R.layout.radio_freq_info_layout;
        }
        View viewInflate = LayoutInflater.from(context).inflate(i, (ViewGroup) null, false);
        viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        initView(viewInflate);
        addView(viewInflate);
    }

    private void initView(View view) {
        this.mTVFreqBand = (TextView) view.findViewById(R.id.tv_fm);
        this.mTVStation = (TextView) view.findViewById(R.id.tv_station);
        this.mTVFreqUnit = (TextView) view.findViewById(R.id.freq_unit);
        this.mTVStation.setOnLongClickListener(this);
        this.mBtnDecrease = (ImageButton) view.findViewById(R.id.btn_decrease);
        this.mBtnIncrease = (ImageButton) view.findViewById(R.id.btn_increase);
        this.mBtnDecrease.setOnClickListener(this);
        this.mBtnIncrease.setOnClickListener(this);
        this.mBtnDecrease.setOnLongClickListener(this);
        this.mBtnIncrease.setOnLongClickListener(this);
        this.mIBFavorite = (ImageButton) view.findViewById(R.id.btn_favorite);
        if (((Activity) this.mContext).isInMultiWindowMode()) {
            this.mIBFavorite.setVisibility(8);
        } else {
            this.mIBFavorite.setOnClickListener(this);
            this.mIBFavorite.setVisibility(0);
        }
        updateFreqValue(FmStation.getCurrentStation(this.mContext));
        updateFreqBand();
        updateFreqUnit();
        initViewSize();
    }

    private void initViewSize() {
        int dimensionPixelOffset = (int) (getResources().getDimensionPixelOffset(R.dimen.dp_h90) * this.mScale);
        ViewGroup.LayoutParams layoutParams = this.mBtnDecrease.getLayoutParams();
        layoutParams.width = dimensionPixelOffset;
        layoutParams.height = dimensionPixelOffset;
        this.mBtnDecrease.setLayoutParams(layoutParams);
        ViewGroup.LayoutParams layoutParams2 = this.mBtnIncrease.getLayoutParams();
        layoutParams2.width = dimensionPixelOffset;
        layoutParams2.height = dimensionPixelOffset;
        this.mBtnIncrease.setLayoutParams(layoutParams2);
        float dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.dp_h126);
        this.mTVStation.setMaxHeight((int) (this.mScale * dimensionPixelOffset2));
        this.mTVStation.setMinHeight((int) (dimensionPixelOffset2 * this.mScale));
    }

    public void updateFreqValue(int i) {
        LogUtils.print(TAG, "station: " + i);
        if (FmFavoriteManager.getInstance(this.mContext).isFavorite(i)) {
            this.mIBFavorite.setSelected(true);
        } else {
            this.mIBFavorite.setSelected(false);
        }
        this.mTVStation.setText(FmUtils.formatStation(this.mContext, i));
    }

    public void updateFreqValue(String str) {
        if (str.isEmpty()) {
            return;
        }
        this.mTVStation.setText(str);
        Context context = this.mContext;
        if (RdsPsInfoUtil.rdsPsExist(context, FmStation.getCurrentStation(context))) {
            return;
        }
        onUpdateStationName(FmStation.getCurrentStation(this.mContext), str);
        Context context2 = this.mContext;
        AllStationInfoUtil.updateAllStationInfoData(context2, FmConstants.ALL_STATION_INFO_KEY, FmStation.getCurrentStation(context2), str);
        Context context3 = this.mContext;
        RdsPsInfoUtil.updateRdsPsInfoData(context3, FmConstants.RDS_PS_INFO_KEY, FmStation.getCurrentStation(context3), str);
    }

    public void updateFreqBand() {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            this.mTVFreqBand.setText(String.format(Locale.ENGLISH, "FM %d", Integer.valueOf(FmStation.getCurrentBand(this.mContext) + 1)));
        } else {
            this.mTVFreqBand.setText(String.format(Locale.ENGLISH, "AM %d", Integer.valueOf((FmStation.getCurrentBand(this.mContext) % 3) + 1)));
        }
    }

    public void updateFreqUnit() {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            this.mTVFreqUnit.setText(R.string.text_MHz);
        } else {
            this.mTVFreqUnit.setText(R.string.text_KHz);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (QFApi.isBTPhoneStartup()) {
            return;
        }
        int id = view.getId();
        if (id == R.id.btn_favorite) {
            onFavorite();
            return;
        }
        if (this.mActivity.stopScan()) {
            return;
        }
        if (id == R.id.btn_decrease) {
            this.mActivity.onFine(true);
        } else if (id == R.id.btn_increase) {
            this.mActivity.onFine(false);
        }
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View view) {
        if (QFApi.isBTPhoneStartup() || this.mActivity.stopScan()) {
            return true;
        }
        int id = view.getId();
        if (id == R.id.btn_decrease) {
            FmMainActivity fmMainActivity = this.mActivity;
            fmMainActivity.onSeekStation(fmMainActivity.mCurrentStation, true);
        } else if (id == R.id.btn_increase) {
            FmMainActivity fmMainActivity2 = this.mActivity;
            fmMainActivity2.onSeekStation(fmMainActivity2.mCurrentStation, false);
        } else if (id == R.id.tv_station) {
            FmAllStationInfoFragment fmAllStationInfoFragment = new FmAllStationInfoFragment();
            fmAllStationInfoFragment.setFmStationInfoListener(this);
            fmAllStationInfoFragment.show(this.mActivity.getFragmentManager(), "");
        }
        return true;
    }

    @Override // com.android.fmradio.FmAllStationInfoFragment.OnFmStationInfoListener
    public void onItemClickListener(int i) {
        if (QFApi.isBTPhoneStartup()) {
            return;
        }
        FmMainActivity fmMainActivity = this.mActivity;
        fmMainActivity.mCurrentStation = i;
        fmMainActivity.requestAudioFocus();
        this.mActivity.tuneStation(i);
    }

    @Override // com.android.fmradio.FmAllStationInfoFragment.OnFmStationInfoListener
    public void onUpdateStationName(int i, String str) {
        this.mActivity.onUpdateStationName(i, str);
    }

    private void onFavorite() {
        int currentStation = FmStation.getCurrentStation(this.mContext);
        if (FmFavoriteManager.getInstance(this.mContext).isFavorite(currentStation)) {
            this.mIBFavorite.setSelected(false);
            FmFavoriteManager.getInstance(this.mContext).onRemove(currentStation);
            return;
        }
        this.mIBFavorite.setSelected(true);
        FmFreqInfo fmFreqInfo = new FmFreqInfo();
        fmFreqInfo.setFreq(currentStation);
        fmFreqInfo.setBand(FmStation.getCurrentBand(this.mContext));
        FmFavoriteManager.getInstance(this.mContext).onAdd(fmFreqInfo);
    }

    public void updateFavoriteState(boolean z) {
        LogUtils.print(TAG, "isFavorite: " + z);
        if (z) {
            this.mIBFavorite.setSelected(true);
        } else {
            this.mIBFavorite.setSelected(false);
        }
    }
}
