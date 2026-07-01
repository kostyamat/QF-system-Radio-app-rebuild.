package com.qf.clientsdk.listeners;

/* JADX INFO: loaded from: classes.dex */
public interface ITunerTool {
    void onCurrentFrequencyPICodeChange(int i);

    void onDABSignalFound(boolean z);

    void onRds_TA_PlayStateChange(boolean z);

    void onReceiveCurrentFrequencyRdsInfo(byte b, int i, int i2, String str, byte[] bArr, String str2);

    void onReceiveTunerData(byte[] bArr);

    void onRequestSendCurrentFrequencyRdsInfo(byte b, int i, int i2, byte[] bArr);

    void onRequestSendTunerData(byte[] bArr);

    void onRequestSetDABPowerSupply(boolean z);

    void onRequestSetDABReset(boolean z);

    void onSetDABAntennaSupply(boolean z);

    void onSetTunerAntennaSupply(int i);

    void onTuneRdsIndicateInfo(byte[] bArr);

    void onTuneRdsInfo(byte[] bArr);

    void onTuneRdsPSInfo(byte[] bArr);

    void onTuneRdsPtyTypeInfo(byte[] bArr);

    void onTuneRdsRTInfo(byte[] bArr);

    void onTunerInfoChanged(byte[] bArr);

    void onTunerPresetListChanged(byte[] bArr);

    void onTunerRangInfoChanged(byte[] bArr);

    void onTunerRdsPSPresetListInfo(byte[] bArr);

    void rdsSwitcherChange(byte b);

    void rds_AFInfoChange(byte b, int i);

    void rds_AFSwitcherChange(byte b);

    void rds_PTYInfoChange(byte b, int i, byte b2);

    void rds_PTYSwitcherChange(byte b);

    void rds_ProgramServiceInfoChange(byte b, int i, String str);

    void rds_RegionSwitcherChange(byte b);

    void rds_TASwitcherChange(byte b);

    void rds_isStereoPlayStation(boolean z);

    void rds_isTAState(boolean z);

    void rds_isTPStation(boolean z);

    void rds_stationNameChange(String str);

    void rds_stationRawTextChange(String str);
}

