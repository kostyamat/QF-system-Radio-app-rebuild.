package com.android.fmradio.views;

import android.app.Activity;
import android.content.Context;
import android.graphics.Point;
import android.qf.os.QFApi;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.fmradio.ext.R;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class PTYItemAdapter extends BaseAdapter {
    private static final String TAG = PTYItemAdapter.class.getSimpleName();
    private Context mContext;
    private String[] mDatas;
    private int mItemHeight;
    private LayoutInflater mLayoutInflater;
    private int mPtyType;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public PTYItemAdapter(Context context, String[] strArr) {
        this.mContext = context;
        this.mLayoutInflater = LayoutInflater.from(context);
        this.mDatas = strArr;
        Display defaultDisplay = ((Activity) this.mContext).getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getRealSize(point);
        int i = point.x;
        int i2 = point.y;
        int statusBarHeight = FmUtils.getStatusBarHeight(context);
        int navigationBarHeight = FmUtils.getNavigationBarHeight(context);
        int i3 = context.getResources().getConfiguration().orientation;
        int dimensionPixelOffset = i2 - (context.getResources().getDimensionPixelOffset(R.dimen.dp_h10) + statusBarHeight);
        dimensionPixelOffset = (QFApi.isShuPing() || (QFApi.isYaoTouJi() && QFApi.showNaviBar()) || QFApi.getProjectType().equals("navi4")) ? dimensionPixelOffset - navigationBarHeight : dimensionPixelOffset;
        this.mItemHeight = dimensionPixelOffset / 8;
        LogUtils.print(TAG, "orientation: " + i3 + " - screenWidth: " + i + " - screenHeight: " + dimensionPixelOffset + " - statusBarHeight: " + statusBarHeight + " - navigationBarHeight: " + navigationBarHeight + " - mItemHeight: " + this.mItemHeight);
    }

    public void setPtyType(int i) {
        this.mPtyType = i;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mDatas.length;
    }

    @Override // android.widget.Adapter
    public String getItem(int i) {
        return this.mDatas[i];
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View viewInflate;
        ViewHolder viewHolder;
        if (view == null) {
            viewHolder = new ViewHolder();
            viewInflate = this.mLayoutInflater.inflate(R.layout.pty_item_layout, viewGroup, false);
            viewInflate.setLayoutParams(new LinearLayout.LayoutParams(-1, this.mItemHeight));
            viewHolder.mTVPtyItem = (TextView) viewInflate.findViewById(R.id.tv_pty_item);
            viewInflate.setTag(viewHolder);
        } else {
            viewInflate = view;
            viewHolder = (ViewHolder) view.getTag();
        }
        viewHolder.mTVPtyItem.setText(getItem(i));
        if (i == this.mPtyType) {
            viewHolder.mTVPtyItem.setBackground(this.mContext.getResources().getDrawable(R.drawable.pty_item_bg_s, null));
        } else {
            viewHolder.mTVPtyItem.setBackground(this.mContext.getResources().getDrawable(R.drawable.pty_item_bg, null));
        }
        return viewInflate;
    }

    private static class ViewHolder {
        TextView mTVPtyItem;

        private ViewHolder() {
        }
    }
}
