package com.android.fmradio.info;

/* JADX INFO: loaded from: classes.dex */
public class FmStationInfo {
    private int mBand = 0;
    private int mFreq = 0;
    private String mStationName = "";

    public int getBand() {
        return this.mBand;
    }

    public void setBand(int i) {
        this.mBand = i;
    }

    public int getFreq() {
        return this.mFreq;
    }

    public void setFreq(int i) {
        this.mFreq = i;
    }

    public String getStationName() {
        return this.mStationName;
    }

    public void setStationName(String str) {
        this.mStationName = str;
    }

    public String toString() {
        return "band: " + this.mBand + " - freq: " + this.mFreq + " - stationName: " + this.mStationName;
    }
}
