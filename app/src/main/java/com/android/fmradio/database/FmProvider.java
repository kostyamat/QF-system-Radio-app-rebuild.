package com.android.fmradio.database;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteFullException;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.text.TextUtils;
import com.android.fmradio.database.FmStation;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class FmProvider extends ContentProvider {
    private static final String DATABASE_NAME = "FmRadio.db";
    private static final int DATABASE_VERSION = 1;
    private static final int STATION_FREQ = 1;
    private static final int STATION_FREQ_ID = 2;
    private static final String TABLE_NAME = "StationList";
    private static final String TAG = FmProvider.class.getSimpleName();
    private static final UriMatcher URI_MATCHER = new UriMatcher(-1);
    private SQLiteDatabase mSqlDb = null;
    private DatabaseHelper mDbHelper = null;

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        return null;
    }

    static {
        URI_MATCHER.addURI("com.android.fmradio.ext", FmStation.STATION, 1);
        URI_MATCHER.addURI("com.android.fmradio.ext", "station/#", 2);
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        DatabaseHelper(Context context) {
            super(context, FmProvider.DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 1);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase sQLiteDatabase) {
            LogUtils.print(FmProvider.TAG, "onCreate, create the database");
            sQLiteDatabase.execSQL("CREATE TABLE StationList(_id INTEGER PRIMARY KEY AUTOINCREMENT,preset INTEGER,frequency INTEGER,is_favorite INTEGER DEFAULT 0,station_name TEXT,program_service TEXT,radio_text TEXT,radio_band INTEGER);");
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
            LogUtils.print(FmProvider.TAG, "onUpgrade, upgrading database from version " + i + " to " + i2 + ", which will destroy all old data");
            sQLiteDatabase.execSQL("DROP TABLE IF EXISTS StationList");
            onCreate(sQLiteDatabase);
        }
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        String str2;
        try {
            this.mSqlDb = this.mDbHelper.getWritableDatabase();
            int iMatch = URI_MATCHER.match(uri);
            if (iMatch == 1) {
                int iDelete = this.mSqlDb.delete(TABLE_NAME, str, strArr);
                getContext().getContentResolver().notifyChange(uri, null);
                return iDelete;
            }
            if (iMatch == 2) {
                String str3 = uri.getPathSegments().get(1);
                SQLiteDatabase sQLiteDatabase = this.mSqlDb;
                StringBuilder sb = new StringBuilder();
                sb.append("_id=");
                sb.append(str3);
                if (TextUtils.isEmpty(str)) {
                    str2 = "";
                } else {
                    str2 = " AND (" + str + ")";
                }
                sb.append(str2);
                int iDelete2 = sQLiteDatabase.delete(TABLE_NAME, sb.toString(), strArr);
                getContext().getContentResolver().notifyChange(uri, null);
                return iDelete2;
            }
            LogUtils.print(TAG, "delete, unkown URI to delete: " + uri);
            return 0;
        } catch (SQLiteException unused) {
            return 0;
        }
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        try {
            this.mSqlDb = this.mDbHelper.getWritableDatabase();
            long jInsert = this.mSqlDb.insert(TABLE_NAME, null, new ContentValues(contentValues));
            if (jInsert <= 0) {
                LogUtils.print(TAG, "insert, failed to insert row into " + uri);
            }
            Uri uriBuild = ContentUris.appendId(FmStation.Station.CONTENT_URI.buildUpon(), jInsert).build();
            getContext().getContentResolver().notifyChange(uriBuild, null);
            return uriBuild;
        } catch (SQLiteException unused) {
            return null;
        }
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        this.mDbHelper = new DatabaseHelper(getContext());
        return this.mDbHelper != null;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        SQLiteQueryBuilder sQLiteQueryBuilder = new SQLiteQueryBuilder();
        try {
            SQLiteDatabase readableDatabase = this.mDbHelper.getReadableDatabase();
            sQLiteQueryBuilder.setTables(TABLE_NAME);
            if (2 == URI_MATCHER.match(uri)) {
                sQLiteQueryBuilder.appendWhere("_id = " + uri.getPathSegments().get(1));
            }
            Cursor cursorQuery = sQLiteQueryBuilder.query(readableDatabase, strArr, str, strArr2, null, null, str2);
            if (cursorQuery != null) {
                cursorQuery.setNotificationUri(getContext().getContentResolver(), uri);
            }
            return cursorQuery;
        } catch (SQLiteException unused) {
            return null;
        }
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        String str2;
        try {
            this.mSqlDb = this.mDbHelper.getWritableDatabase();
            int iMatch = URI_MATCHER.match(uri);
            if (iMatch == 1) {
                int iUpdate = this.mSqlDb.update(TABLE_NAME, contentValues, str, strArr);
                getContext().getContentResolver().notifyChange(uri, null);
                return iUpdate;
            }
            if (iMatch == 2) {
                String str3 = uri.getPathSegments().get(1);
                SQLiteDatabase sQLiteDatabase = this.mSqlDb;
                StringBuilder sb = new StringBuilder();
                sb.append("_id=");
                sb.append(str3);
                if (TextUtils.isEmpty(str)) {
                    str2 = "";
                } else {
                    str2 = " AND (" + str + ")";
                }
                sb.append(str2);
                int iUpdate2 = sQLiteDatabase.update(TABLE_NAME, contentValues, sb.toString(), strArr);
                getContext().getContentResolver().notifyChange(uri, null);
                return iUpdate2;
            }
            LogUtils.print(TAG, "update, unkown URI to update: " + uri);
            return 0;
        } catch (SQLiteException unused) {
            return 0;
        }
    }
}
