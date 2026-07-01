package com.android.fmradio.favorite;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.fmradio.FmConstants;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.info.FmFreqInfo;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class FmFavoriteListFragment extends DialogFragment implements View.OnClickListener, AdapterView.OnItemClickListener {
    private static final String TAG = FmFavoriteListFragment.class.getSimpleName();
    private FmFavoriteListAdapter mAdapter;
    private Context mContext;
    private OnFmStationInfoListener mFmStationInfoListener;
    private ListView mLVFavoriteList;
    private float mScale = 1.0f;
    private int mYOffset = 0;
    private int mGravity = 8388693;

    public interface OnFmStationInfoListener {
        void onItemClickListener(int i);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle bundle) {
        LogUtils.print(TAG, "start");
        setStyle(1, 0);
        super.onCreate(bundle);
        this.mContext = getActivity();
        initData();
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStart() {
        LogUtils.print(TAG, "start - mScale: " + this.mScale);
        getDialog().getWindow().setLayout(this.mContext.getResources().getDimensionPixelSize(R.dimen.favorite_station_list_width), (int) (((float) this.mContext.getResources().getDimensionPixelSize(R.dimen.favorite_station_list_height)) * this.mScale));
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            attributes.gravity = this.mGravity;
            attributes.y = this.mYOffset;
            dialog.getWindow().setAttributes(attributes);
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        LogUtils.print(TAG, "start");
        View viewInflate = layoutInflater.inflate(R.layout.fragment_favorite_list, viewGroup);
        initView(viewInflate);
        return viewInflate;
    }

    private void initData() {
        FmFavoriteManager.getInstance(this.mContext).onLoad();
    }

    private void initView(View view) {
        this.mLVFavoriteList = (ListView) view.findViewById(R.id.list_favorite);
        this.mLVFavoriteList.setOnItemClickListener(this);
        this.mAdapter = new FmFavoriteListAdapter(this.mContext);
        this.mAdapter.setFavoriteList(FmFavoriteManager.getInstance(this.mContext).getFavoriteList(FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))));
        this.mLVFavoriteList.setAdapter((ListAdapter) this.mAdapter);
        ((ImageButton) view.findViewById(R.id.btn_clear)).setOnClickListener(this);
    }

    public void setScale(float f) {
        LogUtils.print(TAG, "mScale: " + this.mScale);
        this.mScale = f;
    }

    public void setYOffset(int i) {
        this.mYOffset = i;
    }

    public void setGravity(int i) {
        this.mGravity = i;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.btn_clear) {
            FmFavoriteManager.getInstance(this.mContext).onClear();
            this.mAdapter.setFavoriteList(FmFavoriteManager.getInstance(this.mContext).getFavoriteList(FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))));
            this.mAdapter.notifyDataSetChanged();
            Intent intent = new Intent(FmConstants.ACTION_FAVORITE_CHANGED);
            intent.putExtra(FmConstants.EXTRA_FAVORITE_CHANGED, false);
            LocalBroadcastManager.getInstance(this.mContext).sendBroadcast(intent);
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        FmFreqInfo fmFreqInfo = (FmFreqInfo) this.mAdapter.getItem(i);
        if (fmFreqInfo != null) {
            LogUtils.print(TAG, "freq: " + fmFreqInfo.getFreq());
            OnFmStationInfoListener onFmStationInfoListener = this.mFmStationInfoListener;
            if (onFmStationInfoListener != null) {
                onFmStationInfoListener.onItemClickListener(fmFreqInfo.getFreq());
            }
        }
    }

    public void setFmStationInfoListener(OnFmStationInfoListener onFmStationInfoListener) {
        this.mFmStationInfoListener = onFmStationInfoListener;
    }
}
