package com.android.fmradio;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.utils.AllStationInfoUtil;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class FmStationNameEditFragment extends DialogFragment implements View.OnClickListener {
    private static final String TAG = FmStationNameEditFragment.class.getSimpleName();
    private Context mContext;
    private EditText mETStationName;
    private OnFmStationNameEditListener mOnFmStationNameEditListener;
    private float mScale = 1.0f;
    private int mStationFreq;
    private TextView mTVStation;

    public interface OnFmStationNameEditListener {
        void onUpdateStationName(int i, String str);
    }

    public void setStationFreq(int i) {
        this.mStationFreq = i;
        SystemProperties.set("sys.qf.station_freq", String.valueOf(i));
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle bundle) {
        LogUtils.print(TAG, "start");
        setStyle(1, 0);
        super.onCreate(bundle);
        this.mContext = getActivity();
        this.mStationFreq = SystemProperties.getInt("sys.qf.station_freq", 0);
        LogUtils.print(TAG, "mStationFreq: " + this.mStationFreq);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStart() {
        LogUtils.print(TAG, "start");
        getDialog().getWindow().setLayout(this.mContext.getResources().getDimensionPixelSize(com.android.fmradio.ext.R.dimen.dp_w560), (int) (this.mContext.getResources().getDimensionPixelSize(com.android.fmradio.ext.R.dimen.dp_h400) * this.mScale));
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
        View viewInflate = layoutInflater.inflate(com.android.fmradio.ext.R.layout.fragment_all_station_edit, viewGroup);
        initView(viewInflate);
        return viewInflate;
    }

    private void initView(View view) {
        this.mScale = ((FmMainActivity) this.mContext).getScale();
        LogUtils.print(TAG, "mScale: " + this.mScale);
        this.mTVStation = (TextView) view.findViewById(com.android.fmradio.ext.R.id.tv_station);
        this.mTVStation.setText(FmUtils.formatStation(this.mContext, this.mStationFreq));
        this.mETStationName = (EditText) view.findViewById(com.android.fmradio.ext.R.id.et_station_name);
        initStationName();
        ImageButton imageButton = (ImageButton) view.findViewById(com.android.fmradio.ext.R.id.btn_decrease);
        ImageButton imageButton2 = (ImageButton) view.findViewById(com.android.fmradio.ext.R.id.btn_increase);
        imageButton.setOnClickListener(this);
        imageButton2.setOnClickListener(this);
        Button button = (Button) view.findViewById(com.android.fmradio.ext.R.id.btn_ok);
        Button button2 = (Button) view.findViewById(com.android.fmradio.ext.R.id.btn_cancel);
        button.setOnClickListener(this);
        button2.setOnClickListener(this);
        int dimensionPixelOffset = (int) (getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h80) * this.mScale);
        ViewGroup.LayoutParams layoutParams = imageButton.getLayoutParams();
        layoutParams.width = dimensionPixelOffset;
        layoutParams.height = dimensionPixelOffset;
        imageButton.setLayoutParams(layoutParams);
        ViewGroup.LayoutParams layoutParams2 = imageButton2.getLayoutParams();
        layoutParams2.width = dimensionPixelOffset;
        layoutParams2.height = dimensionPixelOffset;
        imageButton2.setLayoutParams(layoutParams2);
        float dimensionPixelOffset2 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h90);
        this.mTVStation.setMaxHeight((int) (this.mScale * dimensionPixelOffset2));
        this.mTVStation.setMinHeight((int) (dimensionPixelOffset2 * this.mScale));
        int dimensionPixelOffset3 = (int) (getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_w180) * this.mScale);
        int dimensionPixelOffset4 = (int) (getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h60) * this.mScale);
        ViewGroup.LayoutParams layoutParams3 = button.getLayoutParams();
        layoutParams3.width = dimensionPixelOffset3;
        layoutParams3.height = dimensionPixelOffset4;
        button.setLayoutParams(layoutParams3);
        ViewGroup.LayoutParams layoutParams4 = button2.getLayoutParams();
        layoutParams4.width = dimensionPixelOffset3;
        layoutParams4.height = dimensionPixelOffset4;
        button2.setLayoutParams(layoutParams4);
    }

    private void initStationName() {
        String allStationInfoData = AllStationInfoUtil.getAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY);
        if (TextUtils.isEmpty(allStationInfoData)) {
            return;
        }
        for (String str : allStationInfoData.split("#")) {
            String[] strArrSplit = str.split(",");
            if (Integer.valueOf(strArrSplit[1]).intValue() == this.mStationFreq) {
                this.mETStationName.setText(strArrSplit[2]);
            }
        }
    }

    private void updateStationName(int i) {
        this.mETStationName.setText("");
        String allStationInfoData = AllStationInfoUtil.getAllStationInfoData(this.mContext, FmConstants.ALL_STATION_INFO_KEY);
        if (TextUtils.isEmpty(allStationInfoData)) {
            return;
        }
        for (String str : allStationInfoData.split("#")) {
            String[] strArrSplit = str.split(",");
            if (Integer.valueOf(strArrSplit[1]).intValue() == i) {
                this.mETStationName.setText(strArrSplit[2]);
                return;
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id = view.getId();
        if (id == com.android.fmradio.ext.R.id.btn_decrease) {
            updateStationFreq(false);
            return;
        }
        if (id == com.android.fmradio.ext.R.id.btn_increase) {
            updateStationFreq(true);
            return;
        }
        if (id != com.android.fmradio.ext.R.id.btn_ok) {
            if (id == com.android.fmradio.ext.R.id.btn_cancel) {
                dismiss();
                return;
            }
            return;
        }
        if (this.mOnFmStationNameEditListener != null) {
            String strTrim = this.mETStationName.getText().toString().trim();
            if (strTrim.isEmpty()) {
                strTrim = " ";
            }
            if (strTrim.contains(",") || strTrim.contains("#")) {
                String str = getString(com.android.fmradio.ext.R.string.str_add_station_error_prompt) + "\t\",\"\t\"#\"";
                LogUtils.print(TAG, str);
                Toast toastMakeText = Toast.makeText(this.mContext, str, 0);
                toastMakeText.setGravity(17, 0, 0);
                toastMakeText.show();
                return;
            }
            LogUtils.print(TAG, "mStationFreq: " + this.mStationFreq + " - stationName: " + strTrim);
            this.mOnFmStationNameEditListener.onUpdateStationName(this.mStationFreq, strTrim);
            Toast toastMakeText2 = Toast.makeText(this.mContext, com.android.fmradio.ext.R.string.str_add_station_prompt, 0);
            toastMakeText2.setGravity(17, 0, 0);
            toastMakeText2.show();
        }
        dismiss();
    }

    private void updateStationFreq(boolean z) {
        int radioAreaAMStep;
        int radioAreaAMMaxFreq;
        int radioAreaAMMinFreq;
        int radioArea = FmUtils.getRadioArea();
        int currentBand = FmStation.getCurrentBand(this.mContext);
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            radioAreaAMStep = FmUtils.getRadioAreaFMStep(radioArea, currentBand);
            radioAreaAMMaxFreq = FmUtils.getRadioAreaFMMaxFreq(radioArea, currentBand);
            radioAreaAMMinFreq = FmUtils.getRadioAreaFMMinFreq(radioArea, currentBand);
        } else {
            radioAreaAMStep = FmUtils.getRadioAreaAMStep(radioArea);
            radioAreaAMMaxFreq = FmUtils.getRadioAreaAMMaxFreq(radioArea);
            radioAreaAMMinFreq = FmUtils.getRadioAreaAMMinFreq(radioArea);
        }
        if (z) {
            int i = this.mStationFreq;
            if (i < radioAreaAMMaxFreq) {
                this.mStationFreq = i + radioAreaAMStep;
            } else {
                this.mStationFreq = radioAreaAMMinFreq;
            }
        } else {
            int i2 = this.mStationFreq;
            if (i2 > radioAreaAMMinFreq) {
                this.mStationFreq = i2 - radioAreaAMStep;
            } else {
                this.mStationFreq = radioAreaAMMaxFreq;
            }
        }
        this.mTVStation.setText(FmUtils.formatStation(this.mContext, this.mStationFreq));
        updateStationName(this.mStationFreq);
    }

    public void setFmStationNameEditListener(OnFmStationNameEditListener onFmStationNameEditListener) {
        this.mOnFmStationNameEditListener = onFmStationNameEditListener;
    }
}
