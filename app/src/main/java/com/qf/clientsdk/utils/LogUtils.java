package com.qf.clientsdk.utils;

import android.util.Log;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: loaded from: classes.dex */
public class LogUtils {
    private static final String CLZ = "bpb";

    /* JADX INFO: renamed from: D */
    public static final String f29D = "DEBUG";

    /* JADX INFO: renamed from: E */
    public static final String f30E = "ERROR";

    /* JADX INFO: renamed from: I */
    public static final String f31I = "INFO";

    /* JADX INFO: renamed from: V */
    public static final String f32V = "VERBOSE";

    /* JADX INFO: renamed from: W */
    public static final String f33W = "WARN";
    private static LogUtils blog;
    private ConcurrentLinkedQueue<String> queue;
    private FileOutputStream out = null;
    private boolean DEBUG_ALL = true;

    public static LogUtils getLogger() {
        if (blog == null) {
            blog = new LogUtils();
        }
        return blog;
    }

    private void log(String str, String str2, String str3) {
        if (this.queue == null) {
            this.queue = new ConcurrentLinkedQueue<>();
        }
        if (f32V.equals(str2) && this.DEBUG_ALL) {
            Log.v(str, getFunctionName() + "\n" + str3);
            return;
        }
        if (f29D.equals(str2) && this.DEBUG_ALL) {
            Log.d(str, getFunctionName() + "\n" + str3);
            return;
        }
        if (f31I.equals(str2) && this.DEBUG_ALL) {
            Log.i(str, getFunctionName() + "\n" + str3);
            return;
        }
        if (f33W.equals(str2) && this.DEBUG_ALL) {
            Log.w(str, getFunctionName() + "\n" + str3);
            return;
        }
        if (f30E.equals(str2) && this.DEBUG_ALL) {
            Log.e(str, getFunctionName() + "\n" + str3);
            return;
        }
        if (this.DEBUG_ALL) {
            Log.d(str, getFunctionName() + "\n" + str3);
        }
    }

    private static int countDuplicates(StackTraceElement[] stackTraceElementArr, StackTraceElement[] stackTraceElementArr2) {
        int length = stackTraceElementArr2.length;
        int length2 = stackTraceElementArr.length;
        int i = 0;
        while (true) {
            length2--;
            if (length2 < 0 || length - 1 < 0 || !stackTraceElementArr2[length].equals(stackTraceElementArr[length2])) {
                break;
            }
            i++;
        }
        return i;
    }

    private static String printStackTrace(Throwable th) throws Exception {
        StringBuilder sb = new StringBuilder();
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        th.printStackTrace(printWriter);
        for (Throwable cause = th.getCause(); cause != null; cause = cause.getCause()) {
            cause.printStackTrace(printWriter);
        }
        printWriter.close();
        sb.append(stringWriter.toString());
        return sb.toString();
    }

    public static void tagLog(String str, String str2, String str3) {
        getLogger().log(str, str2, str3);
    }

    public static void tagLog(String str, String str2) {
        tagLog(str, f29D, str2);
    }

    public static void clzLog(String str, String str2) {
        getLogger().log(CLZ, str, str2);
    }

    public static void clzLog(String str) {
        clzLog(f29D, str);
    }

    private String getFunctionName() {
        return getCallers(6);
    }

    private static String getStackInfo() {
        StringBuffer stringBuffer = new StringBuffer();
        StackTraceElement[] stackTrace = new Throwable().getStackTrace();
        int length = stackTrace.length;
        int i = 0;
        while (true) {
            if (i < length) {
                if (stackTrace[i].getClassName().equals(Log.class.getName()) && !stackTrace[i].getMethodName().equals("getStackInfo")) {
                    stringBuffer.append("类名: ");
                    int i2 = i + 1;
                    stringBuffer.append(stackTrace[i2].getClassName());
                    stringBuffer.append("; 方法: ");
                    stringBuffer.append(stackTrace[i2].getMethodName());
                    stringBuffer.append("; 行数: ");
                    stringBuffer.append(stackTrace[i2].getLineNumber());
                    break;
                }
                i++;
            } else {
                break;
            }
        }
        return stringBuffer.toString();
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
        for (int i2 = 3; i2 < i; i2++) {
            stringBuffer.append(getCaller(stackTrace, i2));
            stringBuffer.append(" ");
        }
        return stringBuffer.toString();
    }

    class DealFile implements Runnable {
        private FileOutputStream out;
        private ConcurrentLinkedQueue<String> queue;

        public DealFile() {
        }

        public DealFile(FileOutputStream fileOutputStream, ConcurrentLinkedQueue<String> concurrentLinkedQueue) {
            this.out = fileOutputStream;
            this.queue = concurrentLinkedQueue;
        }

        @Override // java.lang.Runnable
        public void run() {
            while (true) {
                if (!this.queue.isEmpty()) {
                    try {
                        this.out.write(this.queue.poll().getBytes());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e2) {
                    e2.printStackTrace();
                }
            }
        }
    }

    private String getAbsoluteTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
    }
}

