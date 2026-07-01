package com.broadcom.p001fm.fmreceiver;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.broadcom.p001fm.fmreceiver.IFmReceiverCallback;

/* JADX INFO: loaded from: classes.dex */
public interface IFmReceiverService extends IInterface {
    int cleanupFmService() throws RemoteException;

    int estimateNoiseFloorLevel(int i) throws RemoteException;

    boolean getIsMute() throws RemoteException;

    int getMonoStereoMode() throws RemoteException;

    boolean getRadioIsOn() throws RemoteException;

    int getStatus() throws RemoteException;

    int getTunedFrequency() throws RemoteException;

    void init() throws RemoteException;

    int muteAudio(boolean z) throws RemoteException;

    void registerCallback(IFmReceiverCallback iFmReceiverCallback) throws RemoteException;

    int seekRdsStation(int i, int i2, int i3, int i4) throws RemoteException;

    int seekStation(int i, int i2) throws RemoteException;

    int seekStationAbort() throws RemoteException;

    int seekStationCombo(int i, int i2, int i3, int i4, int i5, boolean z, int i6, int i7) throws RemoteException;

    int setAudioMode(int i) throws RemoteException;

    int setAudioPath(int i) throws RemoteException;

    int setFMVolume(int i) throws RemoteException;

    int setLiveAudioPolling(boolean z, int i) throws RemoteException;

    int setRdsMode(int i, int i2, int i3, int i4) throws RemoteException;

    int setSnrThreshold(int i) throws RemoteException;

    int setStepSize(int i) throws RemoteException;

    int setWorldRegion(int i, int i2) throws RemoteException;

    int tuneRadio(int i) throws RemoteException;

    int turnOffRadio() throws RemoteException;

    int turnOnRadio(int i, char[] cArr) throws RemoteException;

    void unregisterCallback(IFmReceiverCallback iFmReceiverCallback) throws RemoteException;

    public static abstract class Stub extends Binder implements IFmReceiverService {
        private static final String DESCRIPTOR = "com.broadcom.fm.fmreceiver.IFmReceiverService";
        static final int TRANSACTION_cleanupFmService = 26;
        static final int TRANSACTION_estimateNoiseFloorLevel = 22;
        static final int TRANSACTION_getIsMute = 7;
        static final int TRANSACTION_getMonoStereoMode = 5;
        static final int TRANSACTION_getRadioIsOn = 4;
        static final int TRANSACTION_getStatus = 11;
        static final int TRANSACTION_getTunedFrequency = 6;
        static final int TRANSACTION_init = 1;
        static final int TRANSACTION_muteAudio = 12;
        static final int TRANSACTION_registerCallback = 2;
        static final int TRANSACTION_seekRdsStation = 15;
        static final int TRANSACTION_seekStation = 13;
        static final int TRANSACTION_seekStationAbort = 16;
        static final int TRANSACTION_seekStationCombo = 14;
        static final int TRANSACTION_setAudioMode = 18;
        static final int TRANSACTION_setAudioPath = 19;
        static final int TRANSACTION_setFMVolume = 24;
        static final int TRANSACTION_setLiveAudioPolling = 23;
        static final int TRANSACTION_setRdsMode = 17;
        static final int TRANSACTION_setSnrThreshold = 25;
        static final int TRANSACTION_setStepSize = 20;
        static final int TRANSACTION_setWorldRegion = 21;
        static final int TRANSACTION_tuneRadio = 10;
        static final int TRANSACTION_turnOffRadio = 8;
        static final int TRANSACTION_turnOnRadio = 9;
        static final int TRANSACTION_unregisterCallback = 3;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IFmReceiverService asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IFmReceiverService)) {
                return (IFmReceiverService) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    init();
                    parcel2.writeNoException();
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    registerCallback(IFmReceiverCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    unregisterCallback(IFmReceiverCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean radioIsOn = getRadioIsOn();
                    parcel2.writeNoException();
                    parcel2.writeInt(radioIsOn ? 1 : 0);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    int monoStereoMode = getMonoStereoMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(monoStereoMode);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    int tunedFrequency = getTunedFrequency();
                    parcel2.writeNoException();
                    parcel2.writeInt(tunedFrequency);
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isMute = getIsMute();
                    parcel2.writeNoException();
                    parcel2.writeInt(isMute ? 1 : 0);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iTurnOffRadio = turnOffRadio();
                    parcel2.writeNoException();
                    parcel2.writeInt(iTurnOffRadio);
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    int i3 = parcel.readInt();
                    char[] cArrCreateCharArray = parcel.createCharArray();
                    int iTurnOnRadio = turnOnRadio(i3, cArrCreateCharArray);
                    parcel2.writeNoException();
                    parcel2.writeInt(iTurnOnRadio);
                    parcel2.writeCharArray(cArrCreateCharArray);
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iTuneRadio = tuneRadio(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iTuneRadio);
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    int status = getStatus();
                    parcel2.writeNoException();
                    parcel2.writeInt(status);
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iMuteAudio = muteAudio(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    parcel2.writeInt(iMuteAudio);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iSeekStation = seekStation(parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iSeekStation);
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iSeekStationCombo = seekStationCombo(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt() != 0, parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iSeekStationCombo);
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iSeekRdsStation = seekRdsStation(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iSeekRdsStation);
                    return true;
                case 16:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iSeekStationAbort = seekStationAbort();
                    parcel2.writeNoException();
                    parcel2.writeInt(iSeekStationAbort);
                    return true;
                case 17:
                    parcel.enforceInterface(DESCRIPTOR);
                    int rdsMode = setRdsMode(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(rdsMode);
                    return true;
                case 18:
                    parcel.enforceInterface(DESCRIPTOR);
                    int audioMode = setAudioMode(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(audioMode);
                    return true;
                case 19:
                    parcel.enforceInterface(DESCRIPTOR);
                    int audioPath = setAudioPath(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(audioPath);
                    return true;
                case 20:
                    parcel.enforceInterface(DESCRIPTOR);
                    int stepSize = setStepSize(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(stepSize);
                    return true;
                case 21:
                    parcel.enforceInterface(DESCRIPTOR);
                    int worldRegion = setWorldRegion(parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(worldRegion);
                    return true;
                case 22:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iEstimateNoiseFloorLevel = estimateNoiseFloorLevel(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(iEstimateNoiseFloorLevel);
                    return true;
                case 23:
                    parcel.enforceInterface(DESCRIPTOR);
                    int liveAudioPolling = setLiveAudioPolling(parcel.readInt() != 0, parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(liveAudioPolling);
                    return true;
                case 24:
                    parcel.enforceInterface(DESCRIPTOR);
                    int fMVolume = setFMVolume(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(fMVolume);
                    return true;
                case 25:
                    parcel.enforceInterface(DESCRIPTOR);
                    int snrThreshold = setSnrThreshold(parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeInt(snrThreshold);
                    return true;
                case 26:
                    parcel.enforceInterface(DESCRIPTOR);
                    int iCleanupFmService = cleanupFmService();
                    parcel2.writeNoException();
                    parcel2.writeInt(iCleanupFmService);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IFmReceiverService {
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

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public void init() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public void registerCallback(IFmReceiverCallback iFmReceiverCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iFmReceiverCallback != null ? iFmReceiverCallback.asBinder() : null);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public void unregisterCallback(IFmReceiverCallback iFmReceiverCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeStrongBinder(iFmReceiverCallback != null ? iFmReceiverCallback.asBinder() : null);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public boolean getRadioIsOn() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int getMonoStereoMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(5, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int getTunedFrequency() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public boolean getIsMute() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(7, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int turnOffRadio() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(8, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int turnOnRadio(int i, char[] cArr) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeCharArray(cArr);
                    this.mRemote.transact(9, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    int i2 = parcelObtain2.readInt();
                    parcelObtain2.readCharArray(cArr);
                    return i2;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int tuneRadio(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(10, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int getStatus() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(11, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int muteAudio(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(12, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int seekStation(int i, int i2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    this.mRemote.transact(13, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int seekStationCombo(int i, int i2, int i3, int i4, int i5, boolean z, int i6, int i7) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeInt(i3);
                    parcelObtain.writeInt(i4);
                    parcelObtain.writeInt(i5);
                    parcelObtain.writeInt(z ? 1 : 0);
                    parcelObtain.writeInt(i6);
                    parcelObtain.writeInt(i7);
                    this.mRemote.transact(14, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int seekRdsStation(int i, int i2, int i3, int i4) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeInt(i3);
                    parcelObtain.writeInt(i4);
                    this.mRemote.transact(15, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int seekStationAbort() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(16, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setRdsMode(int i, int i2, int i3, int i4) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeInt(i3);
                    parcelObtain.writeInt(i4);
                    this.mRemote.transact(17, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setAudioMode(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(18, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setAudioPath(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(19, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setStepSize(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(20, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setWorldRegion(int i, int i2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    this.mRemote.transact(21, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int estimateNoiseFloorLevel(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(22, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setLiveAudioPolling(boolean z, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(23, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setFMVolume(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(24, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int setSnrThreshold(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(25, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.broadcom.p001fm.fmreceiver.IFmReceiverService
            public int cleanupFmService() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(26, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
