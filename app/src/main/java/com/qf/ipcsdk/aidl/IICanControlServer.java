package com.qf.ipcsdk.aidl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes.dex */
public interface IICanControlServer extends IInterface {

    public static class Default implements IICanControlServer {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.qf.ipcsdk.aidl.IICanControlServer
        public void onCanTellMeHandBrake(boolean z) throws RemoteException {
        }
    }

    void onCanTellMeHandBrake(boolean z) throws RemoteException;

    public static abstract class Stub extends Binder implements IICanControlServer {
        private static final String DESCRIPTOR = "com.qf.ipcsdk.aidl.IICanControlServer";
        static final int TRANSACTION_onCanTellMeHandBrake = 1;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IICanControlServer asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IICanControlServer)) {
                return (IICanControlServer) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i != 1) {
                if (i == 1598968902) {
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                }
                return super.onTransact(i, parcel, parcel2, i2);
            }
            parcel.enforceInterface(DESCRIPTOR);
            onCanTellMeHandBrake(parcel.readInt() != 0);
            parcel2.writeNoException();
            return true;
        }

        private static class Proxy implements IICanControlServer {
            public static IICanControlServer sDefaultImpl;
            private IBinder mRemote;

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // com.qf.ipcsdk.aidl.IICanControlServer
            public void onCanTellMeHandBrake(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().onCanTellMeHandBrake(z);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IICanControlServer iICanControlServer) {
            if (Proxy.sDefaultImpl != null || iICanControlServer == null) {
                return false;
            }
            Proxy.sDefaultImpl = iICanControlServer;
            return true;
        }

        public static IICanControlServer getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}

