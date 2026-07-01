package com.qf.clientsdk;

/* JADX INFO: loaded from: classes.dex */
public class IBaseManager {
    AbsMcuProessor mAbsMcuProessor;
    IMcuSender mMcuSender;

    protected void setUpMcuProessor(AbsMcuProessor absMcuProessor, IMcuSender iMcuSender) {
        this.mAbsMcuProessor = absMcuProessor;
        this.mMcuSender = iMcuSender;
    }
}

