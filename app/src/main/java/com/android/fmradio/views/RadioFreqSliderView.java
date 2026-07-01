package com.android.fmradio.views;

import android.app.Activity;
import android.content.Context;
import android.qf.os.QFApi;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.fmradio.BuildConfig;
import com.android.fmradio.FmMainActivity;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import com.qf.skin.manager.interfaces.ISkinUpdate;
import com.qf.skin.manager.loader.SkinManager;

/* JADX INFO: loaded from: classes.dex */
public class RadioFreqSliderView extends LinearLayout implements View.OnTouchListener {
    private static final String TAG = RadioFreqSliderView.class.getSimpleName();
    private FmMainActivity mActivity;
    private Context mContext;
    private ImageView mIVScale;
    private ImageView mIVSlider;
    private RelativeLayout.LayoutParams mLPSlider;
    private NoCancelActionRelativeLayout mLayoutScale;
    private RadioScaleView mRadioScaleView;
    private float mScale;
    private int mScaleImageWidth;
    private int mScaleToLeft;
    private ISkinUpdate mSkinUpdate;
    private TextView mTVFreqTitle1;
    private TextView mTVFreqTitle2;
    private TextView mTVFreqTitle3;
    private TextView mTVFreqTitle4;
    private TextView mTVFreqTitle5;
    private TextView mTVFreqTitle6;
    private TextView mTVFreqTitle7;
    private TextView mTVFreqTitle8;
    private TextView mTVFreqTitle9;

    @Override // android.view.ViewGroup, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        LogUtils.print(TAG, "start");
        if (BuildConfig.UseSkinLib.booleanValue()) {
            SkinManager.getInstance().attach(this.mSkinUpdate);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        LogUtils.print(TAG, "start");
        if (BuildConfig.UseSkinLib.booleanValue()) {
            SkinManager.getInstance().detach(this.mSkinUpdate);
        }
    }

    public void setActivity(FmMainActivity fmMainActivity) {
        this.mActivity = fmMainActivity;
    }

    public RadioFreqSliderView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mScaleToLeft = 0;
        this.mScaleImageWidth = 0;
        this.mScale = 1.0f;
        this.mSkinUpdate = new ISkinUpdate() { // from class: com.android.fmradio.views.RadioFreqSliderView.1
            @Override // com.qf.skin.manager.interfaces.ISkinUpdate
            public void onThemeUpdate(boolean z) {
                LogUtils.print(RadioFreqSliderView.TAG, "start");
                RadioFreqSliderView.this.mRadioScaleView.init();
                RadioFreqSliderView.this.mRadioScaleView.invalidate();
            }
        };
        this.mContext = context;
        if (context instanceof Activity) {
            this.mScale = ((FmMainActivity) context).getScale();
            LogUtils.print(TAG, "mScale: " + this.mScale);
        }
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.radio_freq_slider_layout, (ViewGroup) null, false);
        viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        initView(viewInflate);
        initData();
        addView(viewInflate);
    }

    private void initData() {
        this.mScaleToLeft = this.mRadioScaleView.getScaleStartPosition();
        this.mScaleImageWidth = this.mRadioScaleView.getScaleEndPosition() - this.mRadioScaleView.getScaleStartPosition();
    }

    private void initView(View view) {
        this.mLayoutScale = (NoCancelActionRelativeLayout) view.findViewById(R.id.layout_scale);
        this.mLayoutScale.requestDisallowInterceptTouchEvent(true);
        this.mLayoutScale.setOnTouchListener(this);
        this.mRadioScaleView = (RadioScaleView) view.findViewById(R.id.radio_scale_view);
        ViewGroup.LayoutParams layoutParams = this.mRadioScaleView.getLayoutParams();
        layoutParams.height = this.mRadioScaleView.getViewHeight();
        this.mRadioScaleView.setLayoutParams(layoutParams);
        this.mIVScale = (ImageView) view.findViewById(R.id.iv_scale);
        this.mIVSlider = (ImageView) view.findViewById(R.id.iv_slider);
        this.mLPSlider = new RelativeLayout.LayoutParams(this.mRadioScaleView.getSliderWidth(), (int) (this.mRadioScaleView.getSliderHeight() * this.mScale));
    }

    public void initSlider() {
        setSlider();
        initFreqTitle();
    }

    public void setSlider() {
        int scaleStartPosition = ((int) (((this.mActivity.mCurrentStation - this.mActivity.mBandMinFreq) * this.mScaleImageWidth) / this.mActivity.mDiffFreq)) + this.mRadioScaleView.getScaleStartPosition();
        RelativeLayout.LayoutParams layoutParams = this.mLPSlider;
        if (layoutParams != null) {
            layoutParams.setMargins(scaleStartPosition, 0, 0, 0);
        }
        ImageView imageView = this.mIVSlider;
        if (imageView != null) {
            imageView.setLayoutParams(this.mLPSlider);
        }
    }

    private void initFreqTitle() {
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) ((LinearLayout) findViewById(R.id.layout_fre_title)).getLayoutParams();
        layoutParams.width = this.mRadioScaleView.getLineGap() * this.mRadioScaleView.getAllGapMultiple() * 5 * 9;
        layoutParams.setMargins((this.mRadioScaleView.getStartLinePosition() + getResources().getDimensionPixelOffset(R.dimen.dp_w20)) - ((this.mRadioScaleView.getLineGap() * this.mRadioScaleView.getStartGapLines()) / 2), 0, 0, 0);
        this.mTVFreqTitle1 = (TextView) findViewById(R.id.tv_freq_title1);
        this.mTVFreqTitle2 = (TextView) findViewById(R.id.tv_freq_title2);
        this.mTVFreqTitle3 = (TextView) findViewById(R.id.tv_freq_title3);
        this.mTVFreqTitle4 = (TextView) findViewById(R.id.tv_freq_title4);
        this.mTVFreqTitle5 = (TextView) findViewById(R.id.tv_freq_title5);
        this.mTVFreqTitle6 = (TextView) findViewById(R.id.tv_freq_title6);
        this.mTVFreqTitle7 = (TextView) findViewById(R.id.tv_freq_title7);
        this.mTVFreqTitle8 = (TextView) findViewById(R.id.tv_freq_title8);
        this.mTVFreqTitle9 = (TextView) findViewById(R.id.tv_freq_title9);
        if (QFApi.isShuPing() || ((QFApi.isYaoTouJi() && getResources().getConfiguration().orientation == 1) || QFApi.getProjectType().equals("navi4"))) {
            this.mTVFreqTitle2.setVisibility(4);
            this.mTVFreqTitle4.setVisibility(4);
            this.mTVFreqTitle6.setVisibility(4);
            this.mTVFreqTitle8.setVisibility(4);
        }
        setFreqTitle();
    }

    public void setFreqTitle() {
        int radioAreaAMStep;
        int iRound;
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            radioAreaAMStep = FmUtils.getRadioAreaFMStep(this.mActivity.mRadioArea, this.mActivity.mBand);
            iRound = Math.round(((this.mActivity.mBandMaxFreq - this.mActivity.mBandMinFreq) / (radioAreaAMStep * 41)) * 5.0f);
            if (this.mActivity.mRadioArea == 0) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i * 3) + radioAreaAMStep));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i * 4) + radioAreaAMStep));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i * 5) + radioAreaAMStep));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i * 6) + radioAreaAMStep));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i * 7) + radioAreaAMStep));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 3 && this.mActivity.mBand == 0) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i2 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i2));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i2 * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i2 * 3)) - radioAreaAMStep));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i2 * 4)) - radioAreaAMStep));
                int i3 = radioAreaAMStep * 2;
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i2 * 5)) - i3));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i2 * 6)) - i3));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i2 * 7)) - (radioAreaAMStep * 3)));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 5) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i4 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i4));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i4 * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i4 * 3) + radioAreaAMStep));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i4 * 4) + radioAreaAMStep));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i4 * 5) + radioAreaAMStep));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i4 * 6) + radioAreaAMStep));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i4 * 7) + radioAreaAMStep));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i5 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i5));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i5 * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i5 * 3)));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i5 * 4)));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i5 * 5)));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i5 * 6)));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i5 * 7)));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            }
        } else {
            radioAreaAMStep = FmUtils.getRadioAreaAMStep(this.mActivity.mRadioArea);
            iRound = Math.round(((this.mActivity.mBandMaxFreq - this.mActivity.mBandMinFreq) / (radioAreaAMStep * 41)) * 5.0f);
            if (this.mActivity.mRadioArea == 0) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i6 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i6 + radioAreaAMStep));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i6 * 2) + radioAreaAMStep));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i6 * 3) + radioAreaAMStep));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i6 * 4) + radioAreaAMStep));
                int i7 = radioAreaAMStep * 2;
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i6 * 5) + i7));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i6 * 6) + i7));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i6 * 7) + (radioAreaAMStep * 3)));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 1) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i8 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i8));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i8 * 2)) - radioAreaAMStep));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i8 * 3)) - radioAreaAMStep));
                int i9 = radioAreaAMStep * 2;
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i8 * 4)) - i9));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i8 * 5)) - i9));
                int i10 = radioAreaAMStep * 3;
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i8 * 6)) - i10));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i8 * 7)) - i10));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 2 || this.mActivity.mRadioArea == 7) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i11 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i11));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i11 * 2) + radioAreaAMStep));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i11 * 3) + radioAreaAMStep));
                int i12 = radioAreaAMStep * 2;
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i11 * 4) + i12));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i11 * 5) + i12));
                int i13 = radioAreaAMStep * 3;
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i11 * 6) + i13));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i11 * 7) + i13));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 3) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i14 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i14));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i14 * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i14 * 3)));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i14 * 4)) - radioAreaAMStep));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i14 * 5)) - radioAreaAMStep));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i14 * 6)) - radioAreaAMStep));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i14 * 7)) - radioAreaAMStep));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 5) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i15 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i15));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i15 * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i15 * 3)));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i15 * 4)));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i15 * 5)));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i15 * 6)));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i15 * 7)));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else if (this.mActivity.mRadioArea == 8) {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i16 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + i16) - radioAreaAMStep));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i16 * 2)) - radioAreaAMStep));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i16 * 3)) - radioAreaAMStep));
                int i17 = radioAreaAMStep * 2;
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i16 * 4)) - i17));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i16 * 5)) - i17));
                int i18 = radioAreaAMStep * 3;
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i16 * 6)) - i18));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i16 * 7)) - i18));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            } else {
                this.mTVFreqTitle1.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq));
                int i19 = iRound * radioAreaAMStep;
                this.mTVFreqTitle2.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + i19));
                this.mTVFreqTitle3.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i19 * 2)));
                this.mTVFreqTitle4.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i19 * 3)));
                this.mTVFreqTitle5.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMinFreq + (i19 * 4)));
                this.mTVFreqTitle6.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i19 * 5)) - radioAreaAMStep));
                this.mTVFreqTitle7.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i19 * 6)) - radioAreaAMStep));
                this.mTVFreqTitle8.setText(FmUtils.formatStation(this.mContext, (this.mActivity.mBandMinFreq + (i19 * 7)) - radioAreaAMStep));
                this.mTVFreqTitle9.setText(FmUtils.formatStation(this.mContext, this.mActivity.mBandMaxFreq));
            }
        }
        LogUtils.print(TAG, "setFreqTitle - intervalFreq: " + iRound + " - mBandMinFreq: " + this.mActivity.mBandMinFreq + " - mBandMaxFreq: " + this.mActivity.mBandMaxFreq + " - radioStep: " + radioAreaAMStep + " - mRadioArea: " + this.mActivity.mRadioArea + " - mBand: " + this.mActivity.mBand);
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int radioAreaAMStep;
        int i;
        if (QFApi.isBTPhoneStartup() || this.mActivity.stopScan()) {
            return true;
        }
        int action = motionEvent.getAction();
        int radioArea = FmUtils.getRadioArea();
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            radioAreaAMStep = FmUtils.getRadioAreaFMStep(radioArea, this.mActivity.mBand);
        } else {
            radioAreaAMStep = FmUtils.getRadioAreaAMStep(radioArea);
        }
        LogUtils.print(TAG, "radioStep: " + radioAreaAMStep);
        setSlider();
        if (action == 0) {
            if (this.mScaleToLeft == 0) {
                int[] iArr = new int[2];
                this.mIVScale.getLocationInWindow(iArr);
                this.mScaleToLeft = iArr[0];
            }
            int x = (int) motionEvent.getX();
            int i2 = this.mScaleToLeft;
            if (x - i2 > 0 && x < this.mScaleImageWidth + i2) {
                this.mLPSlider.setMargins(x - i2, 0, 0, 0);
                this.mIVSlider.setLayoutParams(this.mLPSlider);
                int iRound = Math.round((this.mActivity.mDiffFreq / this.mScaleImageWidth) * (x - this.mScaleToLeft));
                int i3 = iRound % radioAreaAMStep;
                if (i3 != 0) {
                    iRound = (iRound + radioAreaAMStep) - i3;
                }
                FmMainActivity fmMainActivity = this.mActivity;
                fmMainActivity.mCurrentStation = iRound + fmMainActivity.mBandMinFreq;
                FmMainActivity fmMainActivity2 = this.mActivity;
                fmMainActivity2.updateStationValue(false, fmMainActivity2.mCurrentStation);
            }
        } else if (action == 2) {
            float x2 = motionEvent.getX();
            int i4 = this.mScaleToLeft;
            if (x2 - i4 > 0.0f && x2 < this.mScaleImageWidth + i4) {
                this.mLPSlider.setMargins((int) (x2 - i4), 0, 0, 0);
                i = (int) (x2 - this.mScaleToLeft);
            } else {
                if (x2 - this.mScaleToLeft <= 0.0f) {
                    this.mLPSlider.setMargins(0, 0, 0, 0);
                } else {
                    int i5 = this.mScaleImageWidth;
                    if (x2 >= i4 + i5) {
                        this.mLPSlider.setMargins(i5, 0, 0, 0);
                        i = this.mScaleImageWidth;
                    }
                }
                i = 0;
            }
            this.mIVSlider.setLayoutParams(this.mLPSlider);
            int iRound2 = Math.round((this.mActivity.mDiffFreq / this.mScaleImageWidth) * i);
            int i6 = iRound2 % radioAreaAMStep;
            if (i6 != 0) {
                iRound2 = (iRound2 + radioAreaAMStep) - i6;
            }
            FmMainActivity fmMainActivity3 = this.mActivity;
            fmMainActivity3.mCurrentStation = iRound2 + fmMainActivity3.mBandMinFreq;
            FmMainActivity fmMainActivity4 = this.mActivity;
            fmMainActivity4.updateStationValue(false, fmMainActivity4.mCurrentStation);
        } else if (action == 1) {
            this.mActivity.requestAudioFocus();
            FmMainActivity fmMainActivity5 = this.mActivity;
            fmMainActivity5.tuneStation(fmMainActivity5.mCurrentStation);
        }
        this.mActivity.setButtonHighLight();
        LogUtils.print(TAG, "action: " + action + " - mCurrentStation " + this.mActivity.mCurrentStation);
        return false;
    }
}

