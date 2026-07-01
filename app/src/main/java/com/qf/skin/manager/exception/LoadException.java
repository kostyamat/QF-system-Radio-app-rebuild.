package com.qf.skin.manager.exception;

/* JADX INFO: loaded from: classes.dex */
public class LoadException {
    public static final byte E_LOAD_OTHER_SKIN = 1;
    public static final byte E_LOAD_PATH_ERROR = 3;
    public static final byte E_THE_SAME_SKIN = 2;
    private byte exceptionTag;

    public LoadException(byte b) {
        this.exceptionTag = (byte) 0;
        this.exceptionTag = b;
    }

    public byte getExceptionTag() {
        return this.exceptionTag;
    }

    public String toString() {
        byte b = this.exceptionTag;
        if (b == 1) {
            return new String("It is Loading onth skin now!!");
        }
        if (b == 2) {
            return new String("this skin is using now!!");
        }
        if (b != 3) {
            return null;
        }
        return new String("Can not find this skin path!!");
    }
}

