package com.android.fmradio.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.RelativeLayout;
import com.android.fmradio.utils.LogUtils;

/* JADX INFO: loaded from: classes.dex */
public class NoCancelActionRelativeLayout extends RelativeLayout {
    public NoCancelActionRelativeLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        requestDisallowInterceptTouchEvent(true);
        LogUtils.print("NoCancelActionRelativeLayout", "onTouchEvent - start");
        if (motionEvent.getAction() == 3) {
            LogUtils.print("NoCancelActionRelativeLayout", "onTouchEvent - ACTION_CANCEL");
        }
        return true;
    }
}
