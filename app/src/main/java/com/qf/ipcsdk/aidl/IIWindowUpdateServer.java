package com.qf.ipcsdk.aidl;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* JADX INFO: loaded from: classes.dex */
public interface IIWindowUpdateServer extends IInterface {

    public static class Default implements IIWindowUpdateServer {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.qf.ipcsdk.aidl.IIWindowUpdateServer
        public boolean onAddView(String str, String str2, int i, int i2) throws RemoteException {
            return false;
        }

        @Override // com.qf.ipcsdk.aidl.IIWindowUpdateServer
        public boolean onRemoveView(String str, String str2) throws RemoteException {
            return false;
        }

        @Override // com.qf.ipcsdk.aidl.IIWindowUpdateServer
        public boolean onUpdateView(String str, String str2, int i, int i2) throws RemoteException {
            return false;
        }
    }

    boolean onAddView(String str, String str2, int i, int i2) throws RemoteException;

    boolean onRemoveView(String str, String str2) throws RemoteException;

    boolean onUpdateView(String str, String str2, int i, int i2) throws RemoteException;

    public static abstract class Stub extends Binder implements IIWindowUpdateServer {
        private static final String DESCRIPTOR = "com.qf.ipcsdk.aidl.IIWindowUpdateServer";
        static final int TRANSACTION_onAddView = 1;
        static final int TRANSACTION_onRemoveView = 3;
        static final int TRANSACTION_onUpdateView = 2;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IIWindowUpdateServer asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IIWindowUpdateServer)) {
                return (IIWindowUpdateServer) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1) {
                parcel.enforceInterface(DESCRIPTOR);
                boolean zOnAddView = onAddView(parcel.readString(), parcel.readString(), parcel.readInt(), parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeInt(zOnAddView ? 1 : 0);
                return true;
            }
            if (i == 2) {
                parcel.enforceInterface(DESCRIPTOR);
                boolean zOnUpdateView = onUpdateView(parcel.readString(), parcel.readString(), parcel.readInt(), parcel.readInt());
                parcel2.writeNoException();
                parcel2.writeInt(zOnUpdateView ? 1 : 0);
                return true;
            }
            if (i != 3) {
                if (i == 1598968902) {
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                }
                return super.onTransact(i, parcel, parcel2, i2);
            }
            parcel.enforceInterface(DESCRIPTOR);
            boolean zOnRemoveView = onRemoveView(parcel.readString(), parcel.readString());
            parcel2.writeNoException();
            parcel2.writeInt(zOnRemoveView ? 1 : 0);
            return true;
        }

        private static class Proxy implements IIWindowUpdateServer {
            public static IIWindowUpdateServer sDefaultImpl;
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

            @Override // com.qf.ipcsdk.aidl.IIWindowUpdateServer
            public boolean onAddView(String str, String str2, int i, int i2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeString(str2);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().onAddView(str, str2, i, i2);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.qf.ipcsdk.aidl.IIWindowUpdateServer
            public boolean onUpdateView(String str, String str2, int i, int i2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeString(str2);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    if (!this.mRemote.transact(2, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().onUpdateView(str, str2, i, i2);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.qf.ipcsdk.aidl.IIWindowUpdateServer
            public boolean onRemoveView(String str, String str2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeString(str2);
                    if (!this.mRemote.transact(3, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().onRemoveView(str, str2);
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IIWindowUpdateServer iIWindowUpdateServer) {
            if (Proxy.sDefaultImpl != null || iIWindowUpdateServer == null) {
                return false;
            }
            Proxy.sDefaultImpl = iIWindowUpdateServer;
            return true;
        }

        public static IIWindowUpdateServer getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}

