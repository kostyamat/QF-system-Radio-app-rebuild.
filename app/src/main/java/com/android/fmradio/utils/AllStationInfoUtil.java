package com.android.fmradio.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.android.fmradio.FmConstants;

/* JADX INFO: loaded from: classes.dex */
public class AllStationInfoUtil {
    private static final String TAG = AllStationInfoUtil.class.getSimpleName();

    private static SharedPreferences getSharedPreferences(Context context) {
        return context.getSharedPreferences(FmConstants.ALL_STATION_INFO_DATA, 0);
    }

    public static void setAllStationInfoData(Context context, String str, String str2) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        if (sharedPreferences != null) {
            sharedPreferences.edit().putString(str, str2).commit();
        }
    }

    public static String getAllStationInfoData(Context context, String str) {
        SharedPreferences sharedPreferences = getSharedPreferences(context);
        return (sharedPreferences != null && sharedPreferences.contains(str)) ? sharedPreferences.getString(str, "") : "";
    }

    public static String getStationName(Context context, int i) {
        String allStationInfoData = getAllStationInfoData(context, FmConstants.ALL_STATION_INFO_KEY);
        String str = "";
        if (!TextUtils.isEmpty(allStationInfoData)) {
            for (String str2 : allStationInfoData.split("#")) {
                String[] strArrSplit = str2.split(",");
                if (strArrSplit.length == 3 && Integer.valueOf(strArrSplit[1]).intValue() == i) {
                    str = strArrSplit[2];
                    LogUtils.print(TAG, "stationName: " + str);
                }
            }
        }
        return str;
    }

    public static void updateAllStationInfoData(Context context, String str, int i, String str2) {
        String allStationInfoData = getAllStationInfoData(context, str);
        LogUtils.print(TAG, "allStationInfo: " + allStationInfoData);
        if (!TextUtils.isEmpty(allStationInfoData)) {
            StringBuilder sb = new StringBuilder();
            String[] strArrSplit = allStationInfoData.split("#");
            int length = strArrSplit.length;
            boolean z = false;
            for (int i2 = 0; i2 < length; i2++) {
                String[] strArrSplit2 = strArrSplit[i2].split(",");
                if (strArrSplit2.length == 3) {
                    if (Integer.valueOf(strArrSplit2[1]).intValue() == i) {
                        strArrSplit2[2] = str2;
                        z = true;
                    }
                    sb.append(strArrSplit2[0]);
                    sb.append(",");
                    sb.append(strArrSplit2[1]);
                    sb.append(",");
                    sb.append(strArrSplit2[2]);
                    if (i2 != length - 1) {
                        sb.append("#");
                    }
                }
            }
            LogUtils.print(TAG, "1 - stationInfoList: " + sb.toString());
            if (!z) {
                sb.append("#");
                sb.append(0);
                sb.append(",");
                sb.append(i);
                sb.append(",");
                sb.append(str2);
            }
            LogUtils.print(TAG, "2 - stationInfoList: " + sb.toString());
            setAllStationInfoData(context, str, sb.toString());
            return;
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(0);
        sb2.append(",");
        sb2.append(i);
        sb2.append(",");
        sb2.append(str2);
        LogUtils.print(TAG, "3 - stationInfoList: " + sb2.toString());
        setAllStationInfoData(context, str, sb2.toString());
    }
}
