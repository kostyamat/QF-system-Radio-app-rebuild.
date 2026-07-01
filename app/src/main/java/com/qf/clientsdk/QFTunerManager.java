package com.qf.clientsdk;

import android.qf.mcu.McuManager;
import com.qf.clientsdk.listeners.ITunerTool;
import com.qf.clientsdk.presenter.TunerPresenter;
import com.qf.clientsdk.tuner.ITuner;
import com.qf.clientsdk.tuner.TunerCmdFactory;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public class QFTunerManager extends IBaseManager {
    private static QFTunerManager mManager;
    private CopyOnWriteArrayList<ITunerTool> mITunerToolList;
    private TunerPresenter<ITunerTool> mTunerPresenter;
    private volatile boolean tunerScanning = false;

    private QFTunerManager() {
        this.mITunerToolList = new CopyOnWriteArrayList<>();
        this.mITunerToolList = new CopyOnWriteArrayList<>();
        this.mTunerPresenter = new TunerPresenter<>(this.mITunerToolList);
    }

    public static QFTunerManager getInstance() {
        if (mManager == null) {
            synchronized (QFTunerManager.class) {
                mManager = new QFTunerManager();
            }
        }
        return mManager;
    }

    public void setTunerTool(ITunerTool iTunerTool) {
        if (this.mITunerToolList.contains(iTunerTool)) {
            return;
        }
        this.mITunerToolList.add(iTunerTool);
    }

    public void removeTunerTool(ITunerTool iTunerTool) {
        if (this.mITunerToolList.contains(iTunerTool)) {
            this.mITunerToolList.remove(iTunerTool);
        }
    }

    public TunerPresenter<ITunerTool> getTunerPresenter() {
        return this.mTunerPresenter;
    }

    public void onRadioArea(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().onRadioArea(b));
        }
    }

    public void onTune(int i) {
        if (getServer() != null) {
            sendCmds(getServer().onTune(i));
        }
    }

    public void tuneExt(byte b, byte b2, byte b3, int i) {
        if (getServer() != null) {
            sendCmds(getServer().tuneExt(b, b2, b3, i));
        }
    }

    public void onBand(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().onBand(b));
        }
    }

    public void onPresetSelect(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().onPresetSelect(b));
        }
    }

    public void onPresetSave(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().onPresetSave(b));
        }
    }

    public void autoScan() {
        if (getServer() != null) {
            sendCmds(getServer().autoScan());
        }
    }

    public void stopScan() {
        if (getServer() != null) {
            sendCmds(getServer().stopScan());
        }
    }

    public void onSeek(boolean z) {
        if (getServer() != null) {
            sendCmds(getServer().onSeek(z));
        }
    }

    public void onFine(boolean z) {
        if (getServer() != null) {
            sendCmds(getServer().onFine(z));
        }
    }

    public void onLoc(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().onLoc(b));
        }
    }

    public void onPre() {
        if (getServer() != null) {
            sendCmds(getServer().onPre());
        }
    }

    public void onNext() {
        if (getServer() != null) {
            sendCmds(getServer().onNext());
        }
    }

    public void setRdsSwitch(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().setRdsSwitch(b));
        }
    }

    public void setRdsPtyType(byte b) {
        if (getServer() != null) {
            sendCmds(getServer().setRdsPtyType(b));
        }
    }

    public void setRdsTASwitch() {
        if (getServer() != null) {
            sendCmds(getServer().setRdsTASwitch());
        }
    }

    public void setRdsAFSwitch() {
        if (getServer() != null) {
            sendCmds(getServer().setRdsAFSwitch());
        }
    }

    public void setPresetList(byte[] bArr) {
        if (getServer() != null) {
            sendCmds(getServer().setPresetList(bArr));
        }
    }

    public boolean mute() {
        getServer();
        return false;
    }

    public boolean unMute() {
        getServer();
        return false;
    }

    public boolean isMuted() {
        getServer();
        return false;
    }

    public void openRDSSwitcher(boolean z) {
        getServer();
    }

    public void openTASwitcher(boolean z) {
        getServer();
    }

    public void openPTYSwitcher(boolean z) {
        getServer();
    }

    public void openAFSwitcher(boolean z) {
        getServer();
    }

    public void openREGSwitcher(boolean z) {
        getServer();
    }

    public void requestSetRadioAntennaSupply(int i) {
        getServer();
    }

    public void reportRds_TA_PlayState(boolean z) {
        getServer();
    }

    public void requestSendTunerData(byte[] bArr) {
        if (getServer() == null || bArr == null || bArr.length <= 0) {
            return;
        }
        sendCmds(bArr);
    }

    public void requestSendCurrentFrequencyRdsInfo(byte b, int i, int i2, byte[] bArr) {
        if (getServer() == null || bArr == null) {
            return;
        }
        int length = bArr.length;
    }

    private ITuner getServer() {
        return TunerCmdFactory.getInstance();
    }

    private void sendCmds(byte[] bArr) {
        if (bArr == null || bArr.length <= 0) {
            return;
        }
        try {
            McuManager mcuManager = (McuManager) QFCoreManager.getInstance().getCoreParam().getContext().getSystemService("mcu_service");
            byte[] bArr2 = new byte[bArr.length - 1];
            System.arraycopy(bArr, 1, bArr2, 0, bArr2.length);
            mcuManager.RPC_SendMcuMsgData(bArr[0], bArr2, bArr2.length);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isTunerScanning() {
        return this.tunerScanning;
    }

    public void setTunerScanning(boolean z) {
        this.tunerScanning = z;
    }
}

