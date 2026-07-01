package com.android.fmradio.utils;

import android.os.Environment;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Log;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

/* JADX INFO: loaded from: classes.dex */
public class LogUtils {
    private static final String DEFAULT_DIR_PATH = "/HUA/log/1";
    private static final String DEFAULT_IN_FORMAT = "yyyy-MM-dd hh:mm:ss";
    private static int DEFAULT_LEVEL = 3;
    private static final String DEFAULT_LOG_NAME = "S21A_iPod.txt";
    private static boolean IS_DEBUG = true;
    private static final boolean IS_WRITE = false;

    public static String createMkdirsAndFiles(String str, String str2) {
        if (TextUtils.isEmpty(str)) {
            throw new RuntimeException("路径为空");
        }
        File file = new File(getSDCardRoot() + str);
        if (!file.exists()) {
            try {
                file.mkdirs();
            } catch (Exception unused) {
                throw new RuntimeException("创建文件夹不成功");
            }
        }
        File file2 = new File(file, str2);
        if (!file2.exists()) {
            try {
                file2.createNewFile();
            } catch (IOException unused2) {
                throw new RuntimeException("创建文件不成功");
            }
        }
        return file2.getAbsolutePath();
    }

    public static boolean deleteFile(String str) {
        if (TextUtils.isEmpty(str)) {
            throw new RuntimeException("路径为空");
        }
        File file = new File(str);
        if (!file.exists()) {
            return false;
        }
        try {
            file.delete();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String exToString(Throwable th) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        th.printStackTrace(printWriter);
        printWriter.close();
        return stringWriter.toString();
    }

    private static String getLineIndicator() {
        StackTraceElement stackTraceElement = new Exception().getStackTrace()[3];
        StringBuffer stringBuffer = new StringBuffer("(");
        stringBuffer.append(stackTraceElement.getFileName());
        stringBuffer.append(":");
        stringBuffer.append(stackTraceElement.getLineNumber());
        stringBuffer.append(") ");
        stringBuffer.append(stackTraceElement.getMethodName());
        stringBuffer.append(":");
        return stringBuffer.toString();
    }

    public static String getSDCardRoot() {
        System.out.println(isSDCardMounted() + Environment.getExternalStorageState());
        return isSDCardMounted() ? "/mnt/sdcard" : "";
    }

    public static boolean isSDCardMounted() {
        return "mounted".equals(Environment.getExternalStorageState());
    }

    private static void performPrint(int i, String str, String str2) {
        if (IS_DEBUG) {
            Log.println(i, str, "FMRadio " + Thread.currentThread().getName() + " " + getLineIndicator() + " " + str2);
        }
    }

    public static void print(int i, String str) {
        performPrint(DEFAULT_LEVEL, new Throwable().getStackTrace()[1].getFileName(), str);
    }

    public static void print(int i, String str, String str2) {
        performPrint(i, str, str2);
    }

    public static void print(String str) {
        performPrint(DEFAULT_LEVEL, new Throwable().getStackTrace()[1].getFileName(), str);
    }

    public static void print(String str, String str2) {
        performPrint(DEFAULT_LEVEL, str, str2);
    }

    public static void print(Throwable th) {
        print(exToString(th));
    }

    public static void write(String str) throws Throwable {
        String strCreateMkdirsAndFiles = createMkdirsAndFiles(DEFAULT_DIR_PATH, DEFAULT_LOG_NAME);
        if (TextUtils.isEmpty(strCreateMkdirsAndFiles)) {
            return;
        }
        String str2 = ((Object) DateFormat.format(DEFAULT_IN_FORMAT, System.currentTimeMillis())) + " " + Thread.currentThread().getName() + " " + getLineIndicator() + str;
        System.out.println("path=" + strCreateMkdirsAndFiles);
        write2File(strCreateMkdirsAndFiles, str2, true);
    }

    public static void write2File(String str, String str2, boolean z) {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(str, z))) {
            bufferedWriter.write(str2);
            bufferedWriter.newLine();
            bufferedWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String getCaller(StackTraceElement[] stackTraceElementArr, int i) {
        int i2 = i + 4;
        if (i2 >= stackTraceElementArr.length) {
            return "<bottom of call stack>";
        }
        StackTraceElement stackTraceElement = stackTraceElementArr[i2];
        return stackTraceElement.getClassName() + "." + stackTraceElement.getMethodName() + ":" + stackTraceElement.getLineNumber();
    }

    public static String getCallers(int i) {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        StringBuffer stringBuffer = new StringBuffer();
        for (int i2 = 0; i2 < i; i2++) {
            stringBuffer.append(getCaller(stackTrace, i2));
            stringBuffer.append("  ");
        }
        return stringBuffer.toString();
    }

    public static String getFunctionName() {
        return getCallers(10);
    }
}
