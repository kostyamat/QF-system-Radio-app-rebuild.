package com.qf.clientsdk.utils;

import androidx.core.internal.view.SupportMenu;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
public class ByteTool {
    public static final String DEFAULT_ENCODE = "UTF-8";

    public static int byteToInt(byte b) {
        return b & 255;
    }

    public static boolean isMatch(byte b, int i) {
        return b == i;
    }

    public static boolean isMatchSingle(byte b, int i) {
        return (b & i) != 0;
    }

    public static boolean isMatchZero(byte b) {
        return (b & 255) == 0;
    }

    public static byte readIntTwo(int i) {
        return (byte) (i >> 8);
    }

    public static byte[] getByteFrom(byte[] bArr, int i, int i2) {
        byte[] bArr2 = new byte[(i2 - i) + 1];
        for (int i3 = 0; i3 < bArr2.length; i3++) {
            bArr2[i3] = bArr[i3 + i];
        }
        return bArr2;
    }

    public static int bytesToInt(byte[] bArr) {
        int i = 0;
        for (int length = bArr.length - 1; length >= 0; length--) {
            i = (i << 8) | (bArr[length] & 255);
        }
        return i;
    }

    public static void main(String[] strArr) {
        System.out.println(bytesToLong(new byte[]{-2, -86, 19, 35, -27, 118, 36, 102}));
    }

    public static long bytesToLong(byte[] bArr) {
        long j = 0;
        int i = 0;
        while (i < bArr.length) {
            long j2 = bArr[i] & 255;
            i++;
            long j3 = j2 << (64 - (i * 8));
            System.out.println(j3);
            j |= j3;
        }
        return j;
    }

    public static String byteToHexString(byte b) {
        return Integer.toHexString(b & 255);
    }

    public static String byteToHexString(byte[] bArr, int i) {
        if (i > bArr.length - 1 || i < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        return byteToHexString(bArr[i]);
    }

    public static String ByteToString(byte[] bArr) {
        if (bArr == null) {
            return "null";
        }
        String str = "";
        for (byte b : bArr) {
            str = str + byteToHexString(b) + " ";
        }
        return str;
    }

    public static String jdsByteToString(byte[] bArr) {
        StringBuffer stringBuffer = new StringBuffer();
        if (bArr != null) {
            for (byte b : bArr) {
                stringBuffer.append(byteToHexString(b));
            }
        }
        return stringBuffer.toString();
    }

    public static int byteToInt(byte[] bArr, int i) {
        if (i > bArr.length - 1 || i < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        return byteToInt(bArr[i]);
    }

    public static long byteToLong(byte[] bArr, int i) {
        if (i + 8 > bArr.length || i < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        int iByteToInt = (byteToInt(bArr, i) << 24) | (byteToInt(bArr, i + 1) << 16) | (byteToInt(bArr, i + 2) << 8) | byteToInt(bArr, i + 3);
        return (((long) (byteToInt(bArr, i + 7) | (byteToInt(bArr, i + 4) << 24) | (byteToInt(bArr, i + 5) << 16) | (byteToInt(bArr, i + 6) << 8))) & 4294967295L) | ((((long) iByteToInt) & 4294967295L) << 32);
    }

    public static int shortToInt(byte[] bArr, int i) {
        if (i + 2 > bArr.length || i < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        return ((bArr[i + 1] & 255) | ((bArr[i] & 255) << 8)) & SupportMenu.USER_MASK;
    }

    public static byte[] stringToByte(String str, String str2) {
        try {
            return str.getBytes(str2);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return str.getBytes();
        }
    }

    public static byte[] byteLen(byte[] bArr, int i) {
        byte[] bArr2 = new byte[i];
        int length = bArr.length;
        int i2 = i - length;
        if (i2 >= 0) {
            System.arraycopy(bArr, 0, bArr2, i2, length);
        } else {
            System.arraycopy(bArr, 0, bArr2, 0, 20);
        }
        return bArr2;
    }

    public static String byteToString(byte[] bArr, String str) {
        try {
            return new String(bArr, str);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return new String(bArr);
        }
    }

    public static String byteToVersion(byte[] bArr) {
        StringBuffer stringBuffer = new StringBuffer();
        for (byte b : bArr) {
            stringBuffer.append(String.valueOf((int) b));
        }
        return stringBuffer.toString();
    }

    public static String byteToAddr(byte[] bArr, int i, int i2) {
        StringBuffer stringBuffer = new StringBuffer();
        for (int i3 = 0; i3 < i2; i3++) {
            stringBuffer.append(String.valueOf(byteToInt(bArr[i3 + i])));
            if (i3 != i2 - 1) {
                stringBuffer.append('.');
            }
        }
        return stringBuffer.toString();
    }

    public static String byteToMac(byte[] bArr, int i, int i2) {
        StringBuffer stringBuffer = new StringBuffer();
        for (int i3 = 0; i3 < i2; i3++) {
            stringBuffer.append(String.valueOf(byteToHexString(bArr[i3 + i])));
            if (i3 != i2 - 1) {
                stringBuffer.append('-');
            }
        }
        return stringBuffer.toString();
    }

    public static String byteToMadVersion(byte[] bArr) {
        StringBuffer stringBuffer = new StringBuffer();
        for (byte b : bArr) {
            stringBuffer.append(String.valueOf((int) b));
        }
        return stringBuffer.toString();
    }

    public static byte[] stringToByte(String str) {
        return stringToByte(str, DEFAULT_ENCODE);
    }

    public static String byteToString(byte[] bArr) {
        return byteToString(bArr, DEFAULT_ENCODE);
    }

    public static byte[] int2Bytes(int i, int i2) {
        byte[] bArr = new byte[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            bArr[i3] = (byte) ((i >> (i3 * 8)) & 255);
        }
        return bArr;
    }

    public static byte[] int2BytesHigh(int i, int i2) {
        byte[] bArr = new byte[i2];
        int i3 = i2 - 1;
        for (int i4 = 0; i4 < i2; i4++) {
            bArr[i3] = (byte) ((i >> (i4 * 8)) & 255);
            i3--;
        }
        return bArr;
    }

    public static int bytes2Int(byte[] bArr) {
        int i = 0;
        for (int length = bArr.length - 1; length >= 0; length--) {
            i = (i << 8) | (bArr[length] & 255);
        }
        return i;
    }

    public static <T> T invertArray(T t) {
        int length = Array.getLength(t);
        T t2 = (T) Array.newInstance(t.getClass().getComponentType(), length);
        System.arraycopy(t, 0, t2, 0, length);
        for (int i = 0; i < length / 2; i++) {
            Object obj = Array.get(t2, i);
            int i2 = (length - i) - 1;
            Array.set(t2, i, Array.get(t2, i2));
            Array.set(t2, i2, obj);
        }
        return t2;
    }
}

