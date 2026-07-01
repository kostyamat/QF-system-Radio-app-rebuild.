package com.android.fmradio;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.media.AudioManager;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.view.KeyEvent;
import com.android.fmradio.FmConstants;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.iface.FmListener;
import com.android.fmradio.iface.IMediaButtonListener;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class FmService extends Service {
    private static final String CMDPAUSE = "pause";
    public static final String FM_DECREASE = "fmradio.decrease";
    public static final String FM_EXIT = "fmradio.exit";
    private static final String FM_FREQUENCY = "frequency";
    public static final String FM_IN = "fmradio.enter";
    public static final String FM_INCREASE = "fmradio.increase";
    private static final String FM_SEEK_NEXT = "fmradio.seek.next";
    private static final String FM_SEEK_PREVIOUS = "fmradio.seek.previous";
    private static final String FM_TURN_OFF = "fmradio.turnoff";
    private static final int HEADSET_PLUG_IN = 1;
    private static final int MSGID_STARTAUDIO_TRACK = -2;
    private static final String OPTION = "option";
    private static final String SOUND_POWER_DOWN_MSG = "com.android.music.musicservicecommand";
    private static final int START_AUDIOTRACK_TIMES = 15;
    private FmRadioServiceHandler mFmServiceHandler;
    private int mForcedUseForMedia;
    private IMediaButtonListener mIMediaButtonListener;
    private MediaSession mMediaSession;
    private static final String TAG = FmService.class.getSimpleName();
    public static int POWER_UP = 0;
    public static int DURING_POWER_UP = 1;
    public static int POWER_DOWN = 2;
    private static OnExitListener sExitListener = null;
    private int startAudioTrackTimes = 0;
    private ArrayList<Record> mRecords = new ArrayList<>();
    private boolean mIsNativeScanning = false;
    private boolean mIsScanning = false;
    private boolean mIsNativeSeeking = false;
    private boolean mIsSeeking = false;
    private boolean mIsStopScanCalled = false;
    private boolean mIsSpeakerUsed = false;
    private boolean mIsDeviceOpen = false;
    private int mPowerStatus = POWER_DOWN;
    private boolean mIsServiceInited = false;
    private boolean mIsDistanceExceed = false;
    private boolean mIsFmMainForeground = true;
    private Context mContext = null;
    private AudioManager mAudioManager = null;
    public boolean mIsAudioFocusHeld = false;
    private boolean mPausedByTransientLossOfFocus = false;
    private int mCurrentStation = 0;
    private int mValueHeadSetPlug = 1;
    private final IBinder mBinder = new ServiceBinder();
    private FmServiceBroadcastReceiver mBroadcastReceiver = null;
    private boolean mIsMuted = false;
    private Object mAudioPatch = null;
    private Object mRenderLock = new Object();
    private FmManagerSelect mFmManager = null;

    private AudioManager.OnAudioFocusChangeListener mAudioFocusChangeListener = new AudioManager.OnAudioFocusChangeListener() { // from class: com.android.fmradio.FmService.2
        @Override // android.media.AudioManager.OnAudioFocusChangeListener
        public void onAudioFocusChange(int i) {
            if (i == -3) {
                LogUtils.print(FmService.TAG, "--->>onAudioFocusChange()  ----AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK----");
                FmService.this.mIsAudioFocusHeld = false;
                return;
            }
            if (i == -2) {
                LogUtils.print(FmService.TAG, "--->>onAudioFocusChange()  ----AUDIOFOCUS_LOSS_TRANSIENT----");
                synchronized (this) {
                    FmService.this.mIsAudioFocusHeld = false;
                }
                return;
            }
            if (i == -1) {
                LogUtils.print(FmService.TAG, "--\t->>onAudioFocusChange()  ----AUDIOFOCUS_LOSS----");
                FmService.this.headSetNotActive();
                synchronized (this) {
                    FmService.this.setMute(true);
                    FmService.this.focusChanged(-1);
                }
                return;
            }
            if (i != 1) {
                if (i != 3) {
                    return;
                }
                LogUtils.print(FmService.TAG, "--->>onAudioFocusChange()  ----AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK----");
                FmService.this.requestAudioFocus();
                return;
            }
            LogUtils.print(FmService.TAG, "--->>onAudioFocusChange()  ----AUDIOFOCUS_GAIN----");
            FmService.this.headSetActive();
            synchronized (this) {
                FmService.this.mIsAudioFocusHeld = true;
                FmService.this.updateAudioFocusAync(1);
            }
        }
    };

    public interface OnExitListener {
        void onExit();
    }

    static /* synthetic */ int access$1108(FmService fmService) {
        int i = fmService.startAudioTrackTimes;
        fmService.startAudioTrackTimes = i + 1;
        return i;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    public class ServiceBinder extends Binder {
        public ServiceBinder() {
        }

        FmService getService() {
            return FmService.this;
        }
    }

    private class FmServiceBroadcastReceiver extends BroadcastReceiver {
        private FmServiceBroadcastReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            int intExtra;
            int intExtra2;
            String action = intent.getAction();
            String stringExtra = intent.getStringExtra("command");
            LogUtils.print(FmService.TAG, "onReceive, action = " + action + " / command = " + stringExtra);
            if (FmService.SOUND_POWER_DOWN_MSG.equals(action) && FmService.CMDPAUSE.equals(stringExtra)) {
                FmService.this.mFmServiceHandler.removeCallbacksAndMessages(null);
                FmService.this.exitFm();
                FmService.this.stopSelf();
                return;
            }
            if ("android.intent.action.ACTION_SHUTDOWN".equals(action)) {
                FmService.this.mFmServiceHandler.removeCallbacksAndMessages(null);
                FmService.this.exitFm();
                return;
            }
            if ("android.intent.action.SCREEN_ON".equals(action)) {
                FmService.this.setRdsAsync(true);
                return;
            }
            if ("android.intent.action.SCREEN_OFF".equals(action)) {
                FmService.this.setRdsAsync(false);
                return;
            }
            if ("android.media.VOLUME_CHANGED_ACTION".equals(action) && !FmService.this.isScanning() && intent.hasExtra("android.media.EXTRA_VOLUME_STREAM_TYPE") && intent.hasExtra("android.media.EXTRA_VOLUME_STREAM_VALUE") && (intExtra = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1)) == 3 && (intExtra2 = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_VALUE", -1)) != -1) {
                LogUtils.print(FmService.TAG, "stream type " + intExtra + "value " + intExtra2);
                FmService.this.setVolume(intExtra2);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setForceUse(boolean z) {
        LogUtils.print(TAG, "--->>setForceUseSpeaker() isSpeaker: " + z);
        this.mFmManager.setSpeakerEnable(FmConstants.AudioPath.FM_AUDIO_PATH_SPEAKER, z);
        this.mIsSpeakerUsed = z;
    }

    private synchronized void startRender() {
        this.mFmManager.setAudioPathEnable(FmConstants.AudioPath.FM_AUDIO_PATH_HEADSET, true);
        synchronized (this.mRenderLock) {
            this.mRenderLock.notify();
        }
    }

    private synchronized void stopRender() {
        LogUtils.print(TAG, "---->>stopRender()");
        this.mFmManager.setAudioPathEnable(FmConstants.AudioPath.FM_AUDIO_PATH_NONE, false);
    }

    private boolean isSpeakerPhoneOn() {
        return this.mForcedUseForMedia == 1;
    }

    private boolean openDevice() {
        this.mFmServiceHandler.removeMessages(11);
        if (!this.mIsDeviceOpen) {
            this.mIsDeviceOpen = this.mFmManager.openDev();
        }
        return this.mIsDeviceOpen;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean closeDevice() {
        LogUtils.print(TAG, "--11111-->>closeDevice() mIsDeviceOpen: " + this.mIsDeviceOpen);
        if (!this.mIsDeviceOpen) {
            return false;
        }
        boolean zCloseDev = this.mFmManager.closeDev();
        LogUtils.print(TAG, "--2222-->>closeDevice() isDeviceClose: " + zCloseDev);
        this.mIsDeviceOpen = false;
        return zCloseDev;
    }

    public boolean isDeviceOpen() {
        return this.mIsDeviceOpen;
    }

    public void powerUpAsync(float f) {
        LogUtils.print(TAG, "---->>powerUpAsync() frequency: " + f);
        this.mFmServiceHandler.removeMessages(11);
        this.mFmServiceHandler.removeMessages(9);
        this.mFmServiceHandler.removeMessages(10);
        Bundle bundle = new Bundle(1);
        bundle.putFloat("frequency", f);
        Message messageObtainMessage = this.mFmServiceHandler.obtainMessage(9);
        messageObtainMessage.setData(bundle);
        this.mFmServiceHandler.sendMessage(messageObtainMessage);
        requestAudioFocus();
    }

    private boolean powerUp(float f) {
        LogUtils.print(TAG, "---->>powerUp() frequency: " + f + " mPowerStatus: " + this.mPowerStatus);
        if (this.mPowerStatus == POWER_UP) {
            return true;
        }
        this.mPowerStatus = DURING_POWER_UP;
        if (!this.mIsDeviceOpen) {
            openDevice();
        }
        if (!this.mFmManager.powerUp(f)) {
            this.mPowerStatus = POWER_DOWN;
            return false;
        }
        this.mPowerStatus = POWER_UP;
        setMute(true);
        return this.mPowerStatus == POWER_UP;
    }

    private boolean playFrequency(float f) {
        LogUtils.print(TAG, "---->>playFrequency() frequency: " + f);
        this.mCurrentStation = FmUtils.computeStation(this.mContext, f);
        FmStation.setCurrentStation(this.mContext, this.mCurrentStation);
        if (this.mIsSpeakerUsed != isSpeakerPhoneOn()) {
            setForceUse(this.mIsSpeakerUsed);
        }
        enableFmAudio(true);
        setRds(true);
        setMute(false);
        return this.mPowerStatus == POWER_UP;
    }

    public void powerDownAsync() {
        LogUtils.print(TAG, "---->>powerDownAsync()");
        this.mFmServiceHandler.removeMessages(13);
        this.mFmServiceHandler.removeMessages(16);
        this.mFmServiceHandler.removeMessages(15);
        this.mFmServiceHandler.removeMessages(10);
        this.mFmServiceHandler.removeMessages(9);
        this.mFmServiceHandler.sendEmptyMessage(10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean powerDown() {
        LogUtils.print(TAG, "---->>powerDown()  mPowerStatus: " + this.mPowerStatus);
        if (this.mPowerStatus == POWER_DOWN) {
            return true;
        }
        setMute(true);
        setRds(false);
        enableFmAudio(false);
        if (!this.mFmManager.powerDown()) {
            return false;
        }
        this.mPowerStatus = POWER_DOWN;
        return true;
    }

    public int getPowerStatus() {
        return this.mPowerStatus;
    }

    public void tuneStationAsync(float f, boolean z) {
        LogUtils.print(TAG, "---->>tuneStationAsync()  frequency: " + f + " needNotifyInfo: " + z);
        this.mFmServiceHandler.removeMessages(15);
        Bundle bundle = new Bundle(1);
        bundle.putFloat("frequency", f);
        bundle.putBoolean(FmListener.KEY_NEED_NOTIFY_INFO, z);
        Message messageObtainMessage = this.mFmServiceHandler.obtainMessage(15);
        messageObtainMessage.setData(bundle);
        this.mFmServiceHandler.sendMessage(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean tuneStation(float f) {
        LogUtils.print(TAG, "---->>tuneStation()  frequency: " + f + " mPowerStatus: " + this.mPowerStatus);
        this.startAudioTrackTimes = 0;
        this.mFmServiceHandler.sendEmptyMessage(-2);
        if (this.mPowerStatus == POWER_UP) {
            setRds(false);
            boolean zTuneRadio = this.mFmManager.tuneRadio(f);
            LogUtils.print(TAG, "---->>tuneStation()  bRet: " + zTuneRadio);
            if (zTuneRadio) {
                setRds(true);
                this.mCurrentStation = FmUtils.computeStation(this.mContext, f);
                FmStation.setCurrentStation(this.mContext, this.mCurrentStation);
            }
            setMute(false);
            return zTuneRadio;
        }
        if (powerUp(f)) {
            return playFrequency(f);
        }
        return false;
    }

    public void seekStationAsync(float f, boolean z) {
        LogUtils.print(TAG, "---->>seekStationAsync()  frequency: " + f + " isUp: " + z + " mIsScanning: " + this.mIsScanning);
        if (this.mIsScanning) {
            return;
        }
        this.mFmServiceHandler.removeMessages(16);
        Bundle bundle = new Bundle(2);
        bundle.putFloat("frequency", f);
        bundle.putBoolean(OPTION, z);
        Message messageObtainMessage = this.mFmServiceHandler.obtainMessage(16);
        messageObtainMessage.setData(bundle);
        this.mFmServiceHandler.sendMessage(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float seekStation(float f, boolean z) {
        LogUtils.print(TAG, "---->>seekStation()  frequency: " + f + " isUp: " + z + " mPowerStatus: " + this.mPowerStatus);
        if (this.mPowerStatus != POWER_UP) {
            return -1.0f;
        }
        setRds(false);
        this.mIsNativeSeeking = true;
        float fSeekStation = this.mFmManager.seekStation(f, z);
        this.mIsNativeSeeking = false;
        this.mIsStopScanCalled = false;
        return fSeekStation;
    }

    public void startScanAsync() {
        LogUtils.print(TAG, "startScanAsync - mIsSeeking: " + this.mIsSeeking);
        if (this.mIsSeeking) {
            return;
        }
        this.mFmServiceHandler.removeMessages(13);
        this.mFmServiceHandler.sendEmptyMessage(13);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int[] startScan(int i) {
        LogUtils.print(TAG, "---->>startScan()  start_freq: " + i + " mIsStopScanCalled: " + this.mIsStopScanCalled);
        setRds(false);
        setMute(true);
        this.mIsNativeScanning = true;
        int[] iArrAutoScan = this.mFmManager.autoScan(i);
        LogUtils.print(TAG, "startScan - autoScan finish");
        this.mIsNativeScanning = false;
        setRds(true);
        if (!this.mIsStopScanCalled) {
            return iArrAutoScan;
        }
        int[] iArr = {-100};
        this.mIsStopScanCalled = false;
        return iArr;
    }

    public boolean isScanning() {
        return this.mIsScanning;
    }

    public boolean stopScan() {
        LogUtils.print(TAG, "---->>stopScan()  mPowerStatus: " + this.mPowerStatus + " mIsNativeScanning: " + this.mIsNativeScanning + " mIsNativeSeeking: " + this.mIsNativeSeeking);
        this.mIsStopScanCalled = false;
        boolean zStopScan = this.mFmManager.stopScan();
        LogUtils.print(TAG, "stopScan finish");
        return zStopScan;
    }

    public void setRdsAsync(boolean z) {
        this.mFmServiceHandler.removeMessages(5);
        Bundle bundle = new Bundle(1);
        bundle.putBoolean(OPTION, z);
        Message messageObtainMessage = this.mFmServiceHandler.obtainMessage(5);
        messageObtainMessage.setData(bundle);
        this.mFmServiceHandler.sendMessage(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int setRds(boolean z) {
        if (this.mPowerStatus == POWER_UP && isRdsSupported()) {
            return this.mFmManager.setRdsMode(z, false);
        }
        return -1;
    }

    public int setMute(boolean z) {
        if (this.mPowerStatus != POWER_UP) {
            LogUtils.print(TAG, "setMute, FM is not powered up");
            return -1;
        }
        int mute = this.mFmManager.setMute(z);
        LogUtils.print(TAG, "--->>setMute() mute: " + z);
        if (z) {
            setVolume(0);
        } else {
            int streamVolume = this.mAudioManager.getStreamVolume(3);
            LogUtils.print(TAG, "---->>setMute()  volume: " + streamVolume);
            setVolume(streamVolume);
        }
        this.mIsMuted = z;
        return mute;
    }

    public boolean isMuted() {
        return this.mIsMuted;
    }

    public boolean isRdsSupported() {
        return this.mFmManager.isRdsSupported() == 1;
    }

    public void initService(int i) {
        this.mIsServiceInited = true;
        this.mCurrentStation = i;
    }

    public boolean isServiceInited() {
        return this.mIsServiceInited;
    }

    public int getFrequency() {
        return this.mCurrentStation;
    }

    public void setFrequency(int i) {
        this.mCurrentStation = i;
    }

    private synchronized int createAudioPatch() {
        LogUtils.print(TAG, "--->>createAudioPatch()");
        if (this.mAudioPatch != null) {
            LogUtils.print(TAG, "createAudioPatch, mAudioPatch is not null, return");
            return -1;
        }
        this.mAudioPatch = new Object();
        return -1;
    }

    private synchronized void releaseAudioPatch() {
        if (this.mAudioPatch != null) {
            LogUtils.print(TAG, "releaseAudioPatch");
            this.mAudioPatch = null;
        }
    }

    private void registerFmBroadcastReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SOUND_POWER_DOWN_MSG);
        intentFilter.addAction("android.intent.action.ACTION_SHUTDOWN");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.media.VOLUME_CHANGED_ACTION");
        this.mBroadcastReceiver = new FmServiceBroadcastReceiver();
        registerReceiver(this.mBroadcastReceiver, intentFilter);
    }

    private void unregisterFmBroadcastReceiver() {
        FmServiceBroadcastReceiver fmServiceBroadcastReceiver = this.mBroadcastReceiver;
        if (fmServiceBroadcastReceiver != null) {
            unregisterReceiver(fmServiceBroadcastReceiver);
            this.mBroadcastReceiver = null;
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        LogUtils.print(TAG, "---->>onCreate() ");
        this.mContext = getApplicationContext();
        this.mPowerStatus = POWER_DOWN;
        this.mAudioManager = (AudioManager) getSystemService("audio");
        this.mFmManager = new FmManagerSelect(this);
        HandlerThread handlerThread = new HandlerThread("FmRadioServiceThread");
        handlerThread.start();
        this.mFmServiceHandler = new FmRadioServiceHandler(handlerThread.getLooper());
    }

    @Override // android.app.Service
    public void onDestroy() {
        LogUtils.print(TAG, "---->>onDestroy()");
        setMute(true);
        headSetNotActive();
        abandonAudioFocus();
        exitFm();
        releaseAudioPatch();
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exitFm() {
        LogUtils.print(TAG, "---->>exitFm() mIsNativeScanning：" + this.mIsNativeScanning + " mIsNativeSeeking: " + this.mIsNativeSeeking);
        this.mIsAudioFocusHeld = false;
        if (this.mIsNativeScanning || this.mIsNativeSeeking) {
            stopScan();
        }
        this.mFmServiceHandler.removeCallbacksAndMessages(null);
        LogUtils.print(TAG, "---->>exitFm() MSGID_FM_EXIT");
        this.mFmServiceHandler.removeMessages(11);
        this.mFmServiceHandler.sendEmptyMessage(11);
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (this.mPowerStatus == POWER_UP) {
            LogUtils.print(TAG, "----->>onConfigurationChanged()");
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        super.onStartCommand(intent, i, i2);
        if (intent == null) {
            return 2;
        }
        String action = intent.getAction();
        LogUtils.print(TAG, "---->>onStartCommand() action: " + action);
        if (FM_SEEK_PREVIOUS.equals(action)) {
            seekStationAsync(FmUtils.computeFrequency(this.mContext, this.mCurrentStation), false);
            return 2;
        }
        if (FM_SEEK_NEXT.equals(action)) {
            seekStationAsync(FmUtils.computeFrequency(this.mContext, this.mCurrentStation), true);
            return 2;
        }
        if (FM_TURN_OFF.equals(action)) {
            powerDownAsync();
            return 2;
        }
        if (FM_IN.equals(action)) {
            fm_in();
            return 2;
        }
        if (FM_EXIT.equals(action)) {
            fm_out();
            return 2;
        }
        if (FM_DECREASE.equals(action)) {
            Context context = this.mContext;
            float fComputeFrequency = FmUtils.computeFrequency(context, FmUtils.computeDecreaseStation(context, this.mCurrentStation));
            if (!this.mIsServiceInited) {
                powerUpAsync(fComputeFrequency);
            }
            tuneStationAsync(fComputeFrequency, true);
            return 2;
        }
        if (!FM_INCREASE.equals(action)) {
            return 2;
        }
        Context context2 = this.mContext;
        float fComputeFrequency2 = FmUtils.computeFrequency(context2, FmUtils.computeIncreaseStation(context2, this.mCurrentStation));
        if (!this.mIsServiceInited) {
            powerUpAsync(fComputeFrequency2);
        }
        tuneStationAsync(fComputeFrequency2, true);
        return 2;
    }

    private void fm_in() {
        registerFmBroadcastReceiver();
        openDevice();
        setForceUse(this.mIsSpeakerUsed);
        this.startAudioTrackTimes = 0;
        this.mFmServiceHandler.sendEmptyMessageDelayed(-2, 1000L);
    }

    private void fm_out() {
        this.mFmServiceHandler.removeMessages(-2);
        setMute(true);
        unregisterFmBroadcastReceiver();
        headSetNotActive();
        abandonAudioFocus();
        exitFm();
        releaseAudioPatch();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableFmAudio(boolean z) {
        LogUtils.print(TAG, "--->>enableFmAudio() enable: " + z + " mAudioPatch: " + this.mAudioPatch);
        if (z) {
            if (this.mPowerStatus != POWER_UP || !this.mIsAudioFocusHeld) {
                LogUtils.print(TAG, "enableFmAudio, current not available return.mIsAudioFocusHeld:" + this.mIsAudioFocusHeld);
                return;
            }
            ArrayList<Object> arrayList = new ArrayList<>();
            try {
                Class.forName("android.media.AudioManager").getMethod("listAudioPatches", ArrayList.class).invoke(null, arrayList);
            } catch (Exception e) {
                e.printStackTrace();
            }
            LogUtils.print(TAG, "mAudioPatch == null");
            if (this.mAudioPatch == null) {
                if (isPatchMixerToEarphone(arrayList)) {
                    stopRender();
                    if (createAudioPatch() != 0) {
                        LogUtils.print(TAG, "enableFmAudio: fallback as createAudioPatch failed");
                        startRender();
                        return;
                    }
                    return;
                }
                startRender();
                return;
            }
            return;
        }
        releaseAudioPatch();
        stopRender();
    }

    private boolean isPatchMixerToEarphone(ArrayList<Object> arrayList) {
        int i = 0;
        int i2 = 0;
        try {
            for (Object audioPatch : arrayList) {
                Object[] sources = (Object[]) audioPatch.getClass().getMethod("sources").invoke(audioPatch);
                Object[] sinks = (Object[]) audioPatch.getClass().getMethod("sinks").invoke(audioPatch);
                Object sourceConfig = sources[0];
                Object sinkConfig = sinks[0];
                Object audioPortPort = sourceConfig.getClass().getMethod("port").invoke(sourceConfig);
                Object audioDevicePortPort = sinkConfig.getClass().getMethod("port").invoke(sinkConfig);
                
                String sourceClassName = audioPortPort.getClass().getSimpleName();
                String sinkClassName = audioDevicePortPort.getClass().getSimpleName();
                
                if ("AudioMixPort".equals(sourceClassName) && "AudioDevicePort".equals(sinkClassName)) {
                    i2++;
                    int iType = (Integer) audioDevicePortPort.getClass().getMethod("type").invoke(audioDevicePortPort);
                    if (iType == 4 || iType == 8) {
                        i++;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return i == 1 && i2 == i;
    }

    private boolean isHeadSetIn() {
        return this.mValueHeadSetPlug == 0;
    }

    protected void setMediaButtonListener(IMediaButtonListener iMediaButtonListener) {
        LogUtils.print(TAG, "headsetListen: " + iMediaButtonListener);
        this.mIMediaButtonListener = iMediaButtonListener;
    }

    private void headSetImplApi23() {
        if (this.mMediaSession == null) {
            this.mMediaSession = new MediaSession(this.mContext, "FmRadioApp");
            LogUtils.print(TAG, "---->>onMediaButtonEvent()  headSetImplApi23 - mMediaSession: " + this.mMediaSession.toString());
            this.mMediaSession.setFlags(65537);
            PlaybackState.Builder builder = new PlaybackState.Builder();
            builder.setActions(631L);
            builder.setState(3, 1L, 1.0f);
            this.mMediaSession.setPlaybackState(builder.build());
            this.mMediaSession.setCallback(new MediaSession.Callback() { // from class: com.android.fmradio.FmService.1
                @Override // android.media.session.MediaSession.Callback
                public boolean onMediaButtonEvent(Intent intent) {
                    LogUtils.print(FmService.TAG, "---->>onMediaButtonEvent()  intent: " + intent);
                    if ("android.intent.action.MEDIA_BUTTON".equals(intent.getAction())) {
                        KeyEvent keyEvent = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT");
                        if ((keyEvent.isLongPress() || keyEvent.getAction() != 1) && FmService.this.mIMediaButtonListener != null) {
                            FmService.this.mIMediaButtonListener.onMediaButtonEvent(intent, keyEvent.getKeyCode());
                        }
                    }
                    return true;
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void headSetActive() {
        LogUtils.print(TAG, "---->>onMediaButtonEvent()");
        headSetImplApi23();
        if (this.mMediaSession.isActive()) {
            return;
        }
        this.mMediaSession.setActive(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void headSetNotActive() {
        MediaSession mediaSession = this.mMediaSession;
        if (mediaSession != null) {
            mediaSession.setActive(false);
            this.mMediaSession.release();
            this.mMediaSession = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void focusChanged(int i) {
        this.mIsAudioFocusHeld = false;
        if (!this.mIsNativeScanning) {
            boolean z = this.mIsNativeSeeking;
        }
        updateAudioFocusAync(i);
    }

    public boolean requestAudioFocus() {
        LogUtils.print(TAG, "---->>requestAudioFocus() mIsAudioFocusHeld: " + this.mIsAudioFocusHeld);
        if (FmUtils.getIsSpeakerModeOnFocusLost(this.mContext)) {
            setForceUse(true);
            FmUtils.setIsSpeakerModeOnFocusLost(this.mContext, false);
        }
        if (this.mIsAudioFocusHeld) {
            return true;
        }
        int iRequestAudioFocus = this.mAudioManager.requestAudioFocus(this.mAudioFocusChangeListener, 3, 1);
        LogUtils.print(TAG, "---->>requestAudioFocus() audioFocus: " + iRequestAudioFocus);
        this.mIsAudioFocusHeld = 1 == iRequestAudioFocus;
        if (this.mIsAudioFocusHeld) {
            headSetActive();
        }
        return this.mIsAudioFocusHeld;
    }

    public void abandonAudioFocus() {
        LogUtils.print(TAG, "---->>abandonAudioFocus() ");
        this.mAudioManager.abandonAudioFocus(this.mAudioFocusChangeListener);
        this.mIsAudioFocusHeld = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void updateAudioFocusAync(int i) {
        Bundle bundle = new Bundle(1);
        bundle.putInt(FmListener.KEY_AUDIOFOCUS_CHANGED, i);
        Message messageObtainMessage = this.mFmServiceHandler.obtainMessage(30);
        messageObtainMessage.setData(bundle);
        this.mFmServiceHandler.sendMessage(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateAudioFocus(int i) {
        LogUtils.print(TAG, "---->>updateAudioFocus()  focusState: " + i);
        if (i == -3) {
            setMute(true);
            return;
        }
        if (i == -2) {
            if (this.mPowerStatus == POWER_UP) {
                this.mPausedByTransientLossOfFocus = true;
            }
            handlePowerDown();
            forceToHeadsetMode();
            return;
        }
        if (i == -1) {
            this.mPausedByTransientLossOfFocus = false;
            handlePowerDown();
            forceToHeadsetMode();
        } else {
            if (i != 1) {
                return;
            }
            if (FmUtils.getIsSpeakerModeOnFocusLost(this.mContext)) {
                setForceUse(true);
                FmUtils.setIsSpeakerModeOnFocusLost(this.mContext, false);
            }
            if (this.mPowerStatus != POWER_UP && this.mPausedByTransientLossOfFocus) {
                this.mFmServiceHandler.removeMessages(9);
                this.mFmServiceHandler.removeMessages(10);
                Bundle bundle = new Bundle(1);
                bundle.putFloat("frequency", FmUtils.computeFrequency(this.mContext, this.mCurrentStation));
                handlePowerUp(bundle);
            }
            setMute(false);
        }
    }

    private void forceToHeadsetMode() {
        if (this.mIsSpeakerUsed && isHeadSetIn()) {
            LogUtils.print(TAG, "forceToHeadsetMode");
            FmUtils.setIsSpeakerModeOnFocusLost(this.mContext, true);
        }
    }

    private static class Record {
        FmListener mCallback;
        int mHashCode;

        private Record() {
        }
    }

    public void registerFmRadioListener(FmListener fmListener) {
        synchronized (this.mRecords) {
            int iHashCode = fmListener.hashCode();
            int size = this.mRecords.size();
            for (int i = 0; i < size; i++) {
                if (iHashCode == this.mRecords.get(i).mHashCode) {
                    return;
                }
            }
            Record record = new Record();
            record.mHashCode = iHashCode;
            record.mCallback = fmListener;
            this.mRecords.add(record);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyActivityStateChanged(Bundle bundle) {
        if (this.mRecords.isEmpty()) {
            return;
        }
        synchronized (this.mRecords) {
            LogUtils.print(TAG, "---->>notifyActivityStateChanged()");
            Iterator<Record> it = this.mRecords.iterator();
            while (it.hasNext()) {
                FmListener fmListener = it.next().mCallback;
                if (fmListener == null) {
                    it.remove();
                    return;
                }
                fmListener.onCallBack(bundle);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCurrentActivityStateChanged(Bundle bundle) {
        if (this.mRecords.isEmpty()) {
            return;
        }
        LogUtils.print(TAG, "notifyCurrentActivityStateChanged = " + this.mRecords.size());
        synchronized (this.mRecords) {
            if (this.mRecords.size() > 0) {
                Record record = this.mRecords.get(this.mRecords.size() - 1);
                FmListener fmListener = record.mCallback;
                if (fmListener == null) {
                    this.mRecords.remove(record);
                    return;
                }
                fmListener.onCallBack(bundle);
            }
        }
    }

    public void unregisterFmRadioListener(FmListener fmListener) {
        remove(fmListener.hashCode());
    }

    private void remove(int i) {
        synchronized (this.mRecords) {
            Iterator<Record> it = this.mRecords.iterator();
            while (it.hasNext()) {
                if (it.next().mHashCode == i) {
                    it.remove();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int[] updateStations(int[] iArr) {
        int iUpdateDBInLocation;
        boolean z;
        LogUtils.print(TAG, "updateStations.firstValidstation:" + Arrays.toString(iArr));
        int i = this.mCurrentStation;
        Resources resources = getResources();
        String[] stringArray = resources.getStringArray(com.android.fmradio.ext.R.array.presetstationname);
        String[] stringArray2 = resources.getStringArray(com.android.fmradio.ext.R.array.presetstationfreq);
        ContentValues contentValues = new ContentValues(2);
        Float.valueOf(0.0f);
        if (iArr != null) {
            if (this.mIsDistanceExceed) {
                for (int i2 : iArr) {
                    if (FmUtils.isValidStation(this.mContext, i2) && !FmStation.isFavoriteStation(this.mContext, i2)) {
                        int i3 = 0;
                        while (true) {
                            if (i3 >= stringArray2.length) {
                                z = false;
                                break;
                            }
                            int iFloatValue = (int) (Float.valueOf(Float.parseFloat(stringArray2[i3])).floatValue() * 100.0f);
                            if (i2 == iFloatValue) {
                                contentValues.put("frequency", Integer.valueOf(iFloatValue));
                                contentValues.put(FmStation.Station.STATION_NAME, stringArray[i3]);
                                FmStation.insertStationToDb(this.mContext, contentValues);
                                contentValues.clear();
                                z = true;
                                break;
                            }
                            i3++;
                        }
                        if (!z) {
                            if (FmUtils.isFMBand(FmStation.getCurrentBand(this.mContext))) {
                                FmStation.insertStationToDb(this.mContext, 0, i2, null);
                            } else {
                                FmStation.insertStationToDb(this.mContext, 1, i2, null);
                            }
                        }
                    }
                }
                iUpdateDBInLocation = 0;
            } else {
                iUpdateDBInLocation = updateDBInLocation(iArr);
            }
        } else {
            iUpdateDBInLocation = 0;
        }
        LogUtils.print(TAG, "updateStations.firstValidstation:" + i + ",stationNum:" + iUpdateDBInLocation);
        return new int[]{i, iUpdateDBInLocation};
    }

    private int updateDBInLocation(int[] iArr) {
        int length = iArr.length;
        ArrayList arrayList = new ArrayList();
        Cursor cursor = null;
        try {
            Cursor cursorQuery = this.mContext.getContentResolver().query(FmStation.Station.CONTENT_URI, new String[]{"frequency"}, "is_favorite=0", null, "frequency");
            if (cursorQuery != null && cursorQuery.moveToFirst()) {
                do {
                    arrayList.add(Integer.valueOf(cursorQuery.getInt(cursorQuery.getColumnIndex("frequency"))));
                } while (cursorQuery.moveToNext());
            } else {
                LogUtils.print(TAG, "updateDBInLocation, insertSearchedStation cursor is null");
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                int iIntValue = ((Integer) arrayList.get(i)).intValue();
                for (int i2 = 0; i2 < length; i2++) {
                    int i3 = iArr[i2];
                    if (iIntValue == i3) {
                        break;
                    }
                    if (i2 == length - 1 && iIntValue != i3) {
                        FmStation.deleteStationInDb(this.mContext, iIntValue);
                    }
                }
            }
            int i4 = 0;
            for (int i5 : iArr) {
                if (FmUtils.isValidStation(this.mContext, i5)) {
                    i4++;
                    if (!arrayList.contains(Integer.valueOf(i5)) && !FmStation.isFavoriteStation(this.mContext, i5)) {
                        FmStation.insertStationToDb(this.mContext, 0, i5, "");
                    }
                }
            }
            return i4;
        } catch (Throwable th) {
            if (0 != 0) {
                cursor.close();
            }
            throw th;
        }
    }

    class FmRadioServiceHandler extends Handler {
        public FmRadioServiceHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int[] iArr;
            boolean z;
            int i = message.what;
            if (i == -2) {
                if (FmService.this.startAudioTrackTimes < 15 && !FmService.this.mIsNativeScanning && !FmService.this.mIsNativeSeeking) {
                    FmService.access$1108(FmService.this);
                }
                sendEmptyMessageDelayed(-2, 1500L);
                return;
            }
            if (i == 5) {
                FmService.this.setRds(message.getData().getBoolean(FmService.OPTION));
                return;
            }
            if (i == 7) {
                FmService.this.setMute(message.getData().getBoolean(FmService.OPTION));
                return;
            }
            if (i == 13) {
                FmService.this.mIsScanning = true;
                LogUtils.print(FmService.TAG, "---->>handleMessage() ----MSGID_SCAN_FINISHED---  isPowerUp: true");
                int[] iArrStartScan = FmService.this.startScan(message.arg1);
                LogUtils.print(FmService.TAG, "---->>handleMessage() ---000-MSGID_SCAN_FINISHED---  isPowerUp: true");
                LogUtils.print(FmService.TAG, "---->>handleMessage() ---111-MSGID_SCAN_FINISHED---  isPowerUp: true");
                FmService.this.mFmServiceHandler.removeMessages(11);
                LogUtils.print(FmService.TAG, "---->>handleMessage() --222--MSGID_SCAN_FINISHED---  isPowerUp: true");
                int[] iArr2 = (iArrStartScan == null || iArrStartScan[0] != -100) ? iArrStartScan : new int[0];
                if (!FmService.this.mRecords.isEmpty()) {
                    LogUtils.print(FmService.TAG, "notifyCurrentActivityStateChanged = " + FmService.this.mRecords.size());
                    synchronized (FmService.this.mRecords) {
                        if (FmService.this.mRecords.size() > 0) {
                            Record record = (Record) FmService.this.mRecords.get(FmService.this.mRecords.size() - 1);
                            FmListener fmListener = record.mCallback;
                            if (fmListener == null) {
                                FmService.this.mRecords.remove(record);
                                return;
                            }
                            fmListener.getChannels(iArr2);
                        }
                    }
                }
                if (iArrStartScan == null || iArrStartScan[0] != -100) {
                    if (iArrStartScan != null) {
                        LogUtils.print(FmService.TAG, "---->>handleMessage() " + iArrStartScan[0]);
                    }
                    int[] iArrUpdateStations = FmService.this.updateStations(iArrStartScan);
                    int i2 = iArrUpdateStations[0];
                    LogUtils.print(FmService.TAG, "---->>handleMessage() ----MSGID_SCAN_FINISHED---  tuneStation " + FmService.this.mCurrentStation);
                    iArr = iArrUpdateStations;
                    z = true;
                } else {
                    iArr = new int[]{-1, 0};
                    z = false;
                }
                if (FmService.this.mIsAudioFocusHeld) {
                    FmService.this.setMute(false);
                }
                Bundle bundle = new Bundle(4);
                bundle.putInt(FmListener.CALLBACK_FLAG, 13);
                bundle.putInt(FmListener.KEY_STATION_NUM, iArr[1]);
                bundle.putBoolean(FmListener.KEY_IS_SCAN, z);
                FmService.this.mIsScanning = false;
                FmService.this.notifyCurrentActivityStateChanged(bundle);
                return;
            }
            if (i == 30) {
                int i3 = message.getData().getInt(FmListener.KEY_AUDIOFOCUS_CHANGED);
                FmService.this.updateAudioFocus(i3);
                Bundle bundle2 = new Bundle(2);
                bundle2.putInt(FmListener.CALLBACK_FLAG, 30);
                bundle2.putInt(FmListener.KEY_AUDIOFOCUS_CHANGED, i3);
                FmService.this.notifyActivityStateChanged(bundle2);
                return;
            }
            if (i == 15) {
                Bundle data = message.getData();
                float fComputeFrequency = data.getFloat("frequency");
                boolean z2 = data.getBoolean(FmListener.KEY_NEED_NOTIFY_INFO);
                LogUtils.print(FmService.TAG, "---->>handleMessage() MSGID_TUNE_FINISHED  tuneStation");
                boolean zTuneStation = FmService.this.tuneStation(fComputeFrequency);
                if (!zTuneStation) {
                    fComputeFrequency = FmUtils.computeFrequency(FmService.this.mContext, FmService.this.mCurrentStation);
                }
                Bundle bundle3 = new Bundle(3);
                bundle3.putInt(FmListener.CALLBACK_FLAG, 15);
                bundle3.putBoolean(FmListener.KEY_IS_TUNE, zTuneStation);
                bundle3.putBoolean(FmListener.KEY_NEED_NOTIFY_INFO, z2);
                bundle3.putFloat(FmListener.KEY_TUNE_TO_STATION, fComputeFrequency);
                FmService.this.notifyActivityStateChanged(bundle3);
                return;
            }
            if (i != 16) {
                switch (i) {
                    case 9:
                        FmService.this.handlePowerUp(message.getData());
                        return;
                    case 10:
                        FmService.this.handlePowerDown();
                        return;
                    case 11:
                        LogUtils.print(FmService.TAG, "---->>handleMessage() MSGID_FM_EXIT");
                        if (FmService.this.mIsSpeakerUsed) {
                            FmService.this.setForceUse(false);
                        }
                        FmService.this.powerDown();
                        FmService.this.closeDevice();
                        Bundle bundle4 = new Bundle(1);
                        bundle4.putInt(FmListener.CALLBACK_FLAG, 11);
                        FmService.this.notifyActivityStateChanged(bundle4);
                        if (FmService.sExitListener != null) {
                            FmService.sExitListener.onExit();
                            return;
                        }
                        return;
                    default:
                        return;
                }
            }
            LogUtils.print(FmService.TAG, "---->>handleMessage() MSGID_SEEK_FINISHED");
            Bundle data2 = message.getData();
            FmService.this.mIsSeeking = true;
            FmService.this.setMute(true);
            float fSeekStation = FmService.this.seekStation(data2.getFloat("frequency"), data2.getBoolean(FmService.OPTION));
            int iComputeStation = FmUtils.computeStation(FmService.this.mContext, fSeekStation);
            LogUtils.print(FmService.TAG, "---->>handleMessage() MSGID_SEEK_FINISHED station: " + iComputeStation + " seekStation: " + fSeekStation);
            if (FmUtils.isValidStation(FmService.this.mContext, iComputeStation)) {
                LogUtils.print(FmService.TAG, "---->>handleMessage() MSGID_SEEK_FINISHED tuneStation");
            } else {
                FmService.this.setMute(false);
                LogUtils.print(FmService.TAG, "---->>handleMessage() MSGID_SEEK_FINISHED can not find tuneStation " + FmService.this.mCurrentStation);
            }
            float fComputeFrequency2 = FmUtils.computeFrequency(FmService.this.mContext, FmService.this.mCurrentStation);
            Bundle bundle5 = new Bundle(2);
            bundle5.putInt(FmListener.CALLBACK_FLAG, 15);
            bundle5.putBoolean(FmListener.KEY_IS_TUNE, false);
            bundle5.putFloat(FmListener.KEY_TUNE_TO_STATION, fComputeFrequency2);
            FmService.this.notifyActivityStateChanged(bundle5);
            FmService.this.mIsSeeking = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePowerDown() {
        LogUtils.print(TAG, "--->>handlePowerDown() ");
        powerDown();
        Bundle bundle = new Bundle(1);
        bundle.putInt(FmListener.CALLBACK_FLAG, 10);
        notifyActivityStateChanged(bundle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePowerUp(Bundle bundle) {
        LogUtils.print(TAG, "----->>handlePowerUp() ");
        float f = bundle.getFloat("frequency");
        if (powerUp(f)) {
            firstPlaying(f);
            this.mPausedByTransientLossOfFocus = false;
        }
        Bundle bundle2 = new Bundle(2);
        bundle2.putInt(FmListener.CALLBACK_FLAG, 9);
        bundle2.putInt(FmListener.KEY_TUNE_TO_STATION, this.mCurrentStation);
        notifyActivityStateChanged(bundle2);
    }

    public void setFmMainActivityForeground(boolean z) {
        this.mIsFmMainForeground = z;
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent intent) {
        super.onTaskRemoved(intent);
        stopSelf();
    }

    private boolean firstPlaying(float f) {
        boolean zTuneRadio = false;
        if (this.mPowerStatus != POWER_UP) {
            LogUtils.print(TAG, "firstPlaying, FM is not powered up");
            return false;
        }
        int iComputeStation = FmUtils.computeStation(this.mContext, f);
        LogUtils.print(TAG, "---->>firstPlaying()  firstPlaying: " + f);
        if (FmUtils.isValidStation(this.mContext, iComputeStation) && (zTuneRadio = this.mFmManager.tuneRadio(f))) {
            playFrequency(f);
        }
        if (!zTuneRadio) {
            FmUtils.computeFrequency(this.mContext, this.mCurrentStation);
        }
        return zTuneRadio;
    }

    public boolean setVolume(int volume) {
        int maxVolume = android.os.SystemProperties.getInt("persist.sys.fm.max.volume", 8);
        int targetVolume = 0;
        
        if (volume >= 9) {
            targetVolume = maxVolume;
        } else if (volume == 8) {
            targetVolume = maxVolume > 1 ? maxVolume - 1 : 1;
        } else if (volume == 7) {
            targetVolume = maxVolume > 2 ? maxVolume - 2 : 1;
        } else if (volume == 6) {
            targetVolume = maxVolume > 3 ? maxVolume - 3 : 1;
        } else if (volume == 5) {
            targetVolume = maxVolume > 4 ? maxVolume - 4 : 1;
        } else if (volume == 4) {
            targetVolume = maxVolume > 5 ? maxVolume - 5 : 1;
        } else if (volume == 3) {
            targetVolume = maxVolume > 6 ? maxVolume - 6 : 1;
        } else if (volume == 2) {
            targetVolume = maxVolume > 7 ? maxVolume - 7 : 1;
        } else if (volume == 1) {
            targetVolume = 1;
        } else {
            targetVolume = volume > 0 ? volume : 0;
        }
        
        LogUtils.print(TAG, "setVolume(" + volume + "), new volume=" + targetVolume + ", max_fm_volume=" + maxVolume + ", mIsDeviceOpen=" + this.mIsDeviceOpen);
        
        if (this.mIsDeviceOpen) {
            if (targetVolume == 0) {
                this.mFmManager.setMute(true);
            } else {
                this.mFmManager.setMute(false);
            }
            this.mFmManager.setVolume(targetVolume);
            return true;
        }
        return false;
    }
}
