package com.android.fmradio.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemProperties;
import android.preference.PreferenceManager;
import android.qf.os.QFApi;
import android.text.TextUtils;
import android.util.Log;
import com.android.fmradio.FmConstants;
import com.android.fmradio.database.FmStation;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class FmUtils {
    public static final int CONVERT_RATE = 100;
    private static final String FM_IS_SPEAKER_MODE = "fm_is_speaker_mode";
    private static final String TAG = FmUtils.class.getSimpleName();
    private static boolean mPTYEnable = false;

    public static boolean isFMBand(int i) {
        return i >= 0 && i <= 2;
    }

    public static boolean isRDSEnable() {
        return SystemProperties.getBoolean("persist.sys.qf.rds_switch", false);
    }

    public static boolean isPTYEnable() {
        return mPTYEnable;
    }

    public static void setPTYEnable(boolean z) {
        mPTYEnable = z;
    }

    public static boolean isValidStation(Context context, int i) {
        int radioAreaAMMinFreq;
        int radioAreaAMMaxFreq;
        int radioAreaAMStep;
        int radioArea = getRadioArea();
        int currentBand = FmStation.getCurrentBand(context);
        Log.d(TAG, "isValidStation - station: " + i + " - radioArea: " + radioArea + " - band: " + currentBand);
        if (isFMBand(currentBand)) {
            radioAreaAMMinFreq = getRadioAreaFMMinFreq(radioArea, currentBand);
            radioAreaAMMaxFreq = getRadioAreaFMMaxFreq(radioArea, currentBand);
            radioAreaAMStep = getRadioAreaFMStep(radioArea, currentBand);
        } else {
            radioAreaAMMinFreq = getRadioAreaAMMinFreq(radioArea);
            radioAreaAMMaxFreq = getRadioAreaAMMaxFreq(radioArea);
            radioAreaAMStep = getRadioAreaAMStep(radioArea);
        }
        Log.d("FmUtils", "isValidStation - minFreq: " + radioAreaAMMinFreq + "- maxFreq: " + radioAreaAMMaxFreq + " - step: " + radioAreaAMStep);
        boolean z = i >= radioAreaAMMinFreq && i <= radioAreaAMMaxFreq;
        boolean z2 = (!z || (i - radioAreaAMMinFreq) % radioAreaAMStep == 0) ? z : false;
        Log.d("FmUtils", "isValidStation - isValid: " + z2);
        return z2;
    }

    public static boolean isValidStation(int i, int i2) {
        int radioAreaAMMinFreq;
        int radioAreaAMMaxFreq;
        int radioAreaAMStep;
        int radioArea = getRadioArea();
        Log.d("FmUtils", "isValidStation - station: " + i + " - radioArea: " + radioArea + " - band: " + i2);
        if (isFMBand(i2)) {
            radioAreaAMMinFreq = getRadioAreaFMMinFreq(radioArea, i2);
            radioAreaAMMaxFreq = getRadioAreaFMMaxFreq(radioArea, i2);
            radioAreaAMStep = getRadioAreaFMStep(radioArea, i2);
        } else {
            radioAreaAMMinFreq = getRadioAreaAMMinFreq(radioArea);
            radioAreaAMMaxFreq = getRadioAreaAMMaxFreq(radioArea);
            radioAreaAMStep = getRadioAreaAMStep(radioArea);
        }
        Log.d("FmUtils", "isValidStation - minFreq: " + radioAreaAMMinFreq + "- maxFreq: " + radioAreaAMMaxFreq + " - step: " + radioAreaAMStep);
        boolean z = i >= radioAreaAMMinFreq && i <= radioAreaAMMaxFreq;
        boolean z2 = (!z || (i - radioAreaAMMinFreq) % radioAreaAMStep == 0) ? z : false;
        Log.d("FmUtils", "isValidStation - isValid: " + z2);
        return z2;
    }

    public static int computeIncreaseStation(Context context, int i) {
        int radioAreaAMMinFreq;
        int radioAreaAMMaxFreq;
        int radioAreaAMStep;
        int radioArea = getRadioArea();
        int currentBand = FmStation.getCurrentBand(context);
        LogUtils.print(TAG, "radioArea: " + radioArea + " - band: " + currentBand);
        if (isFMBand(currentBand)) {
            radioAreaAMMinFreq = getRadioAreaFMMinFreq(radioArea, currentBand);
            radioAreaAMMaxFreq = getRadioAreaFMMaxFreq(radioArea, currentBand);
            radioAreaAMStep = getRadioAreaFMStep(radioArea, currentBand);
        } else {
            radioAreaAMMinFreq = getRadioAreaAMMinFreq(radioArea);
            radioAreaAMMaxFreq = getRadioAreaAMMaxFreq(radioArea);
            radioAreaAMStep = getRadioAreaAMStep(radioArea);
        }
        int i2 = radioAreaAMStep + i;
        return i2 > radioAreaAMMaxFreq ? radioAreaAMMinFreq : i2;
    }

    public static int computeDecreaseStation(Context context, int i) {
        int radioAreaAMMinFreq;
        int radioAreaAMMaxFreq;
        int radioAreaAMStep;
        int radioArea = getRadioArea();
        int currentBand = FmStation.getCurrentBand(context);
        LogUtils.print(TAG, "radioArea: " + radioArea + " - band: " + currentBand);
        if (isFMBand(currentBand)) {
            radioAreaAMMinFreq = getRadioAreaFMMinFreq(radioArea, currentBand);
            radioAreaAMMaxFreq = getRadioAreaFMMaxFreq(radioArea, currentBand);
            radioAreaAMStep = getRadioAreaFMStep(radioArea, currentBand);
        } else {
            radioAreaAMMinFreq = getRadioAreaAMMinFreq(radioArea);
            radioAreaAMMaxFreq = getRadioAreaAMMaxFreq(radioArea);
            radioAreaAMStep = getRadioAreaAMStep(radioArea);
        }
        int i2 = i - radioAreaAMStep;
        return i2 < radioAreaAMMinFreq ? radioAreaAMMaxFreq : i2;
    }

    public static int computeStation(Context context, float f) {
        int currentBand = FmStation.getCurrentBand(context);
        LogUtils.print(TAG, "frequency: " + f + " - band: " + currentBand);
        return isFMBand(currentBand) ? (int) (f * 100.0f) : (int) f;
    }

    public static float computeFrequency(Context context, int i) {
        int currentBand = FmStation.getCurrentBand(context);
        LogUtils.print(TAG, "station: " + i + " - band: " + currentBand);
        return isFMBand(currentBand) ? i / 100.0f : i;
    }

    public static String formatStation(Context context, int i) {
        int currentBand = FmStation.getCurrentBand(context);
        LogUtils.print(TAG, "station: " + i + " - band: " + currentBand);
        if (isFMBand(currentBand)) {
            float f = i / 100.0f;
            getRadioArea();
            DecimalFormat decimalFormat = new DecimalFormat("0.00");
            decimalFormat.setDecimalFormatSymbols(new DecimalFormatSymbols(Locale.US));
            return decimalFormat.format(f);
        }
        return String.valueOf(i);
    }

    public static boolean getIsSpeakerModeOnFocusLost(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getBoolean(FM_IS_SPEAKER_MODE, false);
    }

    public static void setIsSpeakerModeOnFocusLost(Context context, boolean z) {
        SharedPreferences.Editor editorEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        editorEdit.putBoolean(FM_IS_SPEAKER_MODE, z);
        editorEdit.commit();
    }

    public static int getRadioArea() {
        return SystemProperties.getInt(FmConstants.PERSYS_RADIO_AREA, 4);
    }

    public static int getRadioAreaFMMinFreq(int i, int i2) {
        if (i == 3 && (i2 == 1 || i2 == 2)) {
            return 8750;
        }
        return FmConstants.RADIO_AREA_FM_MIN_FREQ[i];
    }

    public static int getRadioAreaFMMaxFreq(int i, int i2) {
        if (i == 3 && (i2 == 1 || i2 == 2)) {
            return 10800;
        }
        return FmConstants.RADIO_AREA_FM_MAX_FREQ[i];
    }

    public static int getRadioAreaFMStep(int i, int i2) {
        if (i == 3 && (i2 == 1 || i2 == 2)) {
            return 5;
        }
        return FmConstants.RADIO_AREA_FM_STEP[i];
    }

    public static int getRadioAreaAMMinFreq(int i) {
        return FmConstants.RADIO_AREA_AM_MIN_FREQ[i];
    }

    public static int getRadioAreaAMMaxFreq(int i) {
        return FmConstants.RADIO_AREA_AM_MAX_FREQ[i];
    }

    public static int getRadioAreaAMStep(int i) {
        return FmConstants.RADIO_AREA_AM_STEP[i];
    }

    public static int bytes2Int(byte[] bArr) {
        int i = 0;
        for (int length = bArr.length - 1; length >= 0; length--) {
            i = (i << 8) | (bArr[length] & 255);
        }
        return i;
    }

    public static String byteToHexString(byte b) {
        return Integer.toHexString(b & 255);
    }

    public static String ByteToString(byte[] bArr) {
        if (bArr == null) {
            return "null";
        }
        String str = "";
        for (byte b : bArr) {
            String hexString = Integer.toHexString(b & 255);
            if (1 == hexString.length()) {
                hexString = "0" + hexString;
            }
            str = str + hexString + " ";
        }
        return str;
    }

    public static byte[] int2Bytes(int i, int i2) {
        byte[] bArr = new byte[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            bArr[i3] = (byte) ((i >> (i3 * 8)) & 255);
        }
        return bArr;
    }

    public static boolean isClientProduct(String str) {
        return QFApi.isClientProduct(str);
    }

    public static int getAppBgStyle() {
        return QFApi.isClientProduct("lixinhang2") ? 2 : 1;
    }

    public static boolean isLongProduct() {
        String productName = QFApi.getProductName();
        if (TextUtils.isEmpty(productName) || productName.equals("jitu2_1600x720")) {
            return false;
        }
        return productName.contains("1600x720") || productName.contains("1920x720") || productName.contains("alphard_1920x1080");
    }

    public static int getStatusBarHeight(Context context) {
        int statusBarHeight = QFApi.getStatusBarHeight();
        Log.i(TAG, "getStatusBarHeight - statusHeight: " + statusBarHeight);
        return statusBarHeight;
    }

    public static int getNavigationBarHeight(Context context) {
        int navigationBarHeight = QFApi.getNavigationBarHeight();
        if ((QFApi.getProjectType().equals("navi1") && QFApi.getCustomPlatform().equals("6125")) || QFApi.getProjectType().equals("navi2")) {
            int i = SystemProperties.getInt("persist.sys.navigation_bar_height", 0);
            Log.i(TAG, "getNavigationBarHeight - customNaviBarHeight: " + i);
            if (i != 0) {
                navigationBarHeight = i;
            }
        }
        Log.i(TAG, "getNavigationBarHeight - navigationBarHeight: " + navigationBarHeight);
        return navigationBarHeight;
    }

    public static void onTest(Context context, boolean z) {
        Intent intent = new Intent();
        intent.setClassName("com.qf.test", "com.qf.test.FactoryTestMainActivity");
        intent.putExtra("hide_ddr", z);
        intent.setFlags(268435456);
        context.startActivity(intent);
    }

    public static int getRadioType() {
        String str = SystemProperties.get("persist.sys.qf.mcu.version");
        Log.i(TAG, "getRadioType - mcuVersion: " + str);
        String[] strArrSplit = str.split("\\.");
        int iCharAt = 1;
        if (strArrSplit != null) {
            String str2 = strArrSplit[strArrSplit.length - 1];
            Log.i(TAG, "getRadioType - typeStr: " + str2);
            if (str2 != null && str2.length() >= 6) {
                String strValueOf = String.valueOf(str2.charAt(2));
                if (!TextUtils.isEmpty(strValueOf) && strValueOf.length() == 1) {
                    if (Character.isDigit(strValueOf.charAt(0))) {
                        iCharAt = Integer.parseInt(strValueOf);
                    } else {
                        iCharAt = (strValueOf.charAt(0) + '\n') - 97;
                    }
                }
            }
        }
        Log.i(TAG, "getRadioType - radioType: " + iCharAt);
        return iCharAt;
    }
}
