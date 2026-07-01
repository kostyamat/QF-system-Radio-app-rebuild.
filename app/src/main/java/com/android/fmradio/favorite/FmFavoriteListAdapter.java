package com.android.fmradio.favorite;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.fmradio.FmConstants;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.info.FmFreqInfo;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class FmFavoriteListAdapter extends BaseAdapter implements View.OnClickListener {
    private static final String TAG = FmFavoriteListAdapter.class.getSimpleName();
    private Context mContext;
    private List<FmFreqInfo> mFavoriteList = new ArrayList();
    private final LayoutInflater mInflater;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public FmFavoriteListAdapter(Context context) {
        this.mContext = context;
        this.mInflater = LayoutInflater.from(context);
    }

    public void setFavoriteList(List<FmFreqInfo> list) {
        this.mFavoriteList = list;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        List<FmFreqInfo> list = this.mFavoriteList;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        List<FmFreqInfo> list = this.mFavoriteList;
        if (list != null) {
            return list.get(i);
        }
        return null;
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View viewInflate;
        ViewHolder viewHolder;
        if (view == null) {
            viewHolder = new ViewHolder();
            viewInflate = this.mInflater.inflate(R.layout.favorite_list_item_layout, viewGroup, false);
            viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, this.mContext.getResources().getDimensionPixelSize(R.dimen.favorite_station_list_item_height)));
            viewHolder.mStationBand = (TextView) viewInflate.findViewById(R.id.tv_station_band);
            viewHolder.mStationFreq = (TextView) viewInflate.findViewById(R.id.tv_station_freq);
            viewHolder.mBtnFavorite = (ImageButton) viewInflate.findViewById(R.id.btn_favorite);
            viewHolder.mBtnFavorite.setOnClickListener(this);
            viewInflate.setTag(viewHolder);
        } else {
            viewInflate = view;
            viewHolder = (ViewHolder) view.getTag();
        }
        FmFreqInfo fmFreqInfo = this.mFavoriteList.get(i);
        int band = fmFreqInfo.getBand();
        if (FmUtils.isFMBand(band)) {
            viewHolder.mStationBand.setText(String.format(Locale.ENGLISH, "FM %d", Integer.valueOf(band + 1)));
        } else {
            viewHolder.mStationBand.setText(String.format(Locale.ENGLISH, "AM %d", Integer.valueOf((band % 3) + 1)));
        }
        viewHolder.mStationFreq.setText(String.valueOf(FmUtils.formatStation(this.mContext, fmFreqInfo.getFreq())));
        viewHolder.mBtnFavorite.setSelected(true);
        viewHolder.mBtnFavorite.setTag(Integer.valueOf(fmFreqInfo.getFreq()));
        return viewInflate;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() == R.id.btn_favorite) {
            int iIntValue = ((Integer) view.getTag()).intValue();
            LogUtils.print(TAG, "freq: " + iIntValue);
            FmFavoriteManager.getInstance(this.mContext).onRemove(iIntValue);
            setFavoriteList(FmFavoriteManager.getInstance(this.mContext).getFavoriteList(FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))));
            notifyDataSetChanged();
            Intent intent = new Intent(FmConstants.ACTION_FAVORITE_CHANGED);
            intent.putExtra(FmConstants.EXTRA_FAVORITE_CHANGED, false);
            LocalBroadcastManager.getInstance(this.mContext).sendBroadcast(intent);
        }
    }

    private static class ViewHolder {
        ImageButton mBtnFavorite;
        TextView mStationBand;
        TextView mStationFreq;

        private ViewHolder() {
        }
    }
}
