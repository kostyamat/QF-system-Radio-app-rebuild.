package com.qf.clientsdk;

import android.content.Context;
import android.os.RemoteException;
import android.qf.mcu.McuManager;
import android.util.Log;
import com.qf.clientsdk.SettingsDBConstants;
import com.qf.clientsdk.listeners.ITunerTool;
import com.qf.clientsdk.presenter.TunerPresenter;
import com.qf.clientsdk.utils.ByteTool;
import com.qf.clientsdk.utils.SettingsGlobalDBProxy;

/* JADX INFO: loaded from: classes.dex */
public class DefaultMcuProessor extends AbsMcuProessor implements IMcuSender {
    public DefaultMcuProessor(Context context) {
        super(context);
    }

    public void onMcuInfoChanged(byte[] bArr) {
        int i = bArr[0] & 255;
        Log.d("DefaultMcuProessor", "receive mcu data: " + ByteTool.ByteToString(bArr));
        if (i != 25) {
            if (i == 34) {
                QFVehicleManager.getInstance().notifyHandLight(bArr[1] == 0);
            }
            if (i == 35) {
                QFVehicleManager.getInstance().notifyHandBrake(bArr[1] == 1);
                return;
            }
            switch (i) {
                case McuTunerConstant.CMD_MCU2ARM_TUNER_INFO /* 176 */:
                case McuTunerConstant.CMD_MCU2ARM_PRESET_LIST_INFO /* 177 */:
                case McuTunerConstant.CMD_MCU2ARM_FREQ_RANG_INFO /* 178 */:
                case McuTunerConstant.CMD_MCU2ARM_TUNER_RDS_INFO /* 179 */:
                case McuTunerConstant.CMD_MCU2ARM_TUNER_RDS_INDICATE_INFO /* 180 */:
                case McuTunerConstant.CMD_MCU2ARM_TUNER_RDS_PTY_TYPE_INFO /* 181 */:
                case McuTunerConstant.CMD_MCU2ARM_TUNER_RDS_PS_INFO /* 182 */:
                case McuTunerConstant.CMD_MCU2ARM_TUNER_RDS_RT_INFO /* 183 */:
                case McuTunerConstant.CMD_MCU2ARM_RDS_PS_PRESET_LIST_INFO /* 184 */:
                    TunerPresenter<ITunerTool> tunerPresenter = QFTunerManager.getInstance().getTunerPresenter();
                    if (tunerPresenter != null) {
                        tunerPresenter.handleTunerRawData(bArr);
                    }
                    break;
            }
        }
    }

    @Override // com.qf.clientsdk.AbsMcuProessor
    boolean getHandBrakeState() {
        return SettingsGlobalDBProxy.getInstance().getInt(SettingsDBConstants.Global.HADN_BRAKE, 1) == 1;
    }

    @Override // com.qf.clientsdk.AbsMcuProessor
    int getSeerKeyType() {
        return SettingsGlobalDBProxy.getInstance().getInt(SettingsDBConstants.Global.STEER_TYPE, 1);
    }

    @Override // com.qf.clientsdk.IMcuSender
    public void setSteerKeyType(int i) {
        byte[] bArr = {1, (byte) i};
        McuManager mcuManager = (McuManager) this.mContext.getSystemService("mcu_service");
        try {
            mcuManager.RPC_SendMcuMsgData((byte) 24, bArr, bArr.length);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        byte[] bArr2 = {1};
        try {
            mcuManager.RPC_SendMcuMsgData((byte) 25, bArr2, bArr2.length);
        } catch (RemoteException e2) {
            e2.printStackTrace();
        }
    }

    @Override // com.qf.clientsdk.AbsMcuProessor
    int getpowerAmpVol() {
        return SettingsGlobalDBProxy.getInstance().getInt(SettingsDBConstants.Global.AMP_VOL_TYPE, 0);
    }

    @Override // com.qf.clientsdk.IMcuSender
    public void setPowerAmpVol(int i) {
        byte[] bArr = {2, (byte) i};
        try {
            ((McuManager) this.mContext.getSystemService("mcu_service")).RPC_SendMcuMsgData((byte) 24, bArr, bArr.length);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override // com.qf.clientsdk.IMcuSender
    public void setArmReboot2Mcu() {
        byte[] bArr = {3};
        try {
            ((McuManager) this.mContext.getSystemService("mcu_service")).RPC_SendMcuMsgData((byte) 24, bArr, bArr.length);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override // com.qf.clientsdk.IMcuSender
    public void setCanUartBps(int i) {
        byte[] bArr = {5, (byte) i};
        try {
            ((McuManager) this.mContext.getSystemService("mcu_service")).RPC_SendMcuMsgData((byte) 24, bArr, bArr.length);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override // com.qf.clientsdk.IMcuSender
    public void resetAudioSettings() {
        byte[] bArr = {6};
        try {
            ((McuManager) this.mContext.getSystemService("mcu_service")).RPC_SendMcuMsgData((byte) 24, bArr, bArr.length);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}

