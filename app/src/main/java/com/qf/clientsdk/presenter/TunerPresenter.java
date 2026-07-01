package com.qf.clientsdk.presenter;

import android.util.Log;
import com.qf.clientsdk.QFTunerManager;
import com.qf.clientsdk.listeners.ITunerTool;
import com.qf.clientsdk.utils.ByteTool;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public class TunerPresenter<T> {
    private static final boolean DEBUG = true;
    private static final String TAG = TunerPresenter.class.getSimpleName();
    CopyOnWriteArrayList<T> toolList;
    private volatile boolean tunerScanning = false;

    public TunerPresenter(CopyOnWriteArrayList<T> copyOnWriteArrayList) {
        this.toolList = copyOnWriteArrayList;
    }

    public void handleTunerRawData(byte[] bArr) {
        Log.d(TAG, "handleTunerRawData: " + ByteTool.ByteToString(bArr));
        try {
            int i = bArr[0] & 255;
            int length = bArr.length;
            if ((176 == i || 177 == i || 178 == i || 179 == i || 180 == i || 181 == i || 182 == i || 183 == i || 184 == i) && length > 1) {
                if (176 == i) {
                    handleTunerInfo(bArr);
                } else if (177 == i) {
                    handlePresetListInfo(bArr);
                } else if (178 == i) {
                    handleFreqRangInfo(bArr);
                } else if (179 == i) {
                    handleRdsInfo(bArr);
                } else if (180 == i) {
                    handleRdsIndicateInfo(bArr);
                } else if (181 == i) {
                    handleRdsPtyTypeInfo(bArr);
                } else if (182 == i) {
                    handleRdsPSInfo(bArr);
                } else if (183 == i) {
                    handleRdsRTInfo(bArr);
                } else if (184 == i) {
                    handleRdsPSPresetListInfo(bArr);
                }
            }
        } catch (Exception unused) {
        }
    }

    private void handleTunerInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTunerInfoChanged(bArr);
            }
        }
    }

    private void handlePresetListInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTunerPresetListChanged(bArr);
            }
        }
    }

    private void handleFreqRangInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTunerRangInfoChanged(bArr);
            }
        }
    }

    private void handleRdsInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTuneRdsInfo(bArr);
            }
        }
    }

    private void handleRdsIndicateInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTuneRdsIndicateInfo(bArr);
            }
        }
    }

    private void handleRdsPtyTypeInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTuneRdsPtyTypeInfo(bArr);
            }
        }
    }

    private void handleRdsPSInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTuneRdsPSInfo(bArr);
            }
        }
    }

    private void handleRdsRTInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTuneRdsRTInfo(bArr);
            }
        }
    }

    private void handleRdsPSPresetListInfo(byte[] bArr) {
        CopyOnWriteArrayList<T> copyOnWriteArrayList = this.toolList;
        if (copyOnWriteArrayList == null || copyOnWriteArrayList.size() <= 0) {
            return;
        }
        for (T t : this.toolList) {
            if (t instanceof ITunerTool) {
                ((ITunerTool) t).onTunerRdsPSPresetListInfo(bArr);
            }
        }
    }

    public boolean isTunerScanning() {
        return this.tunerScanning;
    }

    public void setTunerScanning(boolean z) {
        this.tunerScanning = z;
        QFTunerManager.getInstance().setTunerScanning(z);
    }
}

