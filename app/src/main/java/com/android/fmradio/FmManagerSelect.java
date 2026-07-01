package com.android.fmradio;

import android.content.Context;
import com.android.fmradio.FmConstants;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class FmManagerSelect {
    private static final String TAG = FmManagerSelect.class.getSimpleName();
    private final Context mContext;
    private TunerManagerForExt mTunerManagerForExt;

    public boolean closeDev() {
        return true;
    }

    public boolean openDev() {
        return true;
    }

    public boolean setAudioPathEnable(FmConstants.AudioPath audioPath, boolean z) {
        return true;
    }

    public boolean setSpeakerEnable(FmConstants.AudioPath audioPath, boolean z) {
        return true;
    }

    public FmManagerSelect(Context context) {
        this.mContext = context;
        LogUtils.print(TAG, "FmManagerSelect start");
        this.mTunerManagerForExt = TunerManagerForExt.getInstance();
        this.mTunerManagerForExt.setContext(this.mContext);
    }

    public boolean powerUp(float f) {
        return this.mTunerManagerForExt.powerUp();
    }

    public boolean powerDown() {
        return this.mTunerManagerForExt.powerDown();
    }

    public boolean stopScan() {
        return this.mTunerManagerForExt.stopScan();
    }

    public int[] autoScan(int i) {
        return this.mTunerManagerForExt.autoScan();
    }

    public float seekStation(float f, boolean z) {
        return this.mTunerManagerForExt.onSeek(z);
    }

    public boolean tuneRadio(float f) {
        LogUtils.print(TAG, "frequency: " + f);
        return this.mTunerManagerForExt.onTune(f);
    }

    public int getFreq() {
        return this.mTunerManagerForExt.getFrequency();
    }

    public boolean setVolume(int i) {
        return this.mTunerManagerForExt.setVolume(i);
    }

    public int setMute(boolean z) {
        return this.mTunerManagerForExt.setMute(z);
    }

    public int setRdsMode(boolean z, boolean z2) {
        return this.mTunerManagerForExt.setRds(z);
    }

    public int isRdsSupported() {
        return this.mTunerManagerForExt.isRdsSupport();
    }
}
