package com.android.fmradio.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.android.fmradio.FmConstants;

/* JADX INFO: loaded from: classes.dex */
public class RdsPsInfoUtil {
    private static final String TAG = RdsPsInfoUtil.class.getSimpleName();

    private static SharedPreferences getSharedPreferences(Context context) {
        return context.getSharedPreferences(FmConstants.RDS_PS_INFO_DATA, 0);
    }

    public static void setRdsPsInfoData(Context context, String str, String str2) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(str, str2).commit();
        }
    }

    public static String getRdsPsInfoData(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        return (sharedPreferences != null && sharedPreferences.contains(str)) ? sharedPreferences.getString(str, "") : "";
    }

    public static boolean rdsPsExist(Context context, int i) {
        return rdsPsExistExt(context, i);
    }

    public static void clearRdsPsInfoData(Context context) {
        setRdsPsInfoData(context, FmConstants.RDS_PS_INFO_KEY, "");
    }

    public static void updateRdsPsInfoData(Context context, String str, int i, String str2) {
        String rdsPsInfoData = getRdsPsInfoData(context, str);
        LogUtils.print(TAG, "rdsPsInfo: " + rdsPsInfoData);
        if (!TextUtils.isEmpty(rdsPsInfoData)) {
            StringBuilder sb = new StringBuilder();
            String[] strArrSplit = rdsPsInfoData.split("#");
            int length = strArrSplit.length;
            boolean z = false;
            for (int i2 = 0; i2 < length; i2++) {
                String[] strArrSplit2 = strArrSplit[i2].split(",");
                if (strArrSplit2.length == 2) {
                    if (Integer.valueOf(strArrSplit2[0]).intValue() == i) {
                        strArrSplit2[1] = str2;
                        z = true;
                    }
                    sb.append(strArrSplit2[0]);
                    sb.append(",");
                    sb.append(strArrSplit2[1]);
                    sb.append(",");
                    if (i2 != length - 1) {
                        sb.append("#");
                    }
                }
            }
            LogUtils.print(TAG, "1 - rdsPsInfoList: " + sb.toString());
            if (!z) {
                sb.append("#");
                sb.append(i);
                sb.append(",");
                sb.append(str2);
            }
            LogUtils.print(TAG, "2 - rdsPsInfoList: " + sb.toString());
            setRdsPsInfoData(context, str, sb.toString());
            return;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(i);
        sb2.append(",");
        sb2.append(str2);
        LogUtils.print(TAG, "3 - rdsPsInfoList: " + sb2.toString());
        setRdsPsInfoData(context, str, sb2.toString());
    }

    private static SharedPreferences getRdsPsEditSharedPreferences(Context context) {
        return context.getSharedPreferences(FmConstants.RDS_PS_EDIT_DATA, 0);
    }

    public static void setRdsPsEditData(Context context, String str, String str2) {
        SharedPreferences rdsPsEditSharedPreferences = getRdsPsEditSharedPreferences(context);
        if (rdsPsEditSharedPreferences != null) {
            rdsPsEditSharedPreferences.edit().putString(str, str2).commit();
        }
    }

    public static String getRdsPsEditData(Context context, String str) {
        SharedPreferences rdsPsEditSharedPreferences = getRdsPsEditSharedPreferences(context);
        return (rdsPsEditSharedPreferences != null && rdsPsEditSharedPreferences.contains(str)) ? rdsPsEditSharedPreferences.getString(str, "") : "";
    }

    public static boolean rdsPsExistExt(Context context, int i) {
        String rdsPsEditData = getRdsPsEditData(context, FmConstants.RDS_PS_EDIT_KEY);
        LogUtils.print(TAG, "freq: " + i + " - " + rdsPsEditData);
        if (!TextUtils.isEmpty(rdsPsEditData)) {
            for (String str : rdsPsEditData.split("#")) {
                if (Integer.parseInt(str.split(",")[0]) == i) {
                    LogUtils.print(TAG, "rdsPsExist return true");
                    return true;
                }
            }
        }
        LogUtils.print(TAG, "rdsPsExist return false");
        return false;
    }

    public static String getRdsPsName(Context context, int i) {
        String rdsPsEditData = getRdsPsEditData(context, FmConstants.RDS_PS_EDIT_KEY);
        LogUtils.print(TAG, "freq: " + i + " - " + rdsPsEditData);
        if (TextUtils.isEmpty(rdsPsEditData)) {
            return "";
        }
        String str = "";
        for (String str2 : rdsPsEditData.split("#")) {
            String[] strArrSplit = str2.split(",");
            if (Integer.parseInt(strArrSplit[0]) == i) {
                str = strArrSplit[1];
            }
        }
        return str;
    }
}
