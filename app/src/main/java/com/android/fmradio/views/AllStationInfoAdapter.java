package com.android.fmradio.views;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.ext.R;
import com.android.fmradio.info.FmStationInfo;
import com.android.fmradio.utils.FmUtils;
import java.util.ArrayList;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class AllStationInfoAdapter extends BaseAdapter implements View.OnClickListener {
    private static final String TAG = AllStationInfoAdapter.class.getSimpleName();
    private ArrayList<FmStationInfo> mAllStationInfoList = new ArrayList<>();
    private Context mContext;
    private final LayoutInflater mInflater;
    private OnAllStationInfoAdapterClickListener mOnAllStationInfoAdapterClickListener;

    public interface OnAllStationInfoAdapterClickListener {
        void onDelete(int i);

        void onEdit(int i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public AllStationInfoAdapter(Context context) {
        this.mContext = context;
        this.mInflater = LayoutInflater.from(context);
    }

    public void setAllStationInfoList(ArrayList<FmStationInfo> arrayList) {
        this.mAllStationInfoList = arrayList;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mAllStationInfoList.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.mAllStationInfoList.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View viewInflate;
        ViewHolder viewHolder;
        if (view == null) {
            viewHolder = new ViewHolder();
            viewInflate = this.mInflater.inflate(R.layout.all_station_info_list_item_layout, viewGroup, false);
            viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, this.mContext.getResources().getDimensionPixelSize(R.dimen.dp_h66)));
            viewHolder.mStationIndex = (TextView) viewInflate.findViewById(R.id.tv_station_index);
            viewHolder.mStationFreq = (TextView) viewInflate.findViewById(R.id.tv_station_freq);
            viewHolder.mStationName = (TextView) viewInflate.findViewById(R.id.tv_station_name);
            viewHolder.mBtnEdit = (ImageView) viewInflate.findViewById(R.id.btn_edit);
            viewHolder.mBtnDelete = (ImageView) viewInflate.findViewById(R.id.btn_delete);
            viewHolder.mBtnEdit.setOnClickListener(this);
            viewHolder.mBtnDelete.setOnClickListener(this);
            viewInflate.setTag(viewHolder);
        } else {
            viewInflate = view;
            viewHolder = (ViewHolder) view.getTag();
        }
        FmStationInfo fmStationInfo = this.mAllStationInfoList.get(i);
        if (fmStationInfo != null) {
            viewHolder.mBtnEdit.setTag(Integer.valueOf(fmStationInfo.getFreq()));
            viewHolder.mBtnDelete.setTag(Integer.valueOf(fmStationInfo.getFreq()));
            viewHolder.mStationIndex.setText(String.format(Locale.ENGLISH, "%d.", Integer.valueOf(i + 1)));
            if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
                viewHolder.mStationFreq.setText(String.format(Locale.ENGLISH, "%s(%s)", FmUtils.formatStation(this.mContext, fmStationInfo.getFreq()), this.mContext.getResources().getText(R.string.text_MHz)));
            } else {
                viewHolder.mStationFreq.setText(String.format(Locale.ENGLISH, "%s(%s)", FmUtils.formatStation(this.mContext, fmStationInfo.getFreq()), this.mContext.getResources().getText(R.string.text_KHz)));
            }
            viewHolder.mStationName.setText(fmStationInfo.getStationName());
        }
        return viewInflate;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        OnAllStationInfoAdapterClickListener onAllStationInfoAdapterClickListener;
        int id = view.getId();
        if (id == R.id.btn_edit) {
            OnAllStationInfoAdapterClickListener onAllStationInfoAdapterClickListener2 = this.mOnAllStationInfoAdapterClickListener;
            if (onAllStationInfoAdapterClickListener2 != null) {
                onAllStationInfoAdapterClickListener2.onEdit(((Integer) view.getTag()).intValue());
                return;
            }
            return;
        }
        if (id != R.id.btn_delete || (onAllStationInfoAdapterClickListener = this.mOnAllStationInfoAdapterClickListener) == null) {
            return;
        }
        onAllStationInfoAdapterClickListener.onDelete(((Integer) view.getTag()).intValue());
    }

    private static class ViewHolder {
        ImageView mBtnDelete;
        ImageView mBtnEdit;
        TextView mStationFreq;
        TextView mStationIndex;
        TextView mStationName;

        private ViewHolder() {
        }
    }

    public void setAllStationInfoAdapterClickListener(OnAllStationInfoAdapterClickListener onAllStationInfoAdapterClickListener) {
        this.mOnAllStationInfoAdapterClickListener = onAllStationInfoAdapterClickListener;
    }
}
