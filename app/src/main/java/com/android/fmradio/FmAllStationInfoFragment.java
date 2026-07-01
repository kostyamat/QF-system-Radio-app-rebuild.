package com.android.fmradio;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import com.android.fmradio.FmStationNameEditFragment;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.info.FmStationInfo;
import com.android.fmradio.utils.AllStationInfoUtil;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import com.android.fmradio.utils.RdsPsInfoUtil;
import com.android.fmradio.views.AllStationInfoAdapter;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class FmAllStationInfoFragment extends DialogFragment implements View.OnClickListener, AdapterView.OnItemClickListener, FmStationNameEditFragment.OnFmStationNameEditListener, AllStationInfoAdapter.OnAllStationInfoAdapterClickListener {
    private static final String TAG = FmAllStationInfoFragment.class.getSimpleName();
    private AllStationInfoAdapter mAdapter;
    private Context mContext;
    private OnFmStationInfoListener mFmStationInfoListener;
    private ListView mLVAllStationInfoList;
    private ArrayList<FmStationInfo> mAllStationInfoList = new ArrayList<>();
    private ArrayList<FmStationInfo> mFMStationInfoList = new ArrayList<>();
    private ArrayList<FmStationInfo> mAMStationInfoList = new ArrayList<>();
    private float mScale = 1.0f;

    public interface OnFmStationInfoListener {
        void onItemClickListener(int i);

        void onUpdateStationName(int i, String str);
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
        LogUtils.print(TAG, "start");
        getDialog().getWindow().setLayout(this.mContext.getResources().getDimensionPixelSize(com.android.fmradio.ext.R.dimen.dp_w600), (int) (this.mContext.getResources().getDimensionPixelSize(com.android.fmradio.ext.R.dimen.dp_h480) * this.mScale));
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            if ((getResources().getConfiguration().uiMode & 32) == 32) {
                attributes.dimAmount = 0.0f;
            } else {
                attributes.dimAmount = 0.5f;
            }
            dialog.getWindow().setAttributes(attributes);
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        LogUtils.print(TAG, "start");
        View viewInflate = layoutInflater.inflate(com.android.fmradio.ext.R.layout.fragment_all_station_info, viewGroup);
        initView(viewInflate);
        return viewInflate;
    }

    private void initData() {
        String allStationInfoData = AllStationInfoUtil.getAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY);
        if (!TextUtils.isEmpty(allStationInfoData)) {
            for (String str : allStationInfoData.split("#")) {
                LogUtils.print(TAG, "info: " + str);
                String[] strArrSplit = str.split(",");
                if (strArrSplit.length == 3) {
                    FmStationInfo fmStationInfo = new FmStationInfo();
                    fmStationInfo.setBand(Integer.valueOf(strArrSplit[0]).intValue());
                    fmStationInfo.setFreq(Integer.valueOf(strArrSplit[1]).intValue());
                    fmStationInfo.setStationName(strArrSplit[2]);
                    this.mAllStationInfoList.add(fmStationInfo);
                    int iIntValue = Integer.valueOf(strArrSplit[0]).intValue();
                    if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext)) && iIntValue == 0) {
                        this.mFMStationInfoList.add(fmStationInfo);
                    } else if (!FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext)) && iIntValue == 1) {
                        this.mAMStationInfoList.add(fmStationInfo);
                    }
                }
            }
        }
        this.mAdapter = new AllStationInfoAdapter(this.mContext);
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            this.mAdapter.setAllStationInfoList(this.mFMStationInfoList);
        } else {
            this.mAdapter.setAllStationInfoList(this.mAMStationInfoList);
        }
        this.mAdapter.setAllStationInfoAdapterClickListener(this);
    }

    private void initView(View view) {
        this.mScale = ((FmMainActivity) this.mContext).getScale();
        LogUtils.print(TAG, "mScale: " + this.mScale);
        Button button = (Button) view.findViewById(com.android.fmradio.ext.R.id.btn_delete_station);
        Button button2 = (Button) view.findViewById(com.android.fmradio.ext.R.id.btn_add_station);
        Button button3 = (Button) view.findViewById(com.android.fmradio.ext.R.id.btn_cancel);
        ViewGroup.LayoutParams layoutParams = button.getLayoutParams();
        ViewGroup.LayoutParams layoutParams2 = button2.getLayoutParams();
        ViewGroup.LayoutParams layoutParams3 = button3.getLayoutParams();
        int dimensionPixelSize = (int) (this.mContext.getResources().getDimensionPixelSize(com.android.fmradio.ext.R.dimen.dp_w180) * this.mScale);
        int dimensionPixelSize2 = (int) (this.mContext.getResources().getDimensionPixelSize(com.android.fmradio.ext.R.dimen.dp_h60) * this.mScale);
        layoutParams.width = dimensionPixelSize;
        layoutParams.height = dimensionPixelSize2;
        layoutParams2.width = dimensionPixelSize;
        layoutParams2.height = dimensionPixelSize2;
        layoutParams3.width = dimensionPixelSize;
        layoutParams3.height = dimensionPixelSize2;
        button.setLayoutParams(layoutParams);
        button2.setLayoutParams(layoutParams2);
        button3.setLayoutParams(layoutParams3);
        button.setOnClickListener(this);
        button2.setOnClickListener(this);
        button3.setOnClickListener(this);
        this.mLVAllStationInfoList = (ListView) view.findViewById(com.android.fmradio.ext.R.id.list_all_station_info);
        this.mLVAllStationInfoList.setAdapter((ListAdapter) this.mAdapter);
        this.mLVAllStationInfoList.setOnItemClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id = view.getId();
        if (id == com.android.fmradio.ext.R.id.btn_add_station) {
            FmStationNameEditFragment fmStationNameEditFragment = new FmStationNameEditFragment();
            fmStationNameEditFragment.setFmStationNameEditListener(this);
            fmStationNameEditFragment.setStationFreq(FmStation.getCurrentStation(this.mContext));
            fmStationNameEditFragment.show(getActivity().getFragmentManager(), "");
            return;
        }
        if (id == com.android.fmradio.ext.R.id.btn_cancel) {
            dismiss();
            return;
        }
        if (id != com.android.fmradio.ext.R.id.btn_delete_station) {
            return;
        }
        int size = this.mAllStationInfoList.size();
        for (int i = 0; i < size; i++) {
            FmStationInfo fmStationInfo = this.mAllStationInfoList.get(i);
            OnFmStationInfoListener onFmStationInfoListener = this.mFmStationInfoListener;
            if (onFmStationInfoListener != null) {
                onFmStationInfoListener.onUpdateStationName(fmStationInfo.getFreq(), "");
            }
        }
        this.mAllStationInfoList.clear();
        this.mFMStationInfoList.clear();
        this.mAMStationInfoList.clear();
        AllStationInfoUtil.setAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY, "");
        RdsPsInfoUtil.setRdsPsEditData(this.mContext, FmConstants.RDS_PS_EDIT_KEY, "");
        this.mAdapter.notifyDataSetChanged();
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        FmStationInfo fmStationInfo = (FmStationInfo) adapterView.getAdapter().getItem(i);
        if (fmStationInfo != null) {
            LogUtils.print(TAG, "freq: " + fmStationInfo.getFreq());
            OnFmStationInfoListener onFmStationInfoListener = this.mFmStationInfoListener;
            if (onFmStationInfoListener != null) {
                onFmStationInfoListener.onItemClickListener(fmStationInfo.getFreq());
            }
        }
    }

    @Override // com.android.fmradio.FmStationNameEditFragment.OnFmStationNameEditListener
    public void onUpdateStationName(int i, String str) {
        int i2;
        boolean z;
        if (str != null) {
            Iterator<FmStationInfo> it = this.mAllStationInfoList.iterator();
            while (true) {
                if (!it.hasNext()) {
                    z = false;
                    break;
                }
                FmStationInfo next = it.next();
                if (next.getFreq() == i) {
                    next.setStationName(str);
                    z = true;
                    break;
                }
            }
            LogUtils.print(TAG, "stationFreq: " + i + " - stationName: " + str + " - exist: " + z);
            if (!z) {
                FmStationInfo fmStationInfo = new FmStationInfo();
                fmStationInfo.setFreq(i);
                fmStationInfo.setStationName(str);
                if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
                    fmStationInfo.setBand(0);
                    this.mFMStationInfoList.add(fmStationInfo);
                } else {
                    fmStationInfo.setBand(1);
                    this.mAMStationInfoList.add(fmStationInfo);
                }
                this.mAllStationInfoList.add(fmStationInfo);
            }
            StringBuilder sb = new StringBuilder();
            int size = this.mAllStationInfoList.size();
            for (int i3 = 0; i3 < size; i3++) {
                FmStationInfo fmStationInfo2 = this.mAllStationInfoList.get(i3);
                sb.append(fmStationInfo2.getBand());
                sb.append(",");
                sb.append(fmStationInfo2.getFreq());
                sb.append(",");
                sb.append(fmStationInfo2.getStationName());
                if (i3 != size - 1) {
                    sb.append("#");
                }
            }
            LogUtils.print(TAG, "allStationInfo: " + sb.toString());
            AllStationInfoUtil.setAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY, sb.toString());
            StringBuilder sb2 = new StringBuilder();
            for (i2 = 0; i2 < size; i2++) {
                FmStationInfo fmStationInfo3 = this.mAllStationInfoList.get(i2);
                sb2.append(fmStationInfo3.getFreq());
                sb2.append(",");
                sb2.append(fmStationInfo3.getStationName());
                if (i2 != size - 1) {
                    sb2.append("#");
                }
            }
            LogUtils.print(TAG, "allStationInfo: " + sb2.toString());
            RdsPsInfoUtil.setRdsPsEditData(this.mContext, FmConstants.RDS_PS_EDIT_KEY, sb2.toString());
            this.mAdapter.notifyDataSetChanged();
            OnFmStationInfoListener onFmStationInfoListener = this.mFmStationInfoListener;
            if (onFmStationInfoListener != null) {
                onFmStationInfoListener.onUpdateStationName(i, str);
            }
        }
    }

    public void setFmStationInfoListener(OnFmStationInfoListener onFmStationInfoListener) {
        this.mFmStationInfoListener = onFmStationInfoListener;
    }

    @Override // com.android.fmradio.views.AllStationInfoAdapter.OnAllStationInfoAdapterClickListener
    public void onEdit(int i) {
        LogUtils.print(TAG, "freq: " + i);
        FmStationNameEditFragment fmStationNameEditFragment = new FmStationNameEditFragment();
        fmStationNameEditFragment.setFmStationNameEditListener(this);
        fmStationNameEditFragment.setStationFreq(i);
        fmStationNameEditFragment.show(getActivity().getFragmentManager(), "");
    }

    @Override // com.android.fmradio.views.AllStationInfoAdapter.OnAllStationInfoAdapterClickListener
    public void onDelete(int i) {
        LogUtils.print(TAG, "freq: " + i);
        int size = this.mAllStationInfoList.size();
        int i2 = 0;
        while (true) {
            if (i2 >= size) {
                break;
            }
            if (this.mAllStationInfoList.get(i2).getFreq() == i) {
                this.mAllStationInfoList.remove(i2);
                OnFmStationInfoListener onFmStationInfoListener = this.mFmStationInfoListener;
                if (onFmStationInfoListener != null) {
                    onFmStationInfoListener.onUpdateStationName(i, "");
                }
            } else {
                i2++;
            }
        }
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            int size2 = this.mFMStationInfoList.size();
            int i3 = 0;
            while (true) {
                if (i3 >= size2) {
                    break;
                }
                if (this.mFMStationInfoList.get(i3).getFreq() == i) {
                    this.mFMStationInfoList.remove(i3);
                    break;
                }
                i3++;
            }
        } else {
            int size3 = this.mAMStationInfoList.size();
            int i4 = 0;
            while (true) {
                if (i4 >= size3) {
                    break;
                }
                if (this.mAMStationInfoList.get(i4).getFreq() == i) {
                    this.mAMStationInfoList.remove(i4);
                    break;
                }
                i4++;
            }
        }
        StringBuilder sb = new StringBuilder();
        int size4 = this.mAllStationInfoList.size();
        for (int i5 = 0; i5 < size4; i5++) {
            FmStationInfo fmStationInfo = this.mAllStationInfoList.get(i5);
            sb.append(fmStationInfo.getBand());
            sb.append(",");
            sb.append(fmStationInfo.getFreq());
            sb.append(",");
            sb.append(fmStationInfo.getStationName());
            if (i5 != size4 - 1) {
                sb.append("#");
            }
        }
        AllStationInfoUtil.setAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY, sb.toString());
        StringBuilder sb2 = new StringBuilder();
        for (int i6 = 0; i6 < size4; i6++) {
            FmStationInfo fmStationInfo2 = this.mAllStationInfoList.get(i6);
            sb2.append(fmStationInfo2.getFreq());
            sb2.append(",");
            sb2.append(fmStationInfo2.getStationName());
            if (i6 != size4 - 1) {
                sb2.append("#");
            }
        }
        LogUtils.print(TAG, "allStationInfo: " + sb2.toString());
        RdsPsInfoUtil.setRdsPsEditData(this.mContext, FmConstants.RDS_PS_EDIT_KEY, sb2.toString());
        this.mAdapter.notifyDataSetChanged();
    }
}
