package android.qf.mcu;

import android.os.IBinder;
import android.os.RemoteException;

public class McuManager {
    public void RPC_SendMcuMsgData(byte type, byte[] data, int length) throws RemoteException {}
    public void RPC_RequestMcuInfoChangedListener(McuListener listener) throws RemoteException {}
    public IBinder getServiceByName(String name) throws RemoteException { return null; }
}
