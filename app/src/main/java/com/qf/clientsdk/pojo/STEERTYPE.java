package com.qf.clientsdk.pojo;

/* JADX INFO: loaded from: classes.dex */
public enum STEERTYPE {
    STEER_MINLOW(0),
    STEER_LOW(1),
    STEER_MID(2),
    STEER_TOP(3);

    private int sType;

    STEERTYPE(int i) {
        this.sType = 0;
        this.sType = i;
    }

    public int toIntType() {
        return this.sType;
    }

    public static STEERTYPE toSteerType(int i) {
        if (i == 0) {
            return STEER_MINLOW;
        }
        if (i == 1) {
            return STEER_LOW;
        }
        if (i == 2) {
            return STEER_MID;
        }
        if (i == 3) {
            return STEER_TOP;
        }
        return STEER_LOW;
    }
}

