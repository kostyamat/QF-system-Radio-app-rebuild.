package com.qf.clientsdk;

import android.os.SystemProperties;
import android.util.Log;
import com.qf.clientsdk.listeners.IVehicleTool;
import com.qf.clientsdk.pojo.STEERTYPE;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public class QFVehicleManager extends IBaseManager {
    private static final String TAG = QFVehicleManager.class.getSimpleName();
    private static QFVehicleManager mManager;
    private CopyOnWriteArrayList<IVehicleTool> mIVehicleToolList = new CopyOnWriteArrayList<>();

    private interface DoCallback {
        void doLocalCallback(IVehicleTool iVehicleTool);
    }

    private QFVehicleManager() {
    }

    public static QFVehicleManager getInstance() {
        if (mManager == null) {
            synchronized (QFVehicleManager.class) {
                mManager = new QFVehicleManager();
            }
        }
        return mManager;
    }

    public void registerVehicleTool(IVehicleTool iVehicleTool) {
        if (!this.mIVehicleToolList.contains(iVehicleTool)) {
            Log.i(TAG, "registerVehicleTool - tool: " + iVehicleTool);
        }
        this.mIVehicleToolList.add(iVehicleTool);
    }

    public void unRegisterVehicleTool(IVehicleTool iVehicleTool) {
        if (this.mIVehicleToolList.contains(iVehicleTool)) {
            Log.i(TAG, "unRegisterVehicleTool - tool: " + iVehicleTool);
        }
        this.mIVehicleToolList.remove(iVehicleTool);
    }

    private void doCallback(DoCallback doCallback) {
        if (this.mIVehicleToolList != null) {
            Log.i(TAG, "doCallback - callback: " + doCallback + " - mIVehicleToolList: " + this.mIVehicleToolList);
            for (IVehicleTool iVehicleTool : this.mIVehicleToolList) {
                Log.i(TAG, "doCallback - listener: " + iVehicleTool);
                doCallback.doLocalCallback(iVehicleTool);
            }
        }
    }

    protected void notifyHandBrake(final boolean z) {
        doCallback(new DoCallback() { // from class: com.qf.clientsdk.QFVehicleManager.1
            @Override // com.qf.clientsdk.QFVehicleManager.DoCallback
            public void doLocalCallback(IVehicleTool iVehicleTool) {
                iVehicleTool.onHandBrake(z);
            }
        });
    }

    protected void notifyHandLight(final boolean z) {
        doCallback(new DoCallback() { // from class: com.qf.clientsdk.QFVehicleManager.2
            @Override // com.qf.clientsdk.QFVehicleManager.DoCallback
            public void doLocalCallback(IVehicleTool iVehicleTool) {
                iVehicleTool.onHeadLightChange(z);
            }
        });
    }

    public boolean getHandBrakeState() {
        return this.mAbsMcuProessor.getHandBrakeState();
    }

    public void setSteerKeyType(STEERTYPE steertype) {
        this.mMcuSender.setSteerKeyType(steertype.toIntType());
    }

    public STEERTYPE getSeerKeyType() {
        return STEERTYPE.toSteerType(this.mAbsMcuProessor.getSeerKeyType());
    }

    public void setPowerAmpVol(int i) {
        this.mMcuSender.setPowerAmpVol(i);
    }

    public int getPowerAmpVol() {
        return this.mAbsMcuProessor.getpowerAmpVol();
    }

    public boolean getHeadLightState() {
        return SystemProperties.getBoolean("sys.qf.vehicle.headlight_state", false);
    }
}

