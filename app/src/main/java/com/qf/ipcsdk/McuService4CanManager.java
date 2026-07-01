package com.qf.ipcsdk;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.qf.mcu.McuManager;
import android.util.Log;
import com.qf.ipcsdk.aidl.IICanControlServer;

/* JADX INFO: loaded from: classes.dex */
public class McuService4CanManager {
    static String TAG = "McuService4CanManager";

    protected static IICanControlServer getMcu4CanService(Context context) {
        IBinder serviceByName;
        McuManager mcuManager = (McuManager) context.getSystemService("mcu_service");
        if (mcuManager != null) {
            try {
                serviceByName = mcuManager.getServiceByName(ServerConstants.SERVER_NAME_IPC4CAN);
            } catch (RemoteException e) {
                e.printStackTrace();
                serviceByName = null;
            }
            if (serviceByName != null) {
                return IICanControlServer.Stub.asInterface(serviceByName);
            }
        }
        return null;
    }

    public static void notifyMcuServiceHandBrake(Context context, boolean z) {
        IICanControlServer mcu4CanService = getMcu4CanService(context);
        if (mcu4CanService != null) {
            try {
                mcu4CanService.onCanTellMeHandBrake(z);
                return;
            } catch (RemoteException e) {
                e.printStackTrace();
                return;
            }
        }
        Log.d(TAG, "notifyMcuServiceHandBrake IICanControlServer NULL!");
    }
}

