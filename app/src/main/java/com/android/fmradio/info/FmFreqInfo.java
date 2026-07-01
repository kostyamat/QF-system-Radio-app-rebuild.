package com.android.fmradio.info;

/* JADX INFO: loaded from: classes.dex */
public class FmFreqInfo {
    private int mBand = 0;
    private int mFreqIndex = -1;
    private int mFreq = 0;
    private boolean mIsFavorite = false;

    public int getBand() {
        return this.mBand;
    }

    public void setBand(int i) {
        this.mBand = i;
    }

    public int getFreqIndex() {
        return this.mFreqIndex;
    }

    public void setFreqIndex(int i) {
        this.mFreqIndex = i;
    }

    public int getFreq() {
        return this.mFreq;
    }

    public void setFreq(int i) {
        this.mFreq = i;
    }

    public boolean isFavorite() {
        return this.mIsFavorite;
    }

    public void setFavorite(boolean z) {
        this.mIsFavorite = z;
    }

    public String toString() {
        return "band: " + this.mBand + " - mFreqIndex: " + this.mFreqIndex + " - mFreq: " + this.mFreq + "mIsFavorite: " + this.mIsFavorite;
    }
}
