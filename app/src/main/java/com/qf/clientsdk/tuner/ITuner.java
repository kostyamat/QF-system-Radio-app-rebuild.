package com.qf.clientsdk.tuner;

/* JADX INFO: loaded from: classes.dex */
public interface ITuner {
    byte[] autoScan();

    byte[] onBand(byte b);

    byte[] onFine(boolean z);

    byte[] onLoc(byte b);

    byte[] onNext();

    byte[] onPre();

    byte[] onPresetSave(byte b);

    byte[] onPresetSelect(byte b);

    byte[] onRadioArea(byte b);

    byte[] onSeek(boolean z);

    byte[] onTune(int i);

    byte[] setPresetList(byte[] bArr);

    byte[] setRdsAFSwitch();

    byte[] setRdsPtyType(byte b);

    byte[] setRdsSwitch(byte b);

    byte[] setRdsTASwitch();

    byte[] stopScan();

    byte[] tuneExt(byte b, byte b2, byte b3, int i);
}

