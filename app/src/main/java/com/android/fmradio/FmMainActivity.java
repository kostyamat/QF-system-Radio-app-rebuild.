package com.android.fmradio;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.qf.os.QFApi;
import android.qf.util.QFKeyEventInfo;
import android.qf.util.UtilEventListener;
import android.qf.util.UtilEventManager;
import android.text.TextUtils;
import android.view.Display;
import android.view.WindowManager;
import android.graphics.Point;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListAdapter;
import android.widget.Toast;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.android.fmradio.FmService;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.iface.FmListener;
import com.android.fmradio.iface.IMediaButtonListener;
import com.android.fmradio.info.FmBandInfo;
import com.android.fmradio.info.FmFreqInfo;
import com.android.fmradio.utils.AllStationInfoUtil;
import com.android.fmradio.utils.FmUtils;
import com.android.fmradio.utils.LogUtils;
import com.android.fmradio.utils.RadioConfigData;
import com.android.fmradio.utils.RdsPsInfoUtil;
import com.android.fmradio.views.PTYItemAdapter;
import com.android.fmradio.views.RadioFreqInfoView;
import com.android.fmradio.views.RadioFreqSliderView;
import com.android.fmradio.views.RadioOperationView;
import com.android.fmradio.views.RadioPresetListView;
import com.android.fmradio.views.RadioStatusView;
import com.qf.skin.manager.base.SkinFragmentActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class FmMainActivity extends SkinFragmentActivity {
    private static String AM_UNIT;
    private static String FM_UNIT;
    private static long mLastButtonEventTime;
    private FmBroadCastReceiver mFmBroadCastReceiver;
    public GridView mGVRdsPty;
    public PTYItemAdapter mGVRdsPtyAdapter;
    private UtilEventManager mKeyEventService;
    private boolean mPreIsInMultiWindowMode;
    private RadioPresetListView.PresetListCallback mPresetListCallback;
    public int mRadioArea;
    private RadioFreqInfoView mRadioFreqInfoView;
    private RadioFreqSliderView mRadioFreqSliderView;
    private RadioOperationView mRadioOperationView;
    private RadioPresetListView mRadioPresetListView;
    private RadioStatusView mRadioStatusView;
    public TunerManagerForExt mTunerManagerForExt;
    private static final String TAG = FmMainActivity.class.getSimpleName();
    private static final String[] BAND_STR = {FmConstants.RADIO_BAND_FM1, FmConstants.RADIO_BAND_FM2, FmConstants.RADIO_BAND_FM3, FmConstants.RADIO_BAND_AM1, FmConstants.RADIO_BAND_AM2, FmConstants.RADIO_BAND_AM3};
    private static final String[] BAND_PRESET_STR = {FmConstants.RADIO_BAND_FM1_PRESET, FmConstants.RADIO_BAND_FM2_PRESET, FmConstants.RADIO_BAND_FM3_PRESET, FmConstants.RADIO_BAND_AM1_PRESET, FmConstants.RADIO_BAND_AM2_PRESET, FmConstants.RADIO_BAND_AM3_PRESET};
    private static final String[] BAND_FREQ_STR = {FmConstants.RADIO_BAND_FM1_FREQ, FmConstants.RADIO_BAND_FM2_FREQ, FmConstants.RADIO_BAND_FM3_FREQ, FmConstants.RADIO_BAND_AM1_FREQ, FmConstants.RADIO_BAND_AM2_FREQ, FmConstants.RADIO_BAND_AM3_FREQ};
    private FmFreqInfo[] mFMStationList = new FmFreqInfo[18];
    private FmFreqInfo[] mAMStationList = new FmFreqInfo[12];
    private HashMap<Integer, FmBandInfo> mBandInfoMap = new HashMap<>();
    private boolean mIsServiceStarted = false;
    private boolean mIsServiceBinder = false;
    private boolean mIsTune = false;
    private boolean mIsActivityForeground = true;
    private FmService mService = null;
    private Context mContext = null;
    private Toast mToast = null;
    public int mBand = 0;
    public int mCurrentStation = 0;
    public int mPresetIndex = 0;
    public int mBandMinFreq = 0;
    public int mBandMaxFreq = 0;
    public int mDiffFreq = 0;
    private float mScale = 1.0f;
    private BroadcastReceiver mLocalReceiver = new BroadcastReceiver() { // from class: com.android.fmradio.FmMainActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(FmConstants.ACTION_FAVORITE_CHANGED)) {
                FmMainActivity.this.mRadioFreqInfoView.updateFavoriteState(intent.getBooleanExtra(FmConstants.EXTRA_FAVORITE_CHANGED, false));
            }
        }
    };
    private FmListener mFmRadioListener = new FmListener() { // from class: com.android.fmradio.FmMainActivity.2
        @Override // com.android.fmradio.iface.FmListener
        public void onCallBack(Bundle bundle) {
            int i = bundle.getInt(FmListener.CALLBACK_FLAG);
            LogUtils.print(FmMainActivity.TAG, "---->>onCallBack() flag: " + i);
            if (i == 11) {
                LogUtils.print(FmMainActivity.TAG, "---->>onCallBack() MSGID_FM_EXIT");
                FmMainActivity.this.mHandler.removeCallbacksAndMessages(null);
            }
            Message messageObtainMessage = FmMainActivity.this.mHandler.obtainMessage(i);
            messageObtainMessage.setData(bundle);
            FmMainActivity.this.mHandler.removeMessages(i);
            FmMainActivity.this.mHandler.sendMessage(messageObtainMessage);
        }

        @Override // com.android.fmradio.iface.FmListener
        public void getChannels(int[] iArr) {
            LogUtils.print(FmMainActivity.TAG, "---->>getChannels() Channels: " + Arrays.toString(iArr));
        }
    };
    private Handler mHandler = new Handler() { // from class: com.android.fmradio.FmMainActivity.3
        private void onUpdateRangInfo() {
            LogUtils.print(FmMainActivity.TAG, "start");
        }

        private void onUpdateControlInfo() {
            updateSTAndLocStatus(FmMainActivity.this.mTunerManagerForExt.getStFlag(), FmMainActivity.this.mTunerManagerForExt.getLocFlag());
        }

        private void updateSTAndLocStatus(int i, int i2) {
            FmMainActivity.this.mRadioStatusView.updateStAndLocStatus(i, i2);
            FmMainActivity.this.mRadioOperationView.updateLocView();
        }

        private void onUpdatePresetList() {
            FmMainActivity fmMainActivity = FmMainActivity.this;
            fmMainActivity.mCurrentStation = fmMainActivity.mTunerManagerForExt.getFrequency();
            FmMainActivity fmMainActivity2 = FmMainActivity.this;
            fmMainActivity2.mBand = fmMainActivity2.mTunerManagerForExt.getBand();
            FmMainActivity fmMainActivity3 = FmMainActivity.this;
            fmMainActivity3.mPresetIndex = fmMainActivity3.mTunerManagerForExt.getPresetIndex();
            LogUtils.print(FmMainActivity.TAG, "mCurrentStation: " + FmMainActivity.this.mCurrentStation + " - mBand: " + FmMainActivity.this.mBand + " - mPresetIndex: " + FmMainActivity.this.mPresetIndex);
            FmMainActivity fmMainActivity4 = FmMainActivity.this;
            fmMainActivity4.refreshStationUI(fmMainActivity4.mCurrentStation);
            FmMainActivity fmMainActivity5 = FmMainActivity.this;
            fmMainActivity5.setBandInfo(fmMainActivity5.mBand, FmMainActivity.this.mPresetIndex, FmMainActivity.this.mCurrentStation);
            FmMainActivity.this.updatePresetList();
            FmMainActivity.this.sendFmInfo();
        }

        private void onUpdateRdsInfo() {
            FmMainActivity.this.mRadioStatusView.updateRdsInfo(FmMainActivity.this.mTunerManagerForExt.getRdsAFSwitch(), FmMainActivity.this.mTunerManagerForExt.getRdsTASwitch());
        }

        private void onUpdateRdsPtyTypeInfo() {
            FmMainActivity.this.mRadioStatusView.updateRdsPtyTypeInfo(FmMainActivity.this.mTunerManagerForExt.getRdsPtyType());
        }

        private void onUpdateRdsPsInfo() {
            FmMainActivity.this.mRadioFreqInfoView.updateFreqValue(FmMainActivity.this.mTunerManagerForExt.getRdsPsInfo());
        }

        private void onUpdateRdsRtInfo() {
            FmMainActivity.this.mRadioStatusView.updateRdsRTInfo(FmMainActivity.this.mTunerManagerForExt.getRdsRTInfo());
        }

        private void onUpdaterRdsPsPresetList() {
            FmMainActivity fmMainActivity = FmMainActivity.this;
            fmMainActivity.mCurrentStation = fmMainActivity.mTunerManagerForExt.getFrequency();
            FmMainActivity fmMainActivity2 = FmMainActivity.this;
            fmMainActivity2.mBand = fmMainActivity2.mTunerManagerForExt.getBand();
            FmMainActivity fmMainActivity3 = FmMainActivity.this;
            fmMainActivity3.mPresetIndex = fmMainActivity3.mTunerManagerForExt.getPresetIndex();
            LogUtils.print(FmMainActivity.TAG, "mCurrentStation: " + FmMainActivity.this.mCurrentStation + " - mBand: " + FmMainActivity.this.mBand + " - mPresetIndex: " + FmMainActivity.this.mPresetIndex);
            FmMainActivity.this.updateRdsPsPresetList();
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            LogUtils.print(FmMainActivity.TAG, "mHandler.handleMessage, what = " + message.what);
            int i = message.what;
            if (i == 13) {
                Bundle data = message.getData();
                boolean z = data.getBoolean(FmListener.KEY_IS_SCAN);
                int i2 = data.getInt(FmListener.KEY_STATION_NUM);
                LogUtils.print(FmMainActivity.TAG, "----->>handleMessage() ---MSGID_SCAN_FINISHED----isScan: " + z + " searchedNum: " + i2);
            }
            if (i == 15) {
                Bundle data2 = message.getData();
                boolean z2 = data2.getBoolean(FmListener.KEY_IS_TUNE);
                FmMainActivity.this.mService.getPowerStatus();
                int i3 = FmService.POWER_UP;
                data2.getBoolean(FmListener.KEY_NEED_NOTIFY_INFO);
                data2.getFloat(FmListener.KEY_TUNE_TO_STATION);
                if (!z2) {
                    LogUtils.print(FmMainActivity.TAG, "mHandler.tune: " + z2);
                    return;
                }
                LogUtils.print(FmMainActivity.TAG, "----->>handleMessage() ---MMM_MSGID_TUNE_FINISHED----mCurrentStation: " + FmMainActivity.this.mCurrentStation);
                return;
            }
            if (i == 30) {
                int i4 = message.getData().getInt(FmListener.KEY_AUDIOFOCUS_CHANGED);
                LogUtils.print(FmMainActivity.TAG, "handleMessage - KEY_AUDIOFOCUS_CHANGED - focusState: " + i4);
                return;
            }
            if (i == 51) {
                FmMainActivity.this.onAutoFinished();
                return;
            }
            if (i == 42) {
                if (FmMainActivity.this.stopScan()) {
                    return;
                }
                KeyEvent keyEvent = (KeyEvent) message.obj;
                if (keyEvent != null && keyEvent.isLongPress()) {
                    FmMainActivity fmMainActivity = FmMainActivity.this;
                    fmMainActivity.onSeekStation(fmMainActivity.mCurrentStation, false);
                    return;
                } else {
                    FmMainActivity.this.onNextOrPreStation(true);
                    return;
                }
            }
            if (i == 43) {
                if (FmMainActivity.this.stopScan()) {
                    return;
                }
                KeyEvent keyEvent2 = (KeyEvent) message.obj;
                if (keyEvent2 != null && keyEvent2.isLongPress()) {
                    FmMainActivity fmMainActivity2 = FmMainActivity.this;
                    fmMainActivity2.onSeekStation(fmMainActivity2.mCurrentStation, true);
                    return;
                } else {
                    FmMainActivity.this.onNextOrPreStation(false);
                    return;
                }
            }
            switch (i) {
                case 9:
                    Bundle data3 = message.getData();
                    FmMainActivity.this.mService.getPowerStatus();
                    int i5 = FmService.POWER_UP;
                    data3.getInt(FmListener.KEY_TUNE_TO_STATION);
                    break;
                case 10:
                    message.getData();
                    break;
                case 11:
                    FmMainActivity.this.finish();
                    break;
                default:
                    switch (i) {
                        case 54:
                            onUpdateRangInfo();
                            break;
                        case 55:
                            onUpdateControlInfo();
                            break;
                        case 56:
                            onUpdatePresetList();
                            break;
                        case 57:
                            onUpdateRdsInfo();
                            break;
                        case 58:
                            onUpdateRdsPtyTypeInfo();
                            break;
                        case 59:
                            onUpdateRdsPsInfo();
                            break;
                        case 60:
                            onUpdateRdsRtInfo();
                            break;
                        case 61:
                            onUpdaterRdsPsPresetList();
                            break;
                    }
                    break;
            }
        }
    };
    private final ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.android.fmradio.FmMainActivity.4
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            FmMainActivity.this.mService = ((FmService.ServiceBinder) iBinder).getService();
            if (FmMainActivity.this.mService == null) {
                LogUtils.print(FmMainActivity.TAG, "onServiceConnected, mService is null");
                FmMainActivity.this.finish();
                return;
            }
            LogUtils.print(FmMainActivity.TAG, "onServiceConnected, mService is not null mCurrentStation: " + FmMainActivity.this.mCurrentStation);
            FmMainActivity.this.powerUpFm();
            FmMainActivity.this.mService.registerFmRadioListener(FmMainActivity.this.mFmRadioListener);
            FmMainActivity.this.mService.setMediaButtonListener(FmMainActivity.this.mMediaButtonListener);
            FmMainActivity.this.mService.setFmMainActivityForeground(FmMainActivity.this.mIsActivityForeground);
            if (!FmMainActivity.this.mService.isServiceInited()) {
                FmMainActivity.this.mService.initService(FmMainActivity.this.mCurrentStation);
                FmMainActivity.this.powerUpFm();
            } else {
                if (FmMainActivity.this.mService.isDeviceOpen()) {
                    if (FmMainActivity.this.mIsTune) {
                        FmMainActivity fmMainActivity = FmMainActivity.this;
                        fmMainActivity.tuneStation(fmMainActivity.mCurrentStation);
                        FmMainActivity.this.mIsTune = false;
                    }
                    FmMainActivity.this.updateCurrentStation();
                    return;
                }
                FmMainActivity.this.exitService();
                FmMainActivity.this.finish();
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            LogUtils.print(FmMainActivity.TAG, "---->>onServiceDisconnected() className: " + componentName);
        }
    };
    private UtilEventListener mKeyListener = new UtilEventListener() { // from class: com.android.fmradio.FmMainActivity.5
        public void onReceived(int i, QFKeyEventInfo qFKeyEventInfo) {
            int action = qFKeyEventInfo.getKeyEventInfo().getAction();
            int keyCode = qFKeyEventInfo.getKeyEventInfo().getKeyCode();
            String str = SystemProperties.get("persist.sys.qf.last_audio_src", "");
            LogUtils.print(FmMainActivity.TAG, "lastAudioSource: " + str + " action: " + action + " keyCode: " + keyCode);
            if (str.startsWith("com.android.fmradio")) {
                if (keyCode == QFApi.getKeyCode("KEYCODE_KNOB_TUNER")) {
                    if (action == 3) {
                        FmMainActivity.this.mTunerManagerForExt.onFine(false);
                        return;
                    } else {
                        if (action == 4) {
                            FmMainActivity.this.mTunerManagerForExt.onFine(true);
                            return;
                        }
                        return;
                    }
                }
                if (keyCode == QFApi.getKeyCode("KEYCODE_STUDY_RADIO")) {
                    if (action == 1 && FmMainActivity.this.mIsActivityForeground) {
                        if (FmMainActivity.this.mBand < 0 || FmMainActivity.this.mBand >= 4) {
                            FmMainActivity.this.onBandExt(0);
                            return;
                        } else {
                            FmMainActivity.this.onBand();
                            return;
                        }
                    }
                    return;
                }
                if (keyCode == QFApi.getKeyCode("KEYCODE_STUDY_RADIO_FM")) {
                    if (action == 1 && FmMainActivity.this.mIsActivityForeground) {
                        LogUtils.print(FmMainActivity.TAG, "KEYCODE_STUDY_RADIO_FM - mBand: " + FmMainActivity.this.mBand);
                        if (FmMainActivity.this.mBand < 0 || FmMainActivity.this.mBand >= 2) {
                            FmMainActivity.this.onBandExt(0);
                            return;
                        } else {
                            FmMainActivity.this.onBand();
                            return;
                        }
                    }
                    return;
                }
                if (keyCode == QFApi.getKeyCode("KEYCODE_STUDY_RADIO_AM")) {
                    if (action == 1 && FmMainActivity.this.mIsActivityForeground) {
                        LogUtils.print(FmMainActivity.TAG, "KEYCODE_STUDY_RADIO_AM - mBand: " + FmMainActivity.this.mBand);
                        if (FmMainActivity.this.mBand != 3) {
                            FmMainActivity.this.onBandExt(3);
                            return;
                        } else {
                            FmMainActivity.this.onBand();
                            return;
                        }
                    }
                    return;
                }
                if (keyCode == QFApi.getKeyCode("KEYCODE_STUDY_SAVE")) {
                    if (action == 1) {
                        FmMainActivity.this.onAuto();
                        return;
                    }
                    return;
                }
                if (keyCode == 274 || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_STEP_FORWARD")) {
                    if (action == 1) {
                        FmMainActivity.this.onFine(false);
                        return;
                    }
                    return;
                }
                if (keyCode == 275 || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_STEP_BACKWARD")) {
                    if (action == 1) {
                        FmMainActivity.this.onFine(true);
                        return;
                    }
                    return;
                }
                if (keyCode == 272) {
                    if (action == 1) {
                        FmMainActivity fmMainActivity = FmMainActivity.this;
                        fmMainActivity.onSeekStation(fmMainActivity.mCurrentStation, true);
                        return;
                    }
                    return;
                }
                if (keyCode == 273) {
                    if (action == 1) {
                        FmMainActivity fmMainActivity2 = FmMainActivity.this;
                        fmMainActivity2.onSeekStation(fmMainActivity2.mCurrentStation, false);
                        return;
                    }
                    return;
                }
                if (keyCode == QFApi.getKeyCode("KEYCODE_STUDY_M1") || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_M2") || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_M3") || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_M4") || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_M5") || keyCode == QFApi.getKeyCode("KEYCODE_STUDY_M6")) {
                    if (action != 1 || FmMainActivity.this.mRadioPresetListView == null) {
                        return;
                    }
                    FmMainActivity.this.mRadioPresetListView.onClickItem(keyCode - QFApi.getKeyCode("KEYCODE_STUDY_M1"));
                    return;
                }
                if ((keyCode == 8 || keyCode == 9 || keyCode == 10 || keyCode == 11 || keyCode == 12 || keyCode == 13) && action == 1 && FmMainActivity.this.mRadioPresetListView != null) {
                    FmMainActivity.this.mRadioPresetListView.onClickItem(keyCode - 8);
                }
            }
        }
    };
    private IMediaButtonListener mMediaButtonListener = new IMediaButtonListener() { // from class: com.android.fmradio.FmMainActivity.6
        @Override // com.android.fmradio.iface.IMediaButtonListener
        public void onMediaButtonEvent(Intent intent, int i) {
            String str = SystemProperties.get("persist.sys.qf.last_audio_src", "");
            LogUtils.print(FmMainActivity.TAG, "keyCode: " + i + " - lastAudioSource: " + str);
            KeyEvent keyEvent = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT");
            switch (i) {
                case 86:
                    FmMainActivity.this.finish();
                    break;
                case 87:
                    FmMainActivity.this.mHandler.removeMessages(42);
                    FmMainActivity.this.mHandler.obtainMessage(42, keyEvent).sendToTarget();
                    break;
                case 88:
                    FmMainActivity.this.mHandler.removeMessages(43);
                    FmMainActivity.this.mHandler.obtainMessage(43, keyEvent).sendToTarget();
                    break;
            }
        }
    };

    public class FmBroadCastReceiver extends BroadcastReceiver {
        public FmBroadCastReceiver() {
        }

        private void voiceTuneStation(Intent intent) {
            int radioAreaAMMinFreq;
            if (FmMainActivity.this.stopScan() || intent == null) {
                return;
            }
            String stringExtra = intent.getStringExtra("band");
            LogUtils.print(FmMainActivity.TAG, "voiceTuneStation - bandStr: " + stringExtra);
            if (stringExtra != null && !stringExtra.isEmpty()) {
                int radioArea = FmUtils.getRadioArea();
                if (stringExtra.equals("fm")) {
                    FmMainActivity fmMainActivity = FmMainActivity.this;
                    fmMainActivity.mBand = 0;
                    radioAreaAMMinFreq = FmUtils.getRadioAreaFMMinFreq(radioArea, fmMainActivity.mBand);
                } else {
                    FmMainActivity.this.mBand = 3;
                    radioAreaAMMinFreq = FmUtils.getRadioAreaAMMinFreq(radioArea);
                }
                float floatExtra = intent.getFloatExtra("freq", radioAreaAMMinFreq);
                int i = (int) floatExtra;
                if (FmMainActivity.this.mBand == 0) {
                    i = (int) (100.0f * floatExtra);
                }
                LogUtils.print(FmMainActivity.TAG, "RADIO_FM_CMD - bandStr: " + stringExtra + " - freq: " + floatExtra + " - validFreq: " + i);
                if (FmUtils.isValidStation(i, FmMainActivity.this.mBand)) {
                    FmMainActivity.this.mTunerManagerForExt.onBand((byte) FmMainActivity.this.mBand);
                    FmMainActivity.this.tuneStation(i, true);
                    return;
                } else {
                    FmMainActivity fmMainActivity2 = FmMainActivity.this;
                    fmMainActivity2.showToast(fmMainActivity2.getString(com.android.fmradio.ext.R.string.range_error));
                    return;
                }
            }
            FmMainActivity fmMainActivity3 = FmMainActivity.this;
            fmMainActivity3.showToast(fmMainActivity3.getString(com.android.fmradio.ext.R.string.range_error));
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            LogUtils.print(FmMainActivity.TAG, "action: " + intent.getAction());
            if (intent.getAction().equals(FmConstants.RADIO_FM_CMD)) {
                voiceTuneStation(intent);
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_PRE_CMD)) {
                FmMainActivity.this.onNextOrPreStation(false);
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_NEXT_CMD)) {
                FmMainActivity.this.onNextOrPreStation(true);
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_STATION_CMD)) {
                FmMainActivity.this.onStation(intent.getStringExtra("com.qf.radio.update_action_key"));
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_SEEK_UP_CMD)) {
                FmMainActivity fmMainActivity = FmMainActivity.this;
                fmMainActivity.onSeekStation(fmMainActivity.mCurrentStation, false);
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_SEEK_DOWN_CMD)) {
                FmMainActivity fmMainActivity2 = FmMainActivity.this;
                fmMainActivity2.onSeekStation(fmMainActivity2.mCurrentStation, true);
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_CLOSE_CMD)) {
                FmMainActivity.this.finish();
                return;
            }
            if (intent.getAction().equals(FmConstants.RADIO_BAND_CMD)) {
                FmMainActivity.this.onBand();
            } else if (intent.getAction().equals("com.qf.action.update_radio_area")) {
                FmMainActivity.this.updateRadioArea();
            } else if (intent.getAction().equals("com.qf.action.ACC_OFF")) {
                FmMainActivity.this.stopScan();
            }
        }
    }

    public Handler getHandler() {
        return this.mHandler;
    }

    private void setStatusBarFullTransparent() {
        Window window = getWindow();
        window.clearFlags(67108864);
        int i = getResources().getConfiguration().uiMode;
        LogUtils.print(TAG, "uiMode: " + i);
        if ((i & 32) == 32) {
            window.getDecorView().setSystemUiVisibility(1280);
        } else {
            window.getDecorView().setSystemUiVisibility(9472);
        }
        window.addFlags(Integer.MIN_VALUE);
        window.setStatusBarColor(0);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onMultiWindowModeChanged(boolean z) {
        super.onMultiWindowModeChanged(z);
        int i = getResources().getConfiguration().uiMode;
        int appBgStyle = FmUtils.getAppBgStyle();
        LogUtils.print(TAG, "start - mPreIsInMultiWindowMode: " + this.mPreIsInMultiWindowMode + " - isInMultiWindowMode: " + isInMultiWindowMode() + " - appBgStyle: " + appBgStyle);
        if (this.mPreIsInMultiWindowMode && !z) {
            initViewScale();
            setContentView(com.android.fmradio.ext.R.layout.main);
            View viewFindViewById = findViewById(com.android.fmradio.ext.R.id.layout_main);
            if ((i & 32) == 32) {
                if (appBgStyle == 1) {
                    viewFindViewById.setBackgroundResource(com.android.fmradio.ext.R.drawable.radio_bg2);
                } else if (appBgStyle == 2) {
                    viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
                }
            } else if (QFApi.isClientProduct("jitu2")) {
                viewFindViewById.setBackgroundResource(com.android.fmradio.ext.R.drawable.radio_bg2);
            } else {
                viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
            }
        } else if (this.mPreIsInMultiWindowMode && z) {
            setContentView(com.android.fmradio.ext.R.layout.split_main);
            View viewFindViewById2 = findViewById(com.android.fmradio.ext.R.id.layout_main);
            if ((i & 32) == 32 && QFApi.isClientProduct("jitu2")) {
                viewFindViewById2.setBackgroundResource(com.android.fmradio.ext.R.drawable.radio_bg2);
            } else {
                viewFindViewById2.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
            }
        }
        LogUtils.print(TAG, "update preset list data");
        initData();
        initUiComponent();
        updatePresetList();
    }

    @Override // com.qf.skin.manager.base.SkinFragmentActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setStatusBarFullTransparent();
        SystemProperties.set("sys.qf.radio.status", "true");
        setVolumeControlStream(3);
        this.mPreIsInMultiWindowMode = isInMultiWindowMode();
        LogUtils.print(TAG, "mPreIsInMultiWindowMode: " + this.mPreIsInMultiWindowMode);
        initViewScale();
        if (this.mPreIsInMultiWindowMode) {
            setContentView(com.android.fmradio.ext.R.layout.split_main);
        } else {
            setContentView(com.android.fmradio.ext.R.layout.main);
        }
        setBackground();
        this.mContext = getApplicationContext();
        initData();
        initUiComponent();
        initUtilEventManager();
        registerReceiver();
    }

    private void setBackground() {
        int i = getResources().getConfiguration().uiMode;
        int appBgStyle = FmUtils.getAppBgStyle();
        int i2 = getResources().getConfiguration().orientation;
        LogUtils.print(TAG, "mPreIsInMultiWindowMode: " + this.mPreIsInMultiWindowMode + " - uiMode: " + i + " - appBgStyle: " + appBgStyle + " - orientation: " + i2);
        View viewFindViewById = findViewById(com.android.fmradio.ext.R.id.layout_main);
        if (this.mPreIsInMultiWindowMode) {
            if ((i & 32) == 32) {
                if (QFApi.isClientProduct("jitu2")) {
                    viewFindViewById.setBackgroundResource(com.android.fmradio.ext.R.drawable.radio_bg2);
                    return;
                } else {
                    viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
                    return;
                }
            }
            viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
            return;
        }
        if ((i & 32) != 32) {
            if (QFApi.isClientProduct("jitu2")) {
                viewFindViewById.setBackgroundResource(com.android.fmradio.ext.R.drawable.radio_bg2);
                return;
            } else {
                viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
                return;
            }
        }
        if (appBgStyle != 1) {
            if (appBgStyle == 2) {
                viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
            }
        } else if (i2 == 1) {
            viewFindViewById.setBackgroundColor(getColor(com.android.fmradio.ext.R.color.app_bg_color));
        } else {
            viewFindViewById.setBackgroundResource(com.android.fmradio.ext.R.drawable.radio_bg2);
        }
    }

    @Override // com.qf.skin.manager.base.SkinFragmentActivity, androidx.fragment.app.FragmentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        LogUtils.print(TAG, "newConfig: " + configuration);
        this.mPreIsInMultiWindowMode = isInMultiWindowMode();
        LogUtils.print(TAG, "mPreIsInMultiWindowMode: " + this.mPreIsInMultiWindowMode);
        initViewScale();
        if (BuildConfig.UseSkinLib.booleanValue()) {
            setStatusBarFullTransparent();
            setBackground();
        }
    }

    private void initViewScale() {
        Display display = getWindowManager().getDefaultDisplay();
        Point point = new Point();
        display.getRealSize(point);
        int screenWidth = point.x;
        int screenHeight = point.y;
        Configuration config = getResources().getConfiguration();
        int densityDpi = config.densityDpi;
        int orientation = config.orientation;
        int smallestScreenWidthDp = config.smallestScreenWidthDp;
        int statusBarHeight = FmUtils.getStatusBarHeight(this);
        int navigationBarHeight = FmUtils.getNavigationBarHeight(this);
        
        LogUtils.print(TAG, "smallestScreenWidthDp: " + smallestScreenWidthDp + " - densityDpi: " + densityDpi + " - orientation: " + orientation + " - screenWidth: " + screenWidth + " - screenHeight: " + screenHeight + " - statusBarHeight: " + statusBarHeight + " - navigationBarHeight: " + navigationBarHeight + " - mPreIsInMultiWindowMode: " + this.mPreIsInMultiWindowMode);
        
        int dp_h30 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h30);
        int dp_h115 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h115);
        int dp_h40 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h40);
        int dp_h126 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h126);
        int dp_h122 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h122);
        int dp_h102 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h102);
        
        float scale = 1.0f;
        
        if (android.qf.os.QFApi.isShuPing() || (android.qf.os.QFApi.isYaoTouJi() && android.qf.os.QFApi.showNaviBar()) || android.qf.os.QFApi.getProjectType().equals("navi4")) {
            int dp_h20 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h20);
            int displayHeight;
            if (this.mPreIsInMultiWindowMode) {
                dp_h40 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h30);
                dp_h126 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h160);
                dp_h122 = dp_h122 * 2;
                dp_h115 = 0;
                displayHeight = ((screenHeight - statusBarHeight) - navigationBarHeight) / 2;
            } else {
                dp_h122 = dp_h122 * 2;
                displayHeight = (screenHeight - statusBarHeight) - navigationBarHeight;
            }
            
            int h37 = ((dp_h20 * 3) + dp_h115) + dp_h40;
            int h44 = ((h37 + dp_h126) + dp_h122) + dp_h102;
            LogUtils.print(TAG, "1 viewDisplayHeight: " + h44 + " - displayHeight: " + displayHeight);
            if (h44 > displayHeight) {
                scale = ((float)(displayHeight - h37) * 1.0f) / (float)((dp_h126 + dp_h122) + dp_h102);
            } else {
                scale = 1.0f;
            }
            
            if (Float.compare(scale, 1.0f) == 0) {
                if (this.mPreIsInMultiWindowMode) {
                    scale = 0.8f;
                } else {
                    scale = 0.9f;
                }
            }
        } else {
            if (this.mPreIsInMultiWindowMode) {
                dp_h40 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h30);
                dp_h126 = getResources().getDimensionPixelOffset(com.android.fmradio.ext.R.dimen.dp_h160);
                dp_h122 = dp_h122 * 2;
                dp_h115 = 0;
            }
            
            int naviBarPosition = android.os.SystemProperties.getInt("persist.sys.navi_bar_position", 0);
            LogUtils.print(TAG, "naviBarPosition: " + naviBarPosition);
            int displayHeight = screenHeight - statusBarHeight;
            if (android.qf.os.QFApi.showNaviBar() && !android.qf.os.QFApi.getProjectType().equals("navi3") && naviBarPosition == 0) {
                displayHeight -= navigationBarHeight;
            }
            
            int h34 = ((dp_h30 * 3) + dp_h115) + dp_h40;
            int h43 = ((h34 + dp_h126) + dp_h122) + dp_h102;
            LogUtils.print(TAG, "2 viewDisplayHeight: " + h43 + " - displayHeight: " + displayHeight);
            if (h43 > displayHeight) {
                scale = ((float)(displayHeight - h34) * 1.0f) / (float)((dp_h126 + dp_h122) + dp_h102);
            } else {
                scale = 1.0f;
            }
            
            if (this.mPreIsInMultiWindowMode) {
                if (Float.compare(scale, 1.0f) == 0) {
                    scale = 0.9f;
                }
            }
        }
        
        LogUtils.print(TAG, "scale: " + scale + " - mPreIsInMultiWindowMode: " + this.mPreIsInMultiWindowMode);
        this.mScale = scale;
    }

    public float getScale() {
        return this.mScale;
    }

    private void initData() {
        FM_UNIT = getResources().getString(com.android.fmradio.ext.R.string.text_MHz);
        AM_UNIT = getResources().getString(com.android.fmradio.ext.R.string.text_KHz);
        this.mTunerManagerForExt = TunerManagerForExt.getInstance();
        this.mTunerManagerForExt.init(this);
        updateRadioArea();
        this.mCurrentStation = FmStation.getCurrentStation(this.mContext);
        this.mBand = FmStation.getCurrentBand(this.mContext);
        LogUtils.print(TAG, "initData - mRadioArea: " + this.mRadioArea + " - mBand: " + this.mBand + " - mCurrentStation: " + this.mCurrentStation);
        initFreq();
        initBandInfo();
        initStationList();
    }

    private void resetRadioData() {
        int radioAreaAMMinFreq;
        LogUtils.print(TAG, "resetRadioData - start");
        setBand(0);
        FmStation.setCurrentBand(this.mContext, 0);
        this.mRadioArea = FmUtils.getRadioArea();
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.onRadioArea(this.mRadioArea);
        }
        RadioConfigData.setRadioArea(this, FmConstants.RADIO_AREA_CHANGE_ACTION, this.mRadioArea);
        this.mCurrentStation = FmUtils.getRadioAreaFMMinFreq(this.mRadioArea, this.mBand);
        FmStation.setCurrentStation(this.mContext, this.mCurrentStation);
        initFreq();
        RadioFreqSliderView radioFreqSliderView = this.mRadioFreqSliderView;
        if (radioFreqSliderView != null) {
            radioFreqSliderView.setSlider();
        }
        this.mBandInfoMap.clear();
        for (int i = 0; i < 5; i++) {
            if (i >= 0 && i <= 2) {
                radioAreaAMMinFreq = FmUtils.getRadioAreaFMMinFreq(this.mRadioArea, i);
            } else {
                radioAreaAMMinFreq = FmUtils.getRadioAreaAMMinFreq(this.mRadioArea);
            }
            LogUtils.print(TAG, "resetRadioData - setBandInfo");
            setBandInfo(i, 0, radioAreaAMMinFreq);
        }
        resetStationList(true);
        resetStationList(false);
        clearButtonText();
        FmStation.cleanAllStations(this.mContext);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRadioArea() {
        this.mRadioArea = FmUtils.getRadioArea();
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.onRadioArea(this.mRadioArea);
        }
        int radioArea = RadioConfigData.getRadioArea(this, FmConstants.RADIO_AREA_CHANGE_ACTION);
        LogUtils.print(TAG, "updateRadioArea - new_radioArea: " + this.mRadioArea + " - old_radioArea: " + radioArea);
        if (this.mRadioArea != radioArea) {
            resetRadioData();
        }
    }

    private void initFreq() {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this))) {
            this.mBandMinFreq = FmUtils.getRadioAreaFMMinFreq(this.mRadioArea, this.mBand);
            this.mBandMaxFreq = FmUtils.getRadioAreaFMMaxFreq(this.mRadioArea, this.mBand);
        } else {
            this.mBandMinFreq = FmUtils.getRadioAreaAMMinFreq(this.mRadioArea);
            this.mBandMaxFreq = FmUtils.getRadioAreaAMMaxFreq(this.mRadioArea);
        }
        LogUtils.print(TAG, "initFreq - mBandMinFreq: " + this.mBandMinFreq + " - mBandMaxFreq: " + this.mBandMaxFreq);
        this.mDiffFreq = this.mBandMaxFreq - this.mBandMinFreq;
    }

    private void initStationList() {
        LogUtils.print(TAG, "initStationList - start");
        updateStationList(true);
        updateStationList(false);
        LogUtils.print(TAG, "initStationList - end");
    }

    private void updateStationList(boolean z) {
        LogUtils.print(TAG, "start - isFMBand: " + z + " - mBand: " + this.mBand + " - mRadioArea: " + this.mRadioArea);
        int i = !z ? 1 : 0;
        ArrayList arrayList = new ArrayList();
        byte[] bArr = new byte[46];
        bArr[0] = (byte) (((i & 1) << 3) | (this.mBand & 7));
        for (int i2 = 0; i2 < 5; i2++) {
            if (z) {
                if (i2 < 3) {
                    FmBandInfo fmBandInfo = this.mBandInfoMap.get(Integer.valueOf(i2));
                    byte[] bArrInt2Bytes = FmUtils.int2Bytes(fmBandInfo.getBandFreq(), 2);
                    int i3 = i2 * 2;
                    bArr[i3 + 1] = bArrInt2Bytes[1];
                    bArr[i3 + 2] = bArrInt2Bytes[0];
                    LogUtils.print(TAG, "updateStationList - band: " + i2 + " - bandPreset: " + fmBandInfo.getBandPreset());
                    bArr[i2 + 1 + 6] = (byte) (fmBandInfo.getBandPreset() & 255);
                }
            } else if (i2 >= 3) {
                FmBandInfo fmBandInfo2 = this.mBandInfoMap.get(Integer.valueOf(i2));
                byte[] bArrInt2Bytes2 = FmUtils.int2Bytes(fmBandInfo2.getBandFreq(), 2);
                int i4 = i2 - 3;
                int i5 = i4 * 2;
                bArr[i5 + 1] = bArrInt2Bytes2[1];
                bArr[i5 + 2] = bArrInt2Bytes2[0];
                LogUtils.print(TAG, "updateStationList - band: " + i2 + " - bandPreset: " + fmBandInfo2.getBandPreset());
                bArr[i4 + 1 + 6] = (byte) (fmBandInfo2.getBandPreset() & 255);
            }
        }
        Cursor cursorQueryStations = FmStation.queryStations(this.mContext, i);
        if (cursorQueryStations != null) {
            LogUtils.print(TAG, "updateStationList - cursor.getCount: " + cursorQueryStations.getCount());
            int i6 = 10;
            while (cursorQueryStations.moveToNext()) {
                int i7 = cursorQueryStations.getInt(cursorQueryStations.getColumnIndex(FmStation.Station.INDEX));
                int i8 = cursorQueryStations.getInt(cursorQueryStations.getColumnIndex(FmStation.Station.FREQUENCY));
                LogUtils.print(TAG, "freq: " + i8 + " - index: " + i7 + " - presetIndex: " + i6);
                FmFreqInfo fmFreqInfo = new FmFreqInfo();
                fmFreqInfo.setBand(i);
                fmFreqInfo.setFreqIndex(i7);
                fmFreqInfo.setFreq(i8);
                arrayList.add(fmFreqInfo);
                byte[] bArrInt2Bytes3 = FmUtils.int2Bytes(i8, 2);
                int i9 = i6 + 1;
                bArr[i6] = bArrInt2Bytes3[1];
                i6 = i9 + 1;
                bArr[i9] = bArrInt2Bytes3[0];
                if (i6 == 46) {
                    break;
                }
            }
            cursorQueryStations.close();
        }
        if (this.mTunerManagerForExt != null && cursorQueryStations != null && cursorQueryStations.getCount() == 0) {
            int i10 = 4;
            if (z) {
                int i11 = 10;
                for (int i12 = 0; i12 < 18; i12++) {
                    int i13 = 8750;
                    int i14 = this.mRadioArea;
                    if (i14 == 0) {
                        i13 = FmConstants.RADIO_AREA_USA_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 1) {
                        i13 = FmConstants.RADIO_AREA_WESTERN_EUROPE_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 2) {
                        i13 = FmConstants.RADIO_AREA_SOUTH_AMERICA_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 3) {
                        if (i12 < 6) {
                            i13 = FmConstants.RADIO_AREA_EASTERN_EUROPE_FM1_DEFAULT_PRESET_LIST[i12];
                        } else {
                            i13 = FmConstants.RADIO_AREA_EASTERN_EUROPE_FM2_DEFAULT_PRESET_LIST[i12 % 6];
                        }
                    } else if (i14 == 4) {
                        i13 = FmConstants.RADIO_AREA_CHINA_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 5) {
                        i13 = FmConstants.RADIO_AREA_JAPAN_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 6) {
                        i13 = FmConstants.RADIO_AREA_SOUTHEAST_ASIA_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 7) {
                        i13 = FmConstants.RADIO_AREA_SOUTH_AMERICA2_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    } else if (i14 == 8) {
                        i13 = FmConstants.RADIO_AREA_SOUTH_AMERICA3_FM_DEFAULT_PRESET_LIST[i12 % 6];
                    }
                    FmFreqInfo fmFreqInfo2 = new FmFreqInfo();
                    fmFreqInfo2.setBand(i);
                    fmFreqInfo2.setFreqIndex(i12);
                    fmFreqInfo2.setFreq(i13);
                    arrayList.add(fmFreqInfo2);
                    byte[] bArrInt2Bytes4 = FmUtils.int2Bytes(i13, 2);
                    int i15 = i11 + 1;
                    bArr[i11] = bArrInt2Bytes4[1];
                    i11 = i15 + 1;
                    bArr[i15] = bArrInt2Bytes4[0];
                }
            } else {
                int i16 = 0;
                int i17 = 10;
                while (i16 < 12) {
                    int i18 = 531;
                    int i19 = this.mRadioArea;
                    if (i19 == 0) {
                        i18 = FmConstants.RADIO_AREA_USA_AM_DEFAULT_PRESET_LIST[i16 % 6];
                    } else if (i19 == 1) {
                        i18 = FmConstants.RADIO_AREA_WESTERN_EUROPE_AM_DEFAULT_PRESET_LIST[i16 % 6];
                    } else if (i19 == 2) {
                        i18 = FmConstants.RADIO_AREA_SOUTH_AMERICA_AM_DEFAULT_PRESET_LIST[i16 % 6];
                    } else {
                        if (i19 == 3) {
                            i18 = FmConstants.RADIO_AREA_EASTERN_EUROPE_AM_DEFAULT_PRESET_LIST[i16 % 6];
                        } else if (i19 == i10) {
                            i18 = FmConstants.RADIO_AREA_CHINA_AM_DEFAULT_PRESET_LIST[i16 % 6];
                        } else if (i19 == 5) {
                            i18 = FmConstants.RADIO_AREA_JAPAN_AM_DEFAULT_PRESET_LIST[i16 % 6];
                            FmFreqInfo fmFreqInfo3 = new FmFreqInfo();
                            fmFreqInfo3.setBand(i);
                            fmFreqInfo3.setFreqIndex(i16);
                            fmFreqInfo3.setFreq(i18);
                            arrayList.add(fmFreqInfo3);
                            byte[] bArrInt2Bytes5 = FmUtils.int2Bytes(i18, 2);
                            int i20 = i17 + 1;
                            bArr[i17] = bArrInt2Bytes5[1];
                            i17 = i20 + 1;
                            bArr[i20] = bArrInt2Bytes5[0];
                            i16++;
                            i10 = 4;
                        } else {
                            if (i19 == 6) {
                                i18 = FmConstants.RADIO_AREA_SOUTHEAST_ASIA_AM_DEFAULT_PRESET_LIST[i16 % 6];
                            } else if (i19 == 7) {
                                i18 = FmConstants.RADIO_AREA_SOUTH_AMERICA2_AM_DEFAULT_PRESET_LIST[i16 % 6];
                            } else if (i19 == 8) {
                                i18 = FmConstants.RADIO_AREA_SOUTH_AMERICA3_AM_DEFAULT_PRESET_LIST[i16 % 6];
                            }
                            FmFreqInfo fmFreqInfo32 = new FmFreqInfo();
                            fmFreqInfo32.setBand(i);
                            fmFreqInfo32.setFreqIndex(i16);
                            fmFreqInfo32.setFreq(i18);
                            arrayList.add(fmFreqInfo32);
                            byte[] bArrInt2Bytes52 = FmUtils.int2Bytes(i18, 2);
                            int i202 = i17 + 1;
                            bArr[i17] = bArrInt2Bytes52[1];
                            i17 = i202 + 1;
                            bArr[i202] = bArrInt2Bytes52[0];
                            i16++;
                            i10 = 4;
                        }
                        FmFreqInfo fmFreqInfo322 = new FmFreqInfo();
                        fmFreqInfo322.setBand(i);
                        fmFreqInfo322.setFreqIndex(i16);
                        fmFreqInfo322.setFreq(i18);
                        arrayList.add(fmFreqInfo322);
                        byte[] bArrInt2Bytes522 = FmUtils.int2Bytes(i18, 2);
                        int i2022 = i17 + 1;
                        bArr[i17] = bArrInt2Bytes522[1];
                        i17 = i2022 + 1;
                        bArr[i2022] = bArrInt2Bytes522[0];
                        i16++;
                        i10 = 4;
                    }
                    FmFreqInfo fmFreqInfo3222 = new FmFreqInfo();
                    fmFreqInfo3222.setBand(i);
                    fmFreqInfo3222.setFreqIndex(i16);
                    fmFreqInfo3222.setFreq(i18);
                    arrayList.add(fmFreqInfo3222);
                    byte[] bArrInt2Bytes5222 = FmUtils.int2Bytes(i18, 2);
                    int i20222 = i17 + 1;
                    bArr[i17] = bArrInt2Bytes5222[1];
                    i17 = i20222 + 1;
                    bArr[i20222] = bArrInt2Bytes5222[0];
                    i16++;
                    i10 = 4;
                }
            }
        }
        LogUtils.print(TAG, "data: " + FmUtils.ByteToString(bArr));
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.setPresetList(bArr);
        }
        if (FmUtils.isFMBand(this.mBand)) {
            resetStationList(true);
        } else {
            resetStationList(false);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("stationList - ");
        int size = arrayList.size();
        for (int i21 = 0; i21 < size; i21++) {
            FmFreqInfo fmFreqInfo4 = (FmFreqInfo) arrayList.get(i21);
            if (z) {
                this.mFMStationList[i21] = fmFreqInfo4;
            } else {
                this.mAMStationList[i21] = fmFreqInfo4;
            }
            sb.append(fmFreqInfo4.getFreqIndex());
            sb.append(" : ");
            sb.append(fmFreqInfo4.getBand());
            sb.append(" : ");
            sb.append(fmFreqInfo4.getFreq());
            sb.append(" -- ");
        }
        LogUtils.print(TAG, sb.toString());
    }

    private void initBandInfo() {
        for (int i = 0; i < 5; i++) {
            FmBandInfo fmBandInfo = new FmBandInfo();
            int fMBand = RadioConfigData.getFMBand(this, BAND_STR[i]);
            if (fMBand == -1) {
                fMBand = i;
            }
            int fMBandPreset = RadioConfigData.getFMBandPreset(this, BAND_PRESET_STR[i]);
            int fMBandFreq = RadioConfigData.getFMBandFreq(this, BAND_FREQ_STR[i]);
            LogUtils.print(TAG, "1 initBandInfo - band: " + fMBand + " - bandPreset: " + fMBandPreset + " - bandFreq: " + fMBandFreq);
            if (fMBandFreq == 0) {
                if (fMBand >= 0 && fMBand <= 2) {
                    fMBandFreq = FmUtils.getRadioAreaFMMinFreq(this.mRadioArea, fMBand);
                } else {
                    fMBandFreq = FmUtils.getRadioAreaAMMinFreq(this.mRadioArea);
                }
            }
            LogUtils.print(TAG, "2 initBandInfo - band: " + fMBand + " - bandPreset: " + fMBandPreset + " - bandFreq: " + fMBandFreq);
            fmBandInfo.setBand(fMBand);
            fmBandInfo.setBandPreset(fMBandPreset);
            fmBandInfo.setBandFreq(fMBandFreq);
            this.mBandInfoMap.put(Integer.valueOf(i), fmBandInfo);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBandInfo(int i, int i2, int i3) {
        FmBandInfo fmBandInfo = new FmBandInfo();
        fmBandInfo.setBand(i);
        fmBandInfo.setBandPreset(i2);
        fmBandInfo.setBandFreq(i3);
        LogUtils.print(TAG, "setBandInfo - band: " + i + " - bandPreset: " + i2 + " - bandFreq: " + i3);
        this.mBandInfoMap.put(Integer.valueOf(i), fmBandInfo);
        RadioConfigData.setFMBand(this, BAND_STR[i], i);
        RadioConfigData.setFMBandPreset(this, BAND_PRESET_STR[i], i2);
        RadioConfigData.setFMBandFreq(this, BAND_FREQ_STR[i], i3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateStationList(int i, int i2, boolean z) {
        if (FmUtils.isFMBand(this.mBand)) {
            if (z) {
                FmStation.cleanSearchedStations(this.mContext, 0);
            }
            int i3 = (this.mBand * 6) + i;
            FmFreqInfo fmFreqInfo = new FmFreqInfo();
            fmFreqInfo.setBand(0);
            fmFreqInfo.setFreqIndex(i3);
            fmFreqInfo.setFreq(i2);
            this.mFMStationList[i3] = fmFreqInfo;
            return;
        }
        if (z) {
            FmStation.cleanSearchedStations(this.mContext, 1);
        }
        int i4 = ((this.mBand - 3) * 6) + i;
        FmFreqInfo fmFreqInfo2 = new FmFreqInfo();
        fmFreqInfo2.setBand(1);
        fmFreqInfo2.setFreqIndex(i4);
        fmFreqInfo2.setFreq(i2);
        this.mAMStationList[i4] = fmFreqInfo2;
    }

    private void resetStationList(boolean z) {
        if (!z) {
            for (int i = 0; i < 12; i++) {
                FmFreqInfo fmFreqInfo = new FmFreqInfo();
                fmFreqInfo.setBand(1);
                this.mAMStationList[i] = fmFreqInfo;
            }
            return;
        }
        for (int i2 = 0; i2 < 18; i2++) {
            FmFreqInfo fmFreqInfo2 = new FmFreqInfo();
            fmFreqInfo2.setBand(0);
            this.mFMStationList[i2] = fmFreqInfo2;
        }
    }

    public void setFreq(int i) {
        LogUtils.print(TAG, "setFreq - freq: " + i);
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.onTuneExt(i);
        }
    }

    private void setBand(int i) {
        this.mBand = i;
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.onBand((byte) this.mBand);
        }
    }

    private void resetBand() {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this))) {
            if (this.mRadioArea == 3 && this.mBand != 0) {
                this.mBand = 1;
                return;
            } else {
                this.mBand = 0;
                return;
            }
        }
        this.mBand = 3;
    }

    private void initUiComponent() {
        initRadioFreqSliderView();
        initRdsPtyView();
        initRadioStatusView();
        initRadioFreqInfoView();
        initPresetListView();
        initRadioOperationView();
    }

    private void initRadioOperationView() {
        this.mRadioOperationView = (RadioOperationView) findViewById(com.android.fmradio.ext.R.id.radio_op_view);
        this.mRadioOperationView.setActivity(this);
    }

    private void initRdsPtyView() {
        this.mGVRdsPty = (GridView) findViewById(com.android.fmradio.ext.R.id.gv_radio_pty);
        this.mGVRdsPty.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.android.fmradio.FmMainActivity.7
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                if (QFApi.isBTPhoneStartup()) {
                    return;
                }
                LogUtils.print(FmMainActivity.TAG, "initRdsPty - position: " + i);
                FmMainActivity.this.requestAudioFocus();
                FmMainActivity.this.onRdsPtyItemClick(i);
            }
        });
        this.mGVRdsPtyAdapter = new PTYItemAdapter(this, FmConstants.RDS_PTY_DATAS);
        this.mGVRdsPtyAdapter.setPtyType(this.mTunerManagerForExt.getRdsPtyType());
        this.mGVRdsPty.setAdapter((ListAdapter) this.mGVRdsPtyAdapter);
    }

    private void initRadioFreqSliderView() {
        this.mRadioFreqSliderView = (RadioFreqSliderView) findViewById(com.android.fmradio.ext.R.id.layout_radio_freq_slider);
        this.mRadioFreqSliderView.setActivity(this);
        this.mRadioFreqSliderView.initSlider();
    }

    private void initRadioFreqInfoView() {
        this.mRadioFreqInfoView = (RadioFreqInfoView) findViewById(com.android.fmradio.ext.R.id.layout_radio_freq_info);
        this.mRadioFreqInfoView.setActivity(this);
    }

    private void initRadioStatusView() {
        this.mRadioStatusView = (RadioStatusView) findViewById(com.android.fmradio.ext.R.id.layout_radio_status);
        this.mRadioStatusView.setActivity(this);
    }

    private void initPresetListView() {
        this.mPresetListCallback = new RadioPresetListView.PresetListCallback() { // from class: com.android.fmradio.FmMainActivity.8
            @Override // com.android.fmradio.views.RadioPresetListView.PresetListCallback
            public void onClickItem(int i) {
                int i2;
                int freq;
                if (QFApi.isBTPhoneStartup() || FmMainActivity.this.restorePowerUp() || FmMainActivity.this.stopScan()) {
                    return;
                }
                FmMainActivity.this.requestAudioFocus();
                LogUtils.print(FmMainActivity.TAG, "mCurrentStation: " + FmMainActivity.this.mCurrentStation + " - mBand: " + FmMainActivity.this.mBand + " - id: " + i);
                if (FmUtils.isFMBand(FmMainActivity.this.mBand)) {
                    i2 = (FmMainActivity.this.mBand * 6) + i;
                    freq = FmMainActivity.this.mFMStationList[i2].getFreq();
                    if (freq != 0) {
                        FmMainActivity fmMainActivity = FmMainActivity.this;
                        fmMainActivity.setBandInfo(fmMainActivity.mBand, i + 1, freq);
                    } else {
                        FmMainActivity fmMainActivity2 = FmMainActivity.this;
                        fmMainActivity2.setBandInfo(fmMainActivity2.mBand, 0, freq);
                    }
                } else {
                    i2 = ((FmMainActivity.this.mBand % 3) * 6) + i;
                    freq = FmMainActivity.this.mAMStationList[i2].getFreq();
                    if (freq != 0) {
                        FmMainActivity fmMainActivity3 = FmMainActivity.this;
                        fmMainActivity3.setBandInfo(fmMainActivity3.mBand, i + 1, freq);
                    } else {
                        FmMainActivity fmMainActivity4 = FmMainActivity.this;
                        fmMainActivity4.setBandInfo(fmMainActivity4.mBand, 0, freq);
                    }
                }
                LogUtils.print(FmMainActivity.TAG, "freq: " + freq + " - mBand: " + FmMainActivity.this.mBand + " - index: " + i2);
                FmMainActivity.this.mTunerManagerForExt.onPresetSelect((byte) (i + 1));
            }

            @Override // com.android.fmradio.views.RadioPresetListView.PresetListCallback
            public void onLongClickItem(int i) {
                if (QFApi.isBTPhoneStartup() || FmMainActivity.this.restorePowerUp() || FmMainActivity.this.stopScan()) {
                    return;
                }
                FmMainActivity.this.requestAudioFocus();
                String rdsPsInfo = FmMainActivity.this.mTunerManagerForExt.getRdsPsInfo();
                LogUtils.print(FmMainActivity.TAG, "mCurrentStation: " + FmMainActivity.this.mCurrentStation + " - id: " + i + " - psName: " + rdsPsInfo);
                if (!TextUtils.isEmpty(rdsPsInfo)) {
                    if (RdsPsInfoUtil.rdsPsExist(FmMainActivity.this.mContext, FmMainActivity.this.mCurrentStation)) {
                        rdsPsInfo = RdsPsInfoUtil.getRdsPsName(FmMainActivity.this.mContext, FmMainActivity.this.mCurrentStation);
                        LogUtils.print(FmMainActivity.TAG, "rds ps is exist - psName: " + rdsPsInfo);
                    }
                    FmMainActivity fmMainActivity = FmMainActivity.this;
                    fmMainActivity.onUpdateStationName(fmMainActivity.mCurrentStation, rdsPsInfo);
                    AllStationInfoUtil.updateAllStationInfoData(FmMainActivity.this.mContext, FmConstants.ALL_STATION_INFO_KEY, FmMainActivity.this.mCurrentStation, rdsPsInfo);
                    RdsPsInfoUtil.updateRdsPsInfoData(FmMainActivity.this.mContext, FmConstants.RDS_PS_INFO_KEY, FmMainActivity.this.mCurrentStation, rdsPsInfo);
                }
                FmMainActivity fmMainActivity2 = FmMainActivity.this;
                fmMainActivity2.updateStationList(i, fmMainActivity2.mCurrentStation, true);
                FmMainActivity fmMainActivity3 = FmMainActivity.this;
                int i2 = i + 1;
                fmMainActivity3.setBandInfo(fmMainActivity3.mBand, i2, FmMainActivity.this.mCurrentStation);
                FmMainActivity.this.onAutoFinished();
                FmMainActivity.this.mTunerManagerForExt.onPresetSave((byte) i2);
            }
        };
        this.mRadioPresetListView = (RadioPresetListView) findViewById(com.android.fmradio.ext.R.id.radio_preset_list_view);
        this.mRadioPresetListView.setPresetListCallback(this.mPresetListCallback);
    }

    private void initUtilEventManager() {
        this.mKeyEventService = (UtilEventManager) getSystemService("util_service");
        try {
            this.mKeyEventService.RPC_KeyEventChangedListener(this.mKeyListener);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void uninitUtilEventManager() {
        try {
            this.mKeyEventService.RPC_RemoveListener(this.mKeyListener);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(FmConstants.RADIO_FM_CMD);
        intentFilter.addAction(FmConstants.RADIO_CLOSE_CMD);
        intentFilter.addAction(FmConstants.RADIO_PRE_CMD);
        intentFilter.addAction(FmConstants.RADIO_NEXT_CMD);
        intentFilter.addAction(FmConstants.RADIO_STATION_CMD);
        intentFilter.addAction(FmConstants.RADIO_SEEK_UP_CMD);
        intentFilter.addAction(FmConstants.RADIO_SEEK_DOWN_CMD);
        intentFilter.addAction(FmConstants.RADIO_BAND_CMD);
        intentFilter.addAction("com.qf.action.ACC_OFF");
        intentFilter.addAction("com.qf.action.update_radio_area");
        this.mFmBroadCastReceiver = new FmBroadCastReceiver();
        registerReceiver(this.mFmBroadCastReceiver, intentFilter);
        IntentFilter intentFilter2 = new IntentFilter();
        intentFilter2.addAction(FmConstants.ACTION_FAVORITE_CHANGED);
        LocalBroadcastManager.getInstance(this.mContext).registerReceiver(this.mLocalReceiver, intentFilter2);
    }

    private void unregisterReceiver() {
        FmBroadCastReceiver fmBroadCastReceiver = this.mFmBroadCastReceiver;
        if (fmBroadCastReceiver != null) {
            unregisterReceiver(fmBroadCastReceiver);
        }
        if (this.mLocalReceiver != null) {
            LocalBroadcastManager.getInstance(this.mContext).unregisterReceiver(this.mLocalReceiver);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        LogUtils.print(TAG, " ---->>onStart() ");
        Intent intent = new Intent(this, (Class<?>) FmService.class);
        intent.setAction(FmService.FM_IN);
        if (startService(intent) == null) {
            LogUtils.print(TAG, "onStart, cannot start FM service");
            return;
        }
        this.mIsServiceStarted = true;
        this.mIsServiceBinder = bindService(new Intent(this, (Class<?>) FmService.class), this.mServiceConnection, 1);
        if (this.mIsServiceBinder) {
            return;
        }
        LogUtils.print(TAG, "onStart, cannot bind FM service");
        finish();
    }

    @Override // com.qf.skin.manager.base.SkinFragmentActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        LogUtils.print(TAG, " ---->>onResume() ");
        this.mIsActivityForeground = true;
        updateRadioArea();
        this.mRadioStatusView.updateRdsUIStatus();
        if (this.mService == null) {
            LogUtils.print(TAG, "onResume, mService is null");
            return;
        }
        requestAudioFocus();
        this.mService.setFmMainActivityForeground(this.mIsActivityForeground);
        SystemProperties.set("persist.sys.qf.last_audio_src", getPackageName());
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        LogUtils.print(TAG, " ---->>onPause() ");
        this.mIsActivityForeground = false;
        sendFmInfo();
        FmService fmService = this.mService;
        if (fmService != null) {
            fmService.setFmMainActivityForeground(this.mIsActivityForeground);
        }
        super.onPause();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        LogUtils.print(TAG, " ---->>onStop() ");
        if (this.mIsServiceBinder) {
            unbindService(this.mServiceConnection);
            this.mIsServiceBinder = false;
        }
        super.onStop();
    }

    @Override // com.qf.skin.manager.base.SkinFragmentActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        LogUtils.print(TAG, "start");
        SystemProperties.set("sys.qf.radio.status", "false");
        String str = SystemProperties.get("persist.sys.qf.last_audio_src", "nothing");
        LogUtils.print(TAG, "currentAudioSource: " + str);
        if (str.equals(getPackageName()) && SystemProperties.getBoolean("sys.qf.is.acc.on", true)) {
            SystemProperties.set("persist.sys.qf.last_audio_src", "nothing");
        }
        stopScan();
        this.mHandler.removeCallbacksAndMessages(null);
        FmService fmService = this.mService;
        if (fmService != null) {
            fmService.unregisterFmRadioListener(this.mFmRadioListener);
        }
        this.mFmRadioListener = null;
        uninitUtilEventManager();
        powerDownFm();
        exitService();
        unregisterReceiver();
        super.onDestroy();
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.mGVRdsPty.getVisibility() == 0) {
            this.mGVRdsPty.setVisibility(8);
        } else if (Build.VERSION.SDK_INT >= 31) {
            finish();
        } else {
            super.onBackPressed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRdsPtyItemClick(int i) {
        this.mGVRdsPty.setVisibility(8);
        if (i == 0) {
            FmUtils.setPTYEnable(false);
        } else {
            FmUtils.setPTYEnable(true);
        }
        this.mTunerManagerForExt.setRdsPtyType(i);
    }

    public int getRdsPtyType() {
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            return tunerManagerForExt.getRdsPtyType();
        }
        return 0;
    }

    public int getRdsTASwitch() {
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            return tunerManagerForExt.getRdsTASwitch();
        }
        return 0;
    }

    public void setRdsTASwitch() {
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.setRdsTASwitch();
        }
    }

    public int getRdsAFSwitch() {
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            return tunerManagerForExt.getRdsAFSwitch();
        }
        return 0;
    }

    public void setRdsAFSwitch() {
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.setRdsAFSwitch();
        }
    }

    public boolean isSearching() {
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        return tunerManagerForExt != null && tunerManagerForExt.isScanning();
    }

    public boolean stopScan() {
        if (!isSearching()) {
            return false;
        }
        this.mService.stopScan();
        return true;
    }

    public boolean restorePowerUp() {
        if (!isInMultiWindowMode() || this.mService.getPowerStatus() != FmService.POWER_DOWN) {
            return false;
        }
        LogUtils.print(TAG, "restorePowerUp - start");
        powerUpFm();
        return true;
    }

    public void onStation(String str) {
        LogUtils.print(TAG, "station: " + str);
        if (TextUtils.isEmpty(str) || stopScan()) {
            return;
        }
        requestAudioFocus();
        float f = Float.parseFloat(str);
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        if (tunerManagerForExt != null) {
            tunerManagerForExt.onTune(f);
        }
    }

    public void onNextOrPreStation(boolean z) {
        if (stopScan()) {
            return;
        }
        requestAudioFocus();
        LogUtils.print(TAG, "isNextStation: " + z);
        if (z) {
            this.mTunerManagerForExt.onNext();
        } else {
            this.mTunerManagerForExt.onPre();
        }
    }

    public void onSeekStation(int i, boolean z) {
        if (restorePowerUp() || stopScan()) {
            return;
        }
        if (this.mService == null) {
            LogUtils.print(TAG, "onSeekStation, mService is null");
        } else {
            LogUtils.print(TAG, "onSeekStation - start");
            this.mService.seekStationAsync(FmUtils.computeFrequency(this.mContext, i), z);
        }
    }

    public void onFine(boolean z) {
        if (restorePowerUp() || onOperationDelay(10)) {
            return;
        }
        requestAudioFocus();
        this.mTunerManagerForExt.onFine(z);
    }

    public void onBand() {
        if (stopScan() || restorePowerUp() || onOperationDelay(500)) {
            return;
        }
        requestAudioFocus();
        LogUtils.print(TAG, "onBand - old band: " + this.mBand);
        int i = this.mBand;
        if (i >= 0 && i < 4) {
            this.mBand = i + 1;
        } else {
            this.mBand = 0;
        }
        LogUtils.print(TAG, "onBand - new band: " + this.mBand);
        setBand(this.mBand);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onBandExt(int i) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - mLastButtonEventTime < 500) {
            return;
        }
        mLastButtonEventTime = jElapsedRealtime;
        LogUtils.print(TAG, "onBandExt - band: " + i);
        setBand(i);
    }

    public void onAuto() {
        LogUtils.print(TAG, "onAuto - mService: " + this.mService + " - mBand: " + this.mBand + " - mRadioArea: " + this.mRadioArea);
        if (restorePowerUp()) {
            return;
        }
        requestAudioFocus();
        if (this.mService != null) {
            cleanAllPageButtonHighlight();
            this.mService.startScanAsync();
        }
    }

    public void onLoc() {
        if (restorePowerUp()) {
            return;
        }
        requestAudioFocus();
        TunerManagerForExt tunerManagerForExt = this.mTunerManagerForExt;
        tunerManagerForExt.onLoc(tunerManagerForExt.getLocFlag());
    }

    public void onEQ() {
        if (restorePowerUp()) {
            return;
        }
        requestAudioFocus();
        try {
            Intent intent = new Intent("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.LAUNCHER");
            intent.setComponent(new ComponentName("com.qf.soundeffect", "com.qf.soundeffect.SoundActivity"));
            intent.addFlags(268435456);
            startActivity(intent);
        } catch (Exception unused) {
        }
    }

    private boolean onOperationDelay(int i) {
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        if (jElapsedRealtime - mLastButtonEventTime < i) {
            return true;
        }
        mLastButtonEventTime = jElapsedRealtime;
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshStationUI(int i) {
        updateStationValue(false, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendFmInfo() {
        String stationName = AllStationInfoUtil.getStationName(this.mContext, this.mCurrentStation);
        LogUtils.print(TAG, "sendFmInfo - mCurrentStation " + this.mCurrentStation + " - mBand: " + this.mBand + " - stationName: " + stationName);
        Intent intent = new Intent("com.qf.radio.update_action");
        intent.putExtra("com.qf.radio.update_action_key", FmUtils.formatStation(this.mContext, this.mCurrentStation));
        intent.putExtra("com.qf.radio.update_action_freq_key", this.mCurrentStation);
        intent.putExtra("com.qf.radio.update_action_band_key", this.mBand);
        intent.putExtra("com.qf.radio.update_action_preset_key", this.mPresetIndex);
        intent.putExtra("com.qf.radio.update_action_searching_key", isSearching());
        intent.putExtra("com.qf.radio.update_action_name_key", stationName);
        try {
            UserHandle userAll = (UserHandle) UserHandle.class.getField("ALL").get(null);
            sendBroadcastAsUser(intent, userAll);
        } catch (Exception e) {
            sendBroadcast(intent);
        }
    }

    public void requestAudioFocus() {
        if (this.mService == null || QFApi.isBTPhoneStartup()) {
            return;
        }
        this.mService.requestAudioFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void powerUpFm() {
        LogUtils.print(TAG, "---->>powerUpFm() - powerStatus: " + this.mService.getPowerStatus());
        if (this.mService.getPowerStatus() != FmService.POWER_UP) {
            this.mService.powerUpAsync(FmUtils.computeFrequency(this.mContext, this.mCurrentStation));
        }
    }

    private void powerDownFm() {
        LogUtils.print(TAG, "---->>powerDownFm() ");
        FmService fmService = this.mService;
        if (fmService != null) {
            fmService.powerDownAsync();
        }
    }

    public void tuneStation(int i) {
        tuneStation(i, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void tuneStation(int i, boolean z) {
        LogUtils.print(TAG, "tuneStation, station: " + i + " needNotifyInfo: " + z);
        FmService fmService = this.mService;
        if (fmService == null) {
            LogUtils.print(TAG, "tuneStation, mService is null");
        } else {
            fmService.tuneStationAsync(FmUtils.computeFrequency(this.mContext, i), z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showToast(CharSequence charSequence) {
        if (this.mToast == null) {
            this.mToast = Toast.makeText(this.mContext, charSequence, 0);
        }
        this.mToast.setText(charSequence);
        this.mToast.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exitService() {
        LogUtils.print(TAG, "--->>exitService() mIsServiceStarted: " + this.mIsServiceStarted);
        if (this.mIsServiceBinder) {
            unbindService(this.mServiceConnection);
            this.mIsServiceBinder = false;
        }
        if (this.mIsServiceStarted) {
            Intent intent = new Intent(this, (Class<?>) FmService.class);
            intent.setAction(FmService.FM_EXIT);
            startService(intent);
            this.mIsServiceStarted = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCurrentStation() {
        int frequency = this.mTunerManagerForExt.getFrequency();
        LogUtils.print(TAG, "mCurrentStation: " + this.mCurrentStation + " - freq: " + frequency);
        if (!FmUtils.isValidStation(this.mContext, frequency) || this.mCurrentStation == frequency) {
            return;
        }
        this.mCurrentStation = frequency;
        FmStation.setCurrentStation(this.mContext, this.mCurrentStation);
        refreshStationUI(this.mCurrentStation);
    }

    public void updateStationValue(boolean z, int i) {
        initFreq();
        this.mRadioStatusView.updateRdsUIStatus();
        this.mRadioFreqInfoView.updateFreqValue(i);
        this.mRadioFreqInfoView.updateFreqBand();
        this.mRadioFreqInfoView.updateFreqUnit();
        this.mRadioFreqSliderView.setSlider();
        this.mRadioFreqSliderView.setFreqTitle();
    }

    public void updatePresetList() {
        LogUtils.print(TAG, "start - isSearching: " + isSearching() + " - mBand: " + this.mBand);
        int[] presetList = this.mTunerManagerForExt.getPresetList();
        if (presetList == null || presetList.length != 6) {
            return;
        }
        for (int i = 0; i < 6; i++) {
            int i2 = presetList[i];
            this.mRadioPresetListView.setFreq(i, i2, FmUtils.isFMBand(this.mBand) ? FM_UNIT : AM_UNIT);
            if (i2 != 0) {
                updateStationList(i, i2, false);
            }
        }
        if (this.mTunerManagerForExt.getPresetIndex() == 0) {
            this.mRadioPresetListView.clearButtonBackground();
        } else {
            this.mRadioPresetListView.setButtonBackground(this.mTunerManagerForExt.getPresetIndex() - 1);
        }
    }

    public void onUpdateStationName(int i, String str) {
        int[] presetList = this.mTunerManagerForExt.getPresetList();
        if (presetList == null || presetList.length != 6) {
            return;
        }
        for (int i2 = 0; i2 < 6; i2++) {
            if (i == presetList[i2]) {
                this.mRadioPresetListView.setStationName(i2, str);
                sendFmInfo();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAutoFinished() {
        FmFreqInfo[] fmFreqInfoArr;
        LogUtils.print(TAG, "start");
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this))) {
            FmStation.cleanSearchedStations(this.mContext, 0);
        } else {
            FmStation.cleanSearchedStations(this.mContext, 1);
        }
        if (FmUtils.isFMBand(this.mBand)) {
            fmFreqInfoArr = (FmFreqInfo[]) Arrays.copyOf(this.mFMStationList, 18);
        } else {
            fmFreqInfoArr = (FmFreqInfo[]) Arrays.copyOf(this.mAMStationList, 12);
        }
        StringBuilder sb = new StringBuilder();
        for (FmFreqInfo fmFreqInfo : fmFreqInfoArr) {
            sb.append(fmFreqInfo.toString());
            sb.append(" -- ");
        }
        LogUtils.print(TAG, sb.toString());
        ContentValues[] contentValuesArr = new ContentValues[fmFreqInfoArr.length];
        int length = fmFreqInfoArr.length;
        int i = 0;
        int i2 = 0;
        boolean z = false;
        while (i < length) {
            FmFreqInfo fmFreqInfo2 = fmFreqInfoArr[i];
            ContentValues contentValues = new ContentValues(4);
            contentValues.put(FmStation.Station.INDEX, Integer.valueOf(fmFreqInfo2.getFreqIndex()));
            contentValues.put(FmStation.Station.FREQUENCY, Integer.valueOf(fmFreqInfo2.getFreq()));
            contentValues.put(FmStation.Station.STATION_NAME, "");
            contentValues.put(FmStation.Station.RADIO_BAND, Integer.valueOf(fmFreqInfo2.getBand()));
            int i3 = i2 + 1;
            contentValuesArr[i2] = contentValues;
            if (!z && fmFreqInfo2.getFreq() != 0) {
                z = true;
            }
            i++;
            i2 = i3;
        }
        this.mContext.getContentResolver().bulkInsert(FmStation.Station.CONTENT_URI, contentValuesArr);
        LogUtils.print(TAG, "hasValidFreq: " + z);
        if (z && QFApi.isCurrentMute()) {
            QFApi.setVolumeStateMute(false);
        }
    }

    public void updateRdsPsPresetList() {
        String[] rdsPsPresetList = this.mTunerManagerForExt.getRdsPsPresetList();
        if (rdsPsPresetList == null || rdsPsPresetList.length != 6) {
            return;
        }
        for (int i = 0; i < 6; i++) {
            this.mRadioPresetListView.setFreq(i, rdsPsPresetList[i]);
        }
        if (this.mTunerManagerForExt.getPresetIndex() == 0) {
            this.mRadioPresetListView.clearButtonBackground();
        } else {
            this.mRadioPresetListView.setButtonBackground(this.mTunerManagerForExt.getPresetIndex() - 1);
        }
    }

    public void setButtonHighLight() {
        clearButtonBackground();
        int[] presetList = this.mTunerManagerForExt.getPresetList();
        boolean z = false;
        if (presetList != null && presetList.length == 6) {
            int i = 0;
            while (true) {
                if (i >= 6) {
                    break;
                }
                if (this.mCurrentStation == presetList[i]) {
                    this.mRadioPresetListView.setButtonBackground(i % 6);
                    z = true;
                    break;
                }
                i++;
            }
        }
        LogUtils.print(TAG, "setButtonHighLight - freqExist: " + z + " - mBand: " + this.mBand + " - mCurrentStation: " + this.mCurrentStation);
    }

    private void clearButtonText() {
        RadioPresetListView radioPresetListView = this.mRadioPresetListView;
        if (radioPresetListView != null) {
            radioPresetListView.clearButtonBackground();
            for (int i = 0; i < 6; i++) {
                this.mRadioPresetListView.setFreq(i, 0, "");
            }
        }
    }

    private void cleanAllPageButtonHighlight() {
        if (FmUtils.isFMBand(FmStation.getCurrentBand(this))) {
            LogUtils.print(TAG, "cleanAllPageButtonHighlight - mBand: " + this.mBand);
            if (this.mBand == 0) {
                this.mBandInfoMap.remove(0);
                for (int i = 0; i < 6; i++) {
                    FmFreqInfo fmFreqInfo = new FmFreqInfo();
                    fmFreqInfo.setBand(0);
                    this.mFMStationList[i] = fmFreqInfo;
                }
            } else {
                this.mBandInfoMap.remove(1);
                this.mBandInfoMap.remove(2);
                for (int i2 = 6; i2 < 18; i2++) {
                    FmFreqInfo fmFreqInfo2 = new FmFreqInfo();
                    fmFreqInfo2.setBand(0);
                    this.mFMStationList[i2] = fmFreqInfo2;
                }
            }
            FmStation.cleanSearchedStations(this.mContext, 0);
        } else {
            for (int i3 = 3; i3 <= 4; i3++) {
                this.mBandInfoMap.remove(Integer.valueOf(i3));
            }
            resetStationList(false);
            FmStation.cleanSearchedStations(this.mContext, 1);
        }
        clearButtonText();
    }

    private void clearButtonBackground() {
        RadioPresetListView radioPresetListView = this.mRadioPresetListView;
        if (radioPresetListView != null) {
            radioPresetListView.clearButtonBackground();
        }
    }
}

