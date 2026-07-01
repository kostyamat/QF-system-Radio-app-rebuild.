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
import com.android.fmradio.FmMainActivity;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.favorite.FmFavoriteListFragment;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class RadioOperationView extends LinearLayout implements View.OnClickListener {
    private static final String TAG = RadioOperationView.class.getSimpleName();
    private FmMainActivity mActivity;
    private ImageButton mBtnAuto;
    private ImageButton mBtnBand;
    private ImageButton mBtnEQ;
    private ImageButton mBtnLoc;
    private ImageButton mBtnSeekDown;
    private ImageButton mBtnSeekUp;
    private Context mContext;
    private int mHeight;
    private float mScale;

    public void setActivity(FmMainActivity fmMainActivity) {
        this.mActivity = fmMainActivity;
    }

    public RadioOperationView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mBtnSeekDown = null;
        this.mBtnAuto = null;
        this.mBtnBand = null;
        this.mBtnSeekUp = null;
        this.mBtnLoc = null;
        this.mBtnEQ = null;
        this.mScale = 1.0f;
        this.mHeight = 0;
        this.mContext = context;
        if (context instanceof Activity) {
            this.mScale = ((FmMainActivity) context).getScale();
            LogUtils.print(TAG, "mScale: " + this.mScale);
        }
        int dimensionPixelSize = (int) (context.getResources().getDimensionPixelSize(R.dimen.dp_h102) * this.mScale);
        this.mHeight = dimensionPixelSize;
        View viewInflate = LayoutInflater.from(context).inflate(((Activity) this.mContext).isInMultiWindowMode() ? R.layout.split_radio_op_layout : R.layout.radio_op_layout, (ViewGroup) null, false);
        viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, dimensionPixelSize));
        initView(viewInflate);
        addView(viewInflate);
    }

    private void initView(View view) {
        this.mBtnSeekDown = (ImageButton) view.findViewById(R.id.btn_seek_down);
        this.mBtnSeekUp = (ImageButton) view.findViewById(R.id.btn_seek_up);
        this.mBtnAuto = (ImageButton) view.findViewById(R.id.btn_auto);
        this.mBtnBand = (ImageButton) view.findViewById(R.id.btn_band);
        this.mBtnLoc = (ImageButton) view.findViewById(R.id.btn_loc);
        this.mBtnEQ = (ImageButton) view.findViewById(R.id.btn_eq);
        this.mBtnSeekDown.setOnClickListener(this);
        this.mBtnAuto.setOnClickListener(this);
        this.mBtnBand.setOnClickListener(this);
        this.mBtnSeekUp.setOnClickListener(this);
        this.mBtnLoc.setOnClickListener(this);
        this.mBtnEQ.setOnClickListener(this);
        if (!((Activity) this.mContext).isInMultiWindowMode()) {
            this.mBtnEQ.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.android.fmradio.views.RadioOperationView.1
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view2) {
                    FmFavoriteListFragment fmFavoriteListFragment = new FmFavoriteListFragment();
                    fmFavoriteListFragment.setFmStationInfoListener(new FmFavoriteListFragment.OnFmStationInfoListener() { // from class: com.android.fmradio.views.RadioOperationView.1.1
                        @Override // com.android.fmradio.favorite.FmFavoriteListFragment.OnFmStationInfoListener
                        public void onItemClickListener(int i) {
                            if (QFApi.isBTPhoneStartup()) {
                                return;
                            }
                            RadioOperationView.this.mActivity.mCurrentStation = i;
                            RadioOperationView.this.mActivity.requestAudioFocus();
                            RadioOperationView.this.mActivity.tuneStation(i);
                        }
                    });
                    fmFavoriteListFragment.setScale(RadioOperationView.this.mScale);
                    fmFavoriteListFragment.setYOffset(RadioOperationView.this.mHeight);
                    fmFavoriteListFragment.show(RadioOperationView.this.mActivity.getFragmentManager(), "");
                    return true;
                }
            });
        }
        updateLocView();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (QFApi.isBTPhoneStartup()) {
        }
        int id = view.getId();
        if (id == R.id.btn_loc || !this.mActivity.stopScan()) {
            switch (id) {
                case R.id.btn_auto /* 2131230787 */:
                    LogUtils.print(TAG, "onClick - btn_auto");
                    this.mActivity.onAuto();
                    break;
                case R.id.btn_band /* 2131230788 */:
                    LogUtils.print(TAG, "onClick - btn_band");
                    this.mActivity.onBand();
                    break;
                case R.id.btn_eq /* 2131230795 */:
                    LogUtils.print(TAG, "onClick - btn_eq");
                    this.mActivity.onEQ();
                    break;
                case R.id.btn_loc /* 2131230798 */:
                    LogUtils.print(TAG, "onClick - btn_loc");
                    this.mActivity.onLoc();
                    break;
                case R.id.btn_seek_down /* 2131230807 */:
                    LogUtils.print(TAG, "onClick - btn_seek_down");
                    this.mActivity.onNextOrPreStation(false);
                    break;
                case R.id.btn_seek_up /* 2131230808 */:
                    LogUtils.print(TAG, "onClick - btn_seek_up");
                    this.mActivity.onNextOrPreStation(true);
                    break;
                default:
                    LogUtils.print(TAG, "mButtonClickListener.onClick, invalid view id");
                    break;
            }
        }
    }

    public void updateLocView() {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            this.mBtnLoc.setEnabled(true);
        } else {
            this.mBtnLoc.setEnabled(false);
        }
    }
}
