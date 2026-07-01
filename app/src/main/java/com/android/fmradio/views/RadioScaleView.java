package com.android.fmradio.views;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.Display;
import android.view.View;
import com.android.fmradio.ext.R;
import com.android.fmradio.utils.LogUtils;
import com.qf.clientsdk.McuTunerConstant;

/* JADX INFO: loaded from: classes.dex */
public class RadioScaleView extends View {
    private static final String TAG = RadioScaleView.class.getSimpleName();
    private int ALL_GAP_MULTIPLE;
    private int END_GAP_LINES;
    private int LINE1_HEIGHT;
    private int LINE1_WIDTH;
    private int LINE2_HEIGHT;
    private int LINE2_WIDTH;
    private int LINE3_HEIGHT;
    private int LINE3_WIDTH;
    private int LINE_GAP;
    private int MAX_LINES;
    private int PADDING_START;
    private int START_GAP_LINES;
    private Paint mLine1Paint;
    private Paint mLine2Paint;
    private Paint mLine3Paint;
    private int mScreeWidthDp;
    private int mSliderHeight;
    private int mSliderWidth;

    public RadioScaleView(Context context) {
        this(context, null);
    }

    public RadioScaleView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.LINE1_WIDTH = 2;
        this.LINE2_WIDTH = 2;
        this.LINE3_WIDTH = 2;
        this.LINE1_HEIGHT = 20;
        this.LINE2_HEIGHT = 30;
        this.LINE3_HEIGHT = 40;
        this.LINE_GAP = 12;
        this.ALL_GAP_MULTIPLE = 2;
        this.PADDING_START = 0;
        this.MAX_LINES = 51;
        this.START_GAP_LINES = 10;
        this.END_GAP_LINES = 92;
        this.mSliderWidth = 0;
        this.mSliderHeight = 0;
        Display defaultDisplay = ((Activity) getContext()).getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getRealSize(point);
        int i = point.x;
        int i2 = point.y;
        Configuration configuration = getResources().getConfiguration();
        this.mScreeWidthDp = configuration.screenWidthDp;
        int i3 = configuration.screenHeightDp;
        int i4 = configuration.densityDpi;
        int i5 = configuration.orientation;
        LogUtils.print(TAG, "mScreeWidthDp: " + this.mScreeWidthDp + " - screenHeightDp: " + i3 + " - smallestScreenWidthDp: " + configuration.smallestScreenWidthDp + " - densityDpi: " + i4 + " - orientation: " + i5 + " - screenWidth: " + i + " - screenHeight: " + i2 + " - START_GAP_LINES: " + this.START_GAP_LINES);
        int dimensionPixelOffset = getResources().getDimensionPixelOffset(R.dimen.layout_padding_start);
        int dimensionPixelOffset2 = getResources().getDimensionPixelOffset(R.dimen.dp_w20);
        int i6 = (((this.mScreeWidthDp * i4) / McuTunerConstant.CMD_ARM2MCU_TUNER_SETTING_TUNE) - (dimensionPixelOffset * 2)) - (dimensionPixelOffset2 * 2);
        this.START_GAP_LINES = 5;
        this.ALL_GAP_MULTIPLE = 1;
        int i7 = this.START_GAP_LINES;
        this.END_GAP_LINES = (this.ALL_GAP_MULTIPLE * 41) + i7;
        this.PADDING_START = 0;
        int i8 = i7 + this.END_GAP_LINES;
        this.LINE_GAP = (int) Math.ceil((double) ((((float) i6) * 1.0f) / ((float) i8)));
        this.MAX_LINES = i6 / this.LINE_GAP;
        LogUtils.print(TAG, "mScreeWidthDp: " + this.mScreeWidthDp + " - layoutPadding: " + dimensionPixelOffset + " - scaleChildViewPadding: " + dimensionPixelOffset2 + " - tempAllGapLines: " + i8 + " - scaleViewWidth: " + i6 + " - LINE_GAP: " + this.LINE_GAP + " - MAX_LINES: " + this.MAX_LINES);
        this.mSliderWidth = getResources().getDimensionPixelOffset(R.dimen.dp_w12);
        this.mSliderHeight = getResources().getDimensionPixelOffset(R.dimen.dp_h70);
        String str = TAG;
        StringBuilder sb = new StringBuilder();
        sb.append("LINE_GAP: ");
        sb.append(this.LINE_GAP);
        sb.append(" - START_GAP_LINES: ");
        sb.append(this.START_GAP_LINES);
        sb.append(" - END_GAP_LINES: ");
        sb.append(this.END_GAP_LINES);
        sb.append(" - ALL_GAP_MULTIPLE: ");
        sb.append(this.ALL_GAP_MULTIPLE);
        sb.append(" - MAX_LINES: ");
        sb.append(this.MAX_LINES);
        LogUtils.print(str, sb.toString());
        init();
    }

    public void init() {
        this.LINE1_WIDTH = getResources().getDimensionPixelOffset(R.dimen.dp_w2);
        this.LINE2_WIDTH = getResources().getDimensionPixelOffset(R.dimen.dp_w2);
        this.LINE3_WIDTH = getResources().getDimensionPixelOffset(R.dimen.dp_w2);
        this.LINE1_HEIGHT = getResources().getDimensionPixelOffset(R.dimen.dp_h20);
        this.LINE2_HEIGHT = getResources().getDimensionPixelOffset(R.dimen.dp_h30);
        this.LINE3_HEIGHT = getResources().getDimensionPixelOffset(R.dimen.dp_h40);
        LogUtils.print(TAG, "LINE1_HEIGHT: " + this.LINE1_HEIGHT + " - LINE2_HEIGHT: " + this.LINE2_HEIGHT + " - LINE3_HEIGHT: " + this.LINE3_HEIGHT);
        this.mLine1Paint = new Paint();
        this.mLine1Paint.setColor(getResources().getColor(R.color.slider_scale_line_color));
        this.mLine1Paint.setAntiAlias(true);
        this.mLine1Paint.setStyle(Paint.Style.STROKE);
        this.mLine1Paint.setStrokeWidth((float) this.LINE1_WIDTH);
        this.mLine2Paint = new Paint();
        this.mLine2Paint.setColor(getResources().getColor(R.color.slider_scale_line_color));
        this.mLine2Paint.setAntiAlias(true);
        this.mLine2Paint.setStyle(Paint.Style.STROKE);
        this.mLine2Paint.setStrokeWidth(this.LINE2_WIDTH);
        this.mLine3Paint = new Paint();
        this.mLine3Paint.setColor(getResources().getColor(R.color.slider_scale_line_color));
        this.mLine3Paint.setAntiAlias(true);
        this.mLine3Paint.setStyle(Paint.Style.STROKE);
        this.mLine3Paint.setStrokeWidth(this.LINE3_WIDTH);
        LogUtils.print(TAG, "MAX_LINES: " + this.MAX_LINES);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int i;
        super.onDraw(canvas);
        int i2 = 0;
        while (true) {
            int i3 = this.MAX_LINES;
            if (i2 >= i3 + 1) {
                return;
            }
            if (i2 > i3 / 2 ? (i = ((int) ((((i3 - i2) * 1.0f) / (i3 / 2.0f)) * 100.0f)) + 20) > 100 : (i = ((int) (((i2 * 1.0f) / (i3 / 2.0f)) * 100.0f)) + 20) > 100) {
                i = 100;
            }
            this.mLine1Paint.setAlpha(i);
            this.mLine2Paint.setAlpha(i);
            this.mLine3Paint.setAlpha(i);
            if (i2 == 0) {
                int i4 = this.PADDING_START;
                canvas.drawLine(i4 + 1, 0.0f, i4 + 1, this.START_GAP_LINES == 5 ? this.LINE2_HEIGHT : this.LINE3_HEIGHT, this.mLine3Paint);
            } else if (i2 % 10 == 0) {
                int i5 = this.LINE_GAP;
                int i6 = this.PADDING_START;
                canvas.drawLine((i2 * i5) + i6, 0.0f, (i5 * i2) + i6, this.START_GAP_LINES == 5 ? this.LINE2_HEIGHT : this.LINE3_HEIGHT, this.mLine3Paint);
            } else if (i2 % 5 == 0) {
                int i7 = this.LINE_GAP;
                int i8 = this.PADDING_START;
                canvas.drawLine((i2 * i7) + i8, 0.0f, (i7 * i2) + i8, this.START_GAP_LINES == 5 ? this.LINE3_HEIGHT : this.LINE2_HEIGHT, this.mLine2Paint);
            } else {
                int i9 = this.LINE_GAP;
                int i10 = this.PADDING_START;
                canvas.drawLine((i2 * i9) + i10, 0.0f, (i9 * i2) + i10, this.LINE1_HEIGHT, this.mLine1Paint);
            }
            i2++;
        }
    }

    public int getStartLinePosition() {
        return (this.START_GAP_LINES * this.LINE_GAP) + this.PADDING_START;
    }

    public int getScaleStartPosition() {
        return ((this.START_GAP_LINES * this.LINE_GAP) + this.PADDING_START) - (this.mSliderWidth / 2);
    }

    public int getScaleEndPosition() {
        return ((this.END_GAP_LINES * this.LINE_GAP) + this.PADDING_START) - (this.mSliderWidth / 2);
    }

    public int getViewHeight() {
        return this.LINE3_HEIGHT;
    }

    public int getSliderWidth() {
        return this.mSliderWidth;
    }

    public int getSliderHeight() {
        return this.mSliderHeight;
    }

    public int getStartGapLines() {
        return this.START_GAP_LINES;
    }

    public int getLineGap() {
        return this.LINE_GAP;
    }

    public int getAllGapMultiple() {
        return this.ALL_GAP_MULTIPLE;
    }
}

