package com.android.fmradio.database;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.SystemProperties;
import android.preference.PreferenceManager;
import android.provider.BaseColumns;
import android.text.TextUtils;
import com.android.fmradio.utils.FmUtils;

/* JADX INFO: loaded from: classes.dex */
public class FmStation {
    public static final String AUTHORITY = "com.android.fmradio.ext";
    public static final String CURRENT_BAND = "current_band";
    public static final String CURRENT_LOC = "curent_loc";
    public static final String CURRENT_STATION = "curent_station";
    public static final String STATION = "station";
    private static final String TAG = FmStation.class.getSimpleName();
    public static final String[] COLUMNS = {"_id", Station.FREQUENCY, Station.IS_FAVORITE, Station.STATION_NAME, Station.PROGRAM_SERVICE, Station.RADIO_TEXT};

    public static final class Station implements BaseColumns {
        public static final Uri CONTENT_URI = Uri.parse("content://com.android.fmradio.ext/station");
        public static final String FREQUENCY = "frequency";
        public static final String INDEX = "preset";
        public static final String IS_FAVORITE = "is_favorite";
        public static final String PROGRAM_SERVICE = "program_service";
        public static final String RADIO_BAND = "radio_band";
        public static final String RADIO_TEXT = "radio_text";
        public static final String STATION_NAME = "station_name";
    }

    public static void insertStationToDb(Context context, int i, int i2, String str) {
        ContentValues contentValues = new ContentValues(3);
        contentValues.put(Station.FREQUENCY, Integer.valueOf(i2));
        contentValues.put(Station.STATION_NAME, str);
        contentValues.put(Station.RADIO_BAND, Integer.valueOf(i));
        context.getContentResolver().insert(Station.CONTENT_URI, contentValues);
    }

    public static void insertStationToDb(Context context, int i, String str, String str2, String str3) {
        ContentValues contentValues = new ContentValues(4);
        contentValues.put(Station.FREQUENCY, Integer.valueOf(i));
        contentValues.put(Station.STATION_NAME, str);
        contentValues.put(Station.PROGRAM_SERVICE, str2);
        contentValues.put(Station.RADIO_TEXT, str3);
        context.getContentResolver().insert(Station.CONTENT_URI, contentValues);
    }

    public static void insertStationToDb(Context context, ContentValues contentValues) {
        context.getContentResolver().insert(Station.CONTENT_URI, contentValues);
    }

    public static int updateStationToDb(Context context, int i, int i2, String str) {
        ContentValues contentValues = new ContentValues(2);
        contentValues.put(Station.STATION_NAME, str);
        contentValues.put(Station.RADIO_BAND, Integer.valueOf(i));
        return context.getContentResolver().update(Station.CONTENT_URI, contentValues, "frequency=?", new String[]{String.valueOf(i2)});
    }

    public static int updateStationToDb(Context context, int i, ContentValues contentValues) {
        return context.getContentResolver().update(Station.CONTENT_URI, contentValues, "frequency=?", new String[]{String.valueOf(i)});
    }

    public static int updateStationToDbForIndex(Context context, int i, ContentValues contentValues) {
        return context.getContentResolver().update(Station.CONTENT_URI, contentValues, "preset=?", new String[]{String.valueOf(i)});
    }

    public static void deleteStationInDb(Context context, int i) {
        context.getContentResolver().delete(Station.CONTENT_URI, "frequency=?", new String[]{String.valueOf(i)});
    }

    public static void deleteStationAccordingToIndex(Context context, int i) {
        context.getContentResolver().delete(Station.CONTENT_URI, "preset=?", new String[]{String.valueOf(i)});
    }

    public static boolean stationIndexExist(Context context, int i, int i2) {
        Cursor cursorQuery = null;
        try {
            ContentResolver contentResolver = context.getContentResolver();
            Uri uri = Station.CONTENT_URI;
            String strValueOf = String.valueOf(i);
            boolean z = false;
            cursorQuery = contentResolver.query(uri, null, "preset=? and radio_band=?", new String[]{strValueOf, String.valueOf(i2)}, null);
            if (cursorQuery != null) {
                if (cursorQuery.moveToFirst()) {
                    z = true;
                }
            }
            return z;
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        }
    }

    public static boolean isStationExist(Context context, int i) {
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(Station.CONTENT_URI, new String[]{Station.STATION_NAME}, "frequency=?", new String[]{String.valueOf(i)}, null);
            if (cursor != null && cursor.moveToFirst()) {
                return true;
            }
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public static Cursor queryStations(Context context, int i) {
        try {
            return context.getContentResolver().query(Station.CONTENT_URI, null, "radio_band=?", new String[]{String.valueOf(i)}, null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Cursor queryStationsForIndex(Context context, int i, int i2) {
        try {
            return context.getContentResolver().query(Station.CONTENT_URI, null, "preset=? and radio_band=?", new String[]{String.valueOf(i), String.valueOf(i2)}, null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Cursor queryAllStations(Context context) {
        try {
            return context.getContentResolver().query(Station.CONTENT_URI, null, null, null, null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getStationName(Context context, int i) {
        Cursor cursor = null;
        String string = null;
        try {
            cursor = context.getContentResolver().query(Station.CONTENT_URI, new String[]{Station.STATION_NAME, Station.PROGRAM_SERVICE}, "frequency=?", new String[]{String.valueOf(i)}, null);
            if (cursor != null && cursor.moveToFirst()) {
                string = cursor.getString(cursor.getColumnIndex(Station.STATION_NAME));
                if (TextUtils.isEmpty(string)) {
                    string = cursor.getString(cursor.getColumnIndex(Station.PROGRAM_SERVICE));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return string;
    }

    public static boolean isFavoriteStation(Context context, int i) {
        Cursor cursorQuery = null;
        try {
            boolean z = false;
            cursorQuery = context.getContentResolver().query(Station.CONTENT_URI, new String[]{Station.IS_FAVORITE}, "frequency=?", new String[]{String.valueOf(i)}, null);
            if (cursorQuery != null && cursorQuery.moveToFirst()) {
                if (cursorQuery.getInt(0) > 0) {
                    z = true;
                }
            }
            return z;
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        }
    }

    public static void addToFavorite(Context context, int i) {
        ContentValues contentValues = new ContentValues(1);
        contentValues.put(Station.IS_FAVORITE, (Boolean) true);
        context.getContentResolver().update(Station.CONTENT_URI, contentValues, "frequency=?", new String[]{String.valueOf(i)});
    }

    public static void removeFromFavorite(Context context, int i) {
        ContentValues contentValues = new ContentValues(1);
        contentValues.put(Station.IS_FAVORITE, (Boolean) false);
        contentValues.put(Station.STATION_NAME, "");
        context.getContentResolver().update(Station.CONTENT_URI, contentValues, "frequency=?", new String[]{String.valueOf(i)});
    }

    public static int getStationCount(Context context) {
        Cursor cursorQuery = null;
        try {
            cursorQuery = context.getContentResolver().query(Station.CONTENT_URI, new String[]{"_id"}, null, null, null);
            return cursorQuery != null ? cursorQuery.getCount() : 0;
        } finally {
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        }
    }

    public static void cleanSearchedStations(Context context, int i) {
        context.getContentResolver().delete(Station.CONTENT_URI, "radio_band=?", new String[]{String.valueOf(i)});
    }

    public static void cleanAllStations(Context context) {
        context.getContentResolver().delete(Station.CONTENT_URI, null, null);
    }

    public static int getCurrentStation(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getInt(CURRENT_STATION, FmUtils.getRadioAreaFMMinFreq(FmUtils.getRadioArea(), getCurrentBand(context)));
    }

    public static void setCurrentStation(Context context, int i) {
        SharedPreferences.Editor editorEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        editorEdit.putInt(CURRENT_STATION, i);
        editorEdit.apply();
    }

    public static int getCurrentBand(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getInt(CURRENT_BAND, 0);
    }

    public static void setCurrentBand(Context context, int i) {
        SystemProperties.set("persist.sys.qf.radio_band", String.valueOf(i));
        SharedPreferences.Editor editorEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        editorEdit.putInt(CURRENT_BAND, i);
        editorEdit.commit();
    }

    public static int getLoc(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context).getInt(CURRENT_LOC, 0);
    }

    public static void setLoc(Context context, int i) {
        SharedPreferences.Editor editorEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        editorEdit.putInt(CURRENT_LOC, i);
        editorEdit.commit();
    }
}
