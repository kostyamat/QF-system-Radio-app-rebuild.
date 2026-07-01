package com.qf.clientsdk.tuner;

import android.util.Log;
import com.qf.clientsdk.utils.ByteTool;

/* JADX INFO: loaded from: classes.dex */
public class TunerCmdFactory implements ITuner {
    private static final byte AUTO_SCAN_BEGIN = 5;
    private static final byte AUTO_SCAN_STOP = 12;
    private static final byte FINE_DOWN = 4;
    private static final byte FINE_UP = 3;
    private static final byte RDS_AF = 17;
    private static final byte RDS_EON = 20;
    private static final byte RDS_PTY = 21;
    private static final byte RDS_REG = 19;
    private static final byte RDS_TA = 18;
    private static final byte SEEK_DOWN = 2;
    private static final byte SEEK_UP = 1;
    private static final byte SWITCH_BAND = 6;
    private static final byte SWITCH_LOC = 7;
    private static final byte TUNE_AREA = 10;
    private static final byte TUNE_AS = 8;
    private static final byte TUNE_FREQUENCY = 0;
    private static final byte TUNE_NEXT_KEY = 14;
    private static final byte TUNE_PRESET_SAVE = 11;
    private static final byte TUNE_PRESET_SELECT = 13;
    private static final byte TUNE_PRE_KEY = 15;
    private static final byte TUNE_PS = 9;
    private static final byte TUNE_ST = 16;
    private static TunerCmdFactory instance;
    private static final String TAG = TunerCmdFactory.class.getSimpleName();
    private static final Object mLock = new Object();

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onBand(byte b) {
        return new byte[]{-96, 6, b, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onFine(boolean z) {
        byte[] bArr = new byte[4];
        bArr[0] = -96;
        if (z) {
            bArr[1] = 4;
        } else {
            bArr[1] = 3;
        }
        bArr[2] = TUNE_FREQUENCY;
        bArr[3] = TUNE_FREQUENCY;
        return bArr;
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onLoc(byte b) {
        return new byte[]{-96, 7, b, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onPresetSave(byte b) {
        return new byte[]{-96, 11, b, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onPresetSelect(byte b) {
        return new byte[]{-96, TUNE_PRESET_SELECT, b, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onRadioArea(byte b) {
        return new byte[]{-96, 10, b, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onSeek(boolean z) {
        byte[] bArr = new byte[4];
        bArr[0] = -96;
        if (z) {
            bArr[1] = 2;
        } else {
            bArr[1] = 1;
        }
        bArr[2] = TUNE_FREQUENCY;
        bArr[3] = TUNE_FREQUENCY;
        return bArr;
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] setRdsPtyType(byte b) {
        return new byte[]{-96, RDS_PTY, b, TUNE_FREQUENCY};
    }

    private TunerCmdFactory() {
    }

    public static TunerCmdFactory getInstance() {
        if (instance == null) {
            synchronized (mLock) {
                if (instance == null) {
                    instance = new TunerCmdFactory();
                }
            }
        }
        return instance;
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onTune(int i) {
        byte[] bArrInt2Bytes = ByteTool.int2Bytes(i, 2);
        return new byte[]{-96, TUNE_FREQUENCY, bArrInt2Bytes[1], bArrInt2Bytes[0]};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] tuneExt(byte b, byte b2, byte b3, int i) {
        Log.d(TAG, "tuneExt - band: " + ((int) b) + " - area: " + ((int) b2) + " - freq: " + i);
        byte[] bArrInt2Bytes = ByteTool.int2Bytes(i, 2);
        byte[] bArr = {-96, TUNE_FREQUENCY, (byte) ((b << 4) | b2), bArrInt2Bytes[1], bArrInt2Bytes[0]};
        String str = TAG;
        StringBuilder sb = new StringBuilder();
        sb.append("tuneExt - cmds: ");
        sb.append(ByteTool.ByteToString(bArr));
        Log.d(str, sb.toString());
        return bArr;
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] autoScan() {
        return new byte[]{-96, 8, TUNE_FREQUENCY, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] stopScan() {
        return new byte[]{-96, AUTO_SCAN_STOP, TUNE_FREQUENCY, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onPre() {
        return new byte[]{-96, TUNE_PRE_KEY, TUNE_FREQUENCY, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] onNext() {
        return new byte[]{-96, TUNE_NEXT_KEY, TUNE_FREQUENCY, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] setRdsSwitch(byte b) {
        Log.d(TAG, "setRdsSwitch - - rds: " + ((int) b));
        byte[] bArr = {-94, b};
        Log.d(TAG, "setRdsSwitch - cmds: " + ByteTool.ByteToString(bArr));
        return bArr;
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] setRdsTASwitch() {
        return new byte[]{-96, RDS_TA, TUNE_FREQUENCY, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] setRdsAFSwitch() {
        return new byte[]{-96, RDS_AF, TUNE_FREQUENCY, TUNE_FREQUENCY};
    }

    @Override // com.qf.clientsdk.tuner.ITuner
    public byte[] setPresetList(byte[] bArr) {
        byte[] bArr2 = new byte[bArr.length + 1];
        bArr2[0] = -95;
        System.arraycopy(bArr, 0, bArr2, 1, bArr.length);
        return bArr2;
    }
}

