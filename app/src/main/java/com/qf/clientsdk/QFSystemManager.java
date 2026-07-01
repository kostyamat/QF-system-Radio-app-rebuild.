package com.qf.clientsdk;

/* JADX INFO: loaded from: classes.dex */
public class QFSystemManager extends IBaseManager {
    public static final int CAN_UART_BPS_115200 = 1;
    public static final int CAN_UART_BPS_19200 = 2;
    public static final int CAN_UART_BPS_38400 = 0;
    private static QFSystemManager mManager;

    public static QFSystemManager getInstance() {
        if (mManager == null) {
            synchronized (QFSystemManager.class) {
                mManager = new QFSystemManager();
            }
        }
        return mManager;
    }

    public void callMcuArmRebootCmd() {
        this.mMcuSender.setArmReboot2Mcu();
    }

    public void setCanUartBps(int i) {
        this.mMcuSender.setCanUartBps(i);
    }

    public void callMcuResetAudioSettings() {
        this.mMcuSender.resetAudioSettings();
    }
}

