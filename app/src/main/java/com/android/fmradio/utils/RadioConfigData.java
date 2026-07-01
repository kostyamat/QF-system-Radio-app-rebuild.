package com.android.fmradio.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.android.fmradio.FmConstants;

/* JADX INFO: loaded from: classes.dex */
public class RadioConfigData {
    public static void setFMChannel(Context context, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(FmConstants.RADIO_FM_CHANNEL, i).commit();
        }
    }

    public static int getFMChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences == null) {
            return 875;
        }
        return sharedPreferences.getInt(FmConstants.RADIO_FM_CHANNEL, 875);
    }

    public static void setAMChannel(Context context, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(FmConstants.RADIO_AM_CHANNEL, i).commit();
        }
    }

    public static int getAMChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences == null) {
            return 531;
        }
        return sharedPreferences.getInt(FmConstants.RADIO_AM_CHANNEL, 531);
    }

    public static void setChannel(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(FmConstants.RADIO_CHANNEL, str).commit();
        }
    }

    public static String getChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        return sharedPreferences == null ? "" : sharedPreferences.getString(FmConstants.RADIO_CHANNEL, "");
    }

    public static void setSaveFMChannel(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(FmConstants.RADIO_SAVE_FM_CHANNEL, str).commit();
        }
    }

    public static String getSaveFMChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        return sharedPreferences == null ? "" : sharedPreferences.getString(FmConstants.RADIO_SAVE_FM_CHANNEL, "");
    }

    public static void setSaveAMChannel(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(FmConstants.RADIO_SAVE_AM_CHANNEL, str).commit();
        }
    }

    public static String getSaveAMChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        return sharedPreferences == null ? "" : sharedPreferences.getString(FmConstants.RADIO_SAVE_AM_CHANNEL, "");
    }

    public static void setWhichSaveFMChannel(Context context, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(FmConstants.WHICH_SAVE_FM_CHANNEL, i).commit();
        }
    }

    public static int getWhichSaveFMChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences == null) {
            return -1;
        }
        return sharedPreferences.getInt(FmConstants.WHICH_SAVE_FM_CHANNEL, -1);
    }

    public static void setWhichSaveAMChannel(Context context, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(FmConstants.WHICH_SAVE_AM_CHANNEL, i).commit();
        }
    }

    public static int getWhichSaveAMChannel(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences == null) {
            return -1;
        }
        return sharedPreferences.getInt(FmConstants.WHICH_SAVE_AM_CHANNEL, -1);
    }

    public static void setFMBand(Context context, String str, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(str, i).commit();
        }
    }

    public static int getFMBand(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null && sharedPreferences.contains(str)) {
            return sharedPreferences.getInt(str, 0);
        }
        return -1;
    }

    public static void setFMBandPreset(Context context, String str, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(str, i).commit();
        }
    }

    public static int getFMBandPreset(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null && sharedPreferences.contains(str)) {
            return sharedPreferences.getInt(str, 0);
        }
        return 0;
    }

    public static void setFMBandFreq(Context context, String str, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(str, i).commit();
        }
    }

    public static int getFMBandFreq(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null && sharedPreferences.contains(str)) {
            return sharedPreferences.getInt(str, 0);
        }
        return 0;
    }

    public static void setRadioArea(Context context, String str, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt(str, i).commit();
        }
    }

    public static int getRadioArea(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null && sharedPreferences.contains(str)) {
            return sharedPreferences.getInt(str, 0);
        }
        return 0;
    }

    private static SharedPreferences getSharedPreferences(Context context) {
        if (context == null) {
            return null;
        }
        return context.getSharedPreferences(FmConstants.RADIO_CONFIG_DATA, 0);
    }

    public static int getSignal(Context context) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences == null) {
            return 0;
        }
        return sharedPreferences.getInt("signal", 0);
    }

    public static void setSignal(Context context, int i) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putInt("signal", i).commit();
        }
    }
}
