package android.qf.mcu;

import android.os.IBinder;
import android.os.IInterface;

public interface IMcuManager extends IInterface {
    public static abstract class Stub implements IMcuManager {
        public static IMcuManager asInterface(IBinder binder) { return null; }
        @Override
        public IBinder asBinder() { return null; }
    }
}
