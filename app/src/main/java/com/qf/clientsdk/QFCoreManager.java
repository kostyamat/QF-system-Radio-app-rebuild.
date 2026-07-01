package com.qf.clientsdk;

import android.content.Context;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.qf.mcu.IMcuManager;
import android.qf.mcu.McuManager;
import android.util.Log;
import com.qf.clientsdk.utils.LogUtils;
import com.qf.clientsdk.utils.SettingsGlobalDBProxy;

/* JADX INFO: loaded from: classes.dex */
public class QFCoreManager {
    public static final int TRANSACT_ONLY_REQUESPERMISS = 1001;
    public static QFCoreManager mCoreManager;
    private AbsMcuProessor mAbsMcuProessor;
    private Context mContext;
    private ClientSdkParam mParam = null;

    public static QFCoreManager getInstance() {
        if (mCoreManager == null) {
            synchronized (QFCoreManager.class) {
                mCoreManager = new QFCoreManager();
            }
        }
        return mCoreManager;
    }

    public void initCoreManager(ClientSdkParam clientSdkParam) {
        if (this.mParam == null) {
            this.mParam = clientSdkParam;
            this.mContext = this.mParam.getContext();
            DefaultMcuProessor defaultMcuProessor = new DefaultMcuProessor(this.mContext);
            this.mAbsMcuProessor = defaultMcuProessor;
            if (this.mParam.isSetIMcuListener) {
                try {
                    ((McuManager) this.mContext.getSystemService("mcu_service")).RPC_RequestMcuInfoChangedListener(this.mAbsMcuProessor);
                    Log.d("mcuInfo", "设置MCU监听");
                } catch (RemoteException e) {
                    e.printStackTrace();
                    Log.d("mcuInfo", "设置MCU监听异常: " + e.getMessage());
                }
            }
            SettingsGlobalDBProxy.getInstance().initContext(this.mContext);
            requesPermission(this.mContext.getPackageName());
            QFVehicleManager.getInstance().setUpMcuProessor(this.mAbsMcuProessor, defaultMcuProessor);
            QFSystemManager.getInstance().setUpMcuProessor(this.mAbsMcuProessor, defaultMcuProessor);
            return;
        }
        LogUtils.clzLog("QFCoreManager initCoreManager aready!");
    }

    public ClientSdkParam getCoreParam() {
        return this.mParam;
    }

    private void requesPermission(String str) {
        IMcuManager mcuManagerService = getMcuManagerService();
        if (mcuManagerService != null) {
            Parcel parcelObtain = Parcel.obtain();
            Parcel parcelObtain2 = Parcel.obtain();
            try {
                try {
                    LogUtils.clzLog("QFCoreManager writeInterfaceToken=" + mcuManagerService.asBinder().getInterfaceDescriptor());
                    parcelObtain.writeInterfaceToken(mcuManagerService.asBinder().getInterfaceDescriptor());
                    parcelObtain.writeString(str);
                    mcuManagerService.asBinder().transact(1001, parcelObtain, parcelObtain2, 0);
                } catch (RemoteException e) {
                    LogUtils.clzLog("QFCoreManager writeInterfaceToken=" + e);
                    e.printStackTrace();
                }
            } finally {
                parcelObtain2.recycle();
                parcelObtain.recycle();
            }
        }
    }

    public static IMcuManager getMcuManagerService() {
        return IMcuManager.Stub.asInterface(ServiceManager.getService("mcu_service"));
    }
}

