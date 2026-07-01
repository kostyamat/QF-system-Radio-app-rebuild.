package com.android.fmradio;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import android.util.Log;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.iface.FmListener;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import com.qf.clientsdk.ClientSdkParam;
import com.qf.clientsdk.QFCoreManager;
import com.qf.clientsdk.QFTunerManager;
import com.qf.clientsdk.listeners.TunerObserver;

/* JADX INFO: loaded from: classes.dex */
public class TunerManagerForExt {
    private static TunerManagerForExt instance;
    private Context mContext;
    private FmMainActivity mFmMainActivity;
    private Handler mHandler;
    private boolean mIsSearching;
    private boolean mTempSearching;
    private static final String TAG = TunerManagerForExt.class.getSimpleName();
    private static final Object mLock = new Object();
    private int mBand = 0;
    private int mPresetIndex = 0;
    private int mFrequency = 0;
    private int[] mPresetList = new int[6];
    private int mLocFlag = 0;
    private int mStFlag = 0;
    private int mRdsPtyType = 0;
    private int mRdsTASwitch = 0;
    private int mRdsAFSwitch = 0;
    private int mRdsSwitch = 0;
    private String mRdsPsInfo = "";
    private String mRdsRTInfo = "";
    private String[] mRdsPsPresetList = new String[6];
    private UITunerObserver tunerObserver = new UITunerObserver();

    public int isRdsSupport() {
        return 0;
    }

    public boolean powerDown() {
        return true;
    }

    public boolean powerUp() {
        return true;
    }

    public int setMute(boolean z) {
        return 1;
    }

    public int setRds(boolean z) {
        return 1;
    }

    public boolean setVolume(int i) {
        return true;
    }

    private class UITunerObserver extends TunerObserver {
        private UITunerObserver() {
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTunerRangInfoChanged(byte[] bArr) {
            TunerManagerForExt.this.mHandler.removeMessages(54);
            Bundle bundle = new Bundle(1);
            bundle.putByteArray(FmListener.KEY_TUNE_RANG_INFO, bArr);
            Message messageObtainMessage = TunerManagerForExt.this.mHandler.obtainMessage(54);
            messageObtainMessage.setData(bundle);
            TunerManagerForExt.this.mHandler.sendMessage(messageObtainMessage);
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTunerInfoChanged(byte[] bArr) {
            byte b = bArr[1];
            int i = b & 1;
            int i2 = (b & 8) >> 3;
            TunerManagerForExt.this.mStFlag = (b & 16) >> 4;
            TunerManagerForExt.this.mLocFlag = (b & 32) >> 5;
            LogUtils.print(TunerManagerForExt.TAG, "onTunerInfoChanged - flag: " + ((int) b) + " - asFlag: " + i + " - psFlag: " + ((b & 2) >> 1) + " - scanFlag: " + ((b & 4) >> 2) + " - seekFlag: " + i2 + " - mStFlag: " + TunerManagerForExt.this.mStFlag + " - mLocFlag: " + TunerManagerForExt.this.mLocFlag + " - mIsSearching: " + TunerManagerForExt.this.mIsSearching + " - mTempSearching: " + TunerManagerForExt.this.mTempSearching);
            TunerManagerForExt.this.mIsSearching = i == 1 || i2 == 1;
            if (i != 1 || TunerManagerForExt.this.mTempSearching) {
                if (i == 0 && TunerManagerForExt.this.mTempSearching) {
                    TunerManagerForExt.this.mTempSearching = false;
                    TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(51));
                }
            } else {
                TunerManagerForExt.this.mTempSearching = true;
            }
            LogUtils.print(TunerManagerForExt.TAG, "mIsSearching: " + TunerManagerForExt.this.mIsSearching + " - mTempSearching: " + TunerManagerForExt.this.mTempSearching + " - asFlag: " + i + " - seekFlag: " + i2);
            TunerManagerForExt.this.mHandler.removeMessages(55);
            TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(55));
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTunerPresetListChanged(byte[] bArr) {
            TunerManagerForExt.this.mBand = bArr[1] & 255;
            FmStation.setCurrentBand(TunerManagerForExt.this.mContext, TunerManagerForExt.this.mBand);
            TunerManagerForExt.this.mPresetIndex = bArr[2] & 255;
            TunerManagerForExt.this.mFrequency = FmUtils.bytes2Int(new byte[]{bArr[4], bArr[3]});
            FmStation.setCurrentStation(TunerManagerForExt.this.mContext, TunerManagerForExt.this.mFrequency);
            String str = " - mBand: " + TunerManagerForExt.this.mBand + " - mPresetIndex: " + TunerManagerForExt.this.mPresetIndex + " - mFrequency: " + TunerManagerForExt.this.mFrequency;
            for (int i = 0; i < 6; i++) {
                int i2 = (i * 2) + 5;
                TunerManagerForExt.this.mPresetList[i] = FmUtils.bytes2Int(new byte[]{bArr[i2 + 1], bArr[i2]});
                str = str + " - index: " + i + " - preset: " + TunerManagerForExt.this.mPresetList[i];
            }
            LogUtils.print(TunerManagerForExt.TAG, str);
            TunerManagerForExt.this.mHandler.removeMessages(56);
            TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(56));
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTuneRdsInfo(byte[] bArr) {
            byte b = bArr[1];
            TunerManagerForExt.this.mRdsAFSwitch = b & 1;
            TunerManagerForExt.this.mRdsTASwitch = (b & 2) >> 1;
            SystemProperties.set("persist.sys.rds_info", TunerManagerForExt.this.mRdsAFSwitch + "-" + TunerManagerForExt.this.mRdsTASwitch);
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsInfo - flag: " + ((int) b) + " - mRdsAFSwitch: " + TunerManagerForExt.this.mRdsAFSwitch + " - mRdsTASwitch: " + TunerManagerForExt.this.mRdsTASwitch);
            TunerManagerForExt.this.mHandler.removeMessages(57);
            TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(57));
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTuneRdsIndicateInfo(byte[] bArr) {
            byte b = bArr[1];
            TunerManagerForExt.this.mRdsSwitch = (b & 4) >> 2;
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsIndicateInfo - flag: " + ((int) b) + " - mRdsSwitch: " + TunerManagerForExt.this.mRdsSwitch);
            if (TunerManagerForExt.this.mRdsSwitch == 0) {
                TunerManagerForExt.this.mRdsPsInfo = "";
                TunerManagerForExt.this.mHandler.removeMessages(59);
                TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(59));
                TunerManagerForExt.this.mRdsRTInfo = "None";
                TunerManagerForExt.this.mHandler.removeMessages(60);
                TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(60));
            }
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTuneRdsPtyTypeInfo(byte[] bArr) {
            TunerManagerForExt.this.mRdsPtyType = bArr[1] & 255;
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsPtyTypeInfo - mRdsPtyType: " + TunerManagerForExt.this.mRdsPtyType);
            TunerManagerForExt.this.mHandler.removeMessages(58);
            TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(58));
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTuneRdsPSInfo(byte[] bArr) {
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsPSInfo - len: " + bArr.length + " - data: " + FmUtils.ByteToString(bArr));
            byte[] bArr2 = new byte[8];
            System.arraycopy(bArr, 1, bArr2, 0, 8);
            int i = 0;
            for (int i2 = 0; i2 < 8; i2++) {
                if (bArr2[i2] == 44 || bArr2[i2] == 35) {
                    LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsPSInfo - has char 0x2c(,) or 0x23(#)");
                    return;
                } else {
                    if (bArr2[i2] <= 32) {
                        i++;
                    }
                }
            }
            if (i == 8) {
                LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsPSInfo - all char is 0x20");
                return;
            }
            TunerManagerForExt.this.mRdsPsInfo = new String(bArr2);
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsPSInfo - mRdsPsInfo: " + TunerManagerForExt.this.mRdsPsInfo);
            TunerManagerForExt.this.mHandler.removeMessages(59);
            TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(59));
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTuneRdsRTInfo(byte[] bArr) {
            byte[] bArr2 = new byte[bArr.length - 3];
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsRTInfo - len: " + bArr.length + " - data: " + FmUtils.ByteToString(bArr));
            System.arraycopy(bArr, 1, bArr2, 0, bArr.length + (-3));
            TunerManagerForExt.this.mRdsRTInfo = new String(bArr2);
            LogUtils.print(TunerManagerForExt.TAG, "onTuneRdsRTInfo - mRdsRTInfo: " + TunerManagerForExt.this.mRdsRTInfo);
            TunerManagerForExt.this.mHandler.removeMessages(60);
            TunerManagerForExt.this.mHandler.sendMessage(TunerManagerForExt.this.mHandler.obtainMessage(60));
        }

        @Override // com.qf.clientsdk.listeners.TunerObserver, com.qf.clientsdk.listeners.ITunerTool
        public void onTunerRdsPSPresetListInfo(byte[] bArr) {
            TunerManagerForExt.this.mBand = bArr[1] & 255;
            FmStation.setCurrentBand(TunerManagerForExt.this.mContext, TunerManagerForExt.this.mBand);
            String str = "onTunerRdsPSPresetListInfo - mBand: " + TunerManagerForExt.this.mBand;
            for (int i = 0; i < 6; i++) {
                byte[] bArr2 = new byte[8];
                System.arraycopy(bArr, (i * 8) + 2, bArr2, 0, 8);
                TunerManagerForExt.this.mRdsPsPresetList[i] = new String(bArr2);
                str = str + " - index: " + i + " - preset_rds_ps: " + TunerManagerForExt.this.mRdsPsPresetList[i];
            }
            LogUtils.print(TunerManagerForExt.TAG, str);
        }
    }

    private TunerManagerForExt() {
    }

    public static TunerManagerForExt getInstance() {
        if (instance == null) {
            synchronized (mLock) {
                if (instance == null) {
                    instance = new TunerManagerForExt();
                }
            }
        }
        return instance;
    }

    public Context getContext() {
        return this.mContext;
    }

    public void setContext(Context context) {
        this.mContext = context;
    }

    public void init(FmMainActivity fmMainActivity) {
        this.mFmMainActivity = fmMainActivity;
        this.mHandler = this.mFmMainActivity.getHandler();
        QFCoreManager.getInstance().initCoreManager(new ClientSdkParam(fmMainActivity.getApplicationContext(), "ext_radio", ClientSdkParam.SDKAPI.DEFALUT));
        QFTunerManager.getInstance().setTunerTool(this.tunerObserver);
    }

    public boolean isScanning() {
        return this.mIsSearching;
    }

    public void onRadioArea(int i) {
        LogUtils.print(TAG, "radioArea: " + i);
        QFTunerManager.getInstance().onRadioArea((byte) i);
    }

    public boolean onTune(float f) {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
            f *= 100.0f;
        }
        int i = (int) f;
        LogUtils.print(TAG, "mBand: " + this.mBand + " - freq: " + i);
        QFTunerManager.getInstance().onTune(i);
        return true;
    }

    public boolean onTuneExt(int i) {
        LogUtils.print(TAG, "mBand: " + this.mBand + " - freq: " + i);
        QFTunerManager.getInstance().onTune(i);
        return true;
    }

    public void onBand(byte b) {
        LogUtils.print(TAG, "band: " + ((int) b));
        QFTunerManager.getInstance().onBand(b);
    }

    public void onPresetSelect(byte b) {
        QFTunerManager.getInstance().onPresetSelect(b);
    }

    public void onPresetSave(byte b) {
        QFTunerManager.getInstance().onPresetSave(b);
    }

    public int[] autoScan() {
        LogUtils.print(TAG, "start");
        QFTunerManager.getInstance().autoScan();
        return new int[]{-100};
    }

    public boolean stopScan() {
        LogUtils.print(TAG, "start");
        QFTunerManager.getInstance().stopScan();
        return true;
    }

    public void onFine(boolean z) {
        LogUtils.print(TAG, "isDownSeek: " + z);
        QFTunerManager.getInstance().onFine(z);
    }

    public float onSeek(boolean z) {
        LogUtils.print(TAG, "isDownSeek: " + z);
        QFTunerManager.getInstance().onSeek(z);
        return 0.0f;
    }

    public void onLoc(int i) {
        QFTunerManager.getInstance().onLoc((byte) i);
    }

    public void onPre() {
        LogUtils.print(TAG, "start");
        QFTunerManager.getInstance().onPre();
    }

    public void onNext() {
        LogUtils.print(TAG, "start");
        QFTunerManager.getInstance().onNext();
    }

    public void setFrequency(int i) {
        this.mFrequency = i;
        Log.d(TAG, "setFrequency - mFrequency: " + this.mFrequency);
    }

    public void setRdsSwitch() {
        QFTunerManager.getInstance().setRdsSwitch(FmUtils.isRDSEnable() ? (byte) 1 : (byte) 0);
    }

    public int getRdsPtyType() {
        return this.mRdsPtyType;
    }

    public void setRdsPtyType(int i) {
        this.mRdsPtyType = i;
        QFTunerManager.getInstance().setRdsPtyType((byte) this.mRdsPtyType);
    }

    public int getRdsTASwitch() {
        return this.mRdsTASwitch;
    }

    public void setRdsTASwitch() {
        QFTunerManager.getInstance().setRdsTASwitch();
    }

    public int getRdsAFSwitch() {
        return this.mRdsAFSwitch;
    }

    public void setRdsAFSwitch() {
        QFTunerManager.getInstance().setRdsAFSwitch();
    }

    public int getRdsSwitch() {
        return this.mRdsSwitch;
    }

    public String getRdsPsInfo() {
        return this.mRdsPsInfo;
    }

    public String getRdsRTInfo() {
        return this.mRdsRTInfo;
    }

    public int getBand() {
        return this.mBand;
    }

    public int getPresetIndex() {
        return this.mPresetIndex;
    }

    public int getFrequency() {
        return this.mFrequency;
    }

    public int[] getPresetList() {
        return this.mPresetList;
    }

    public String[] getRdsPsPresetList() {
        return this.mRdsPsPresetList;
    }

    public int getLocFlag() {
        return this.mLocFlag;
    }

    public int getStFlag() {
        return this.mStFlag;
    }

    public void setPresetList(byte[] bArr) {
        QFTunerManager.getInstance().setPresetList(bArr);
    }
}

