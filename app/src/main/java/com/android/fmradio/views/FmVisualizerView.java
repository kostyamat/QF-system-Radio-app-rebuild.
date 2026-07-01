package com.android.fmradio.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final class FmVisualizerView extends View {
    private static final int COLUME_COUNTS = 3;
    private static final int COLUME_PADDING_COUNTS = 2;
    private static final float[] DEFALT_VISUALIZER_LEVEL = {0.4f, 1.0f, -0.2f};
    private boolean mAnimate;
    private float mColumnPadding;
    private int mFrequency;
    private final Handler mHandler;
    private Paint mPaint;
    private float[] mPrevLevels;
    private final Runnable mRefreashRunnable;

    public FmVisualizerView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mHandler = new Handler();
        this.mPaint = new Paint();
        this.mColumnPadding = 3.0f;
        this.mAnimate = false;
        this.mFrequency = 100;
        this.mPrevLevels = DEFALT_VISUALIZER_LEVEL;
        this.mRefreashRunnable = new Runnable() { // from class: com.android.fmradio.views.FmVisualizerView.1
            @Override // java.lang.Runnable
            public void run() {
                FmVisualizerView.this.invalidate();
            }
        };
        init();
    }

    public FmVisualizerView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mHandler = new Handler();
        this.mPaint = new Paint();
        this.mColumnPadding = 3.0f;
        this.mAnimate = false;
        this.mFrequency = 100;
        this.mPrevLevels = DEFALT_VISUALIZER_LEVEL;
        this.mRefreashRunnable = new Runnable() { // from class: com.android.fmradio.views.FmVisualizerView.1
            @Override // java.lang.Runnable
            public void run() {
                FmVisualizerView.this.invalidate();
            }
        };
        init();
    }

    public FmVisualizerView(Context context) {
        super(context);
        this.mHandler = new Handler();
        this.mPaint = new Paint();
        this.mColumnPadding = 3.0f;
        this.mAnimate = false;
        this.mFrequency = 100;
        this.mPrevLevels = DEFALT_VISUALIZER_LEVEL;
        this.mRefreashRunnable = new Runnable() { // from class: com.android.fmradio.views.FmVisualizerView.1
            @Override // java.lang.Runnable
            public void run() {
                FmVisualizerView.this.invalidate();
            }
        };
        init();
    }

    private void init() {
        this.mPaint.setColor(-10453621);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setStrokeWidth(0.3f);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        this.mAnimate = false;
    }

    public void setColumnPadding(int i) {
        this.mColumnPadding = i;
    }

    public void startAnimation() {
        this.mAnimate = true;
    }

    public void stopAnimation() {
        this.mAnimate = false;
    }

    public boolean isAnimated() {
        return this.mAnimate;
    }

    public void setAnimateFrequency(int i) {
        this.mFrequency = i;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float[] fArrGenerate;
        super.onDraw(canvas);
        canvas.save();
        canvas.drawColor(0);
        int height = getHeight();
        int width = getWidth();
        int paddingLeft = getPaddingLeft();
        int paddingRight = getPaddingRight();
        int paddingTop = getPaddingTop();
        int paddingBottom = getPaddingBottom();
        float f = (((width - paddingLeft) - paddingRight) - (this.mColumnPadding * 2.0f)) / 3.0f;
        int i = height - paddingBottom;
        float f2 = i - paddingTop;
        if (!this.mAnimate) {
            fArrGenerate = DEFALT_VISUALIZER_LEVEL;
        } else {
            fArrGenerate = generate(3);
        }
        for (int i2 = 0; i2 < 3; i2++) {
            float f3 = paddingLeft + (i2 * (this.mColumnPadding + f));
            float f4 = f3 + f;
            float f5 = paddingTop;
            float f6 = f2 / 2.0f;
            float f7 = (f5 + f6) - (f6 * fArrGenerate[i2]);
            if (f7 < f5) {
                f7 = f5;
            }
            canvas.drawRect(new RectF(f3, f7, f4, i), this.mPaint);
        }
        this.mHandler.removeCallbacks(this.mRefreashRunnable);
        this.mHandler.postDelayed(this.mRefreashRunnable, this.mFrequency);
    }

    private float[] generate(int i) {
        if (i <= 0) {
            return null;
        }
        int[] iArr = {-1, 1};
        float[] fArr = new float[i];
        for (int i2 = 0; i2 < i; i2++) {
            do {
                fArr[i2] = ((float) Math.random()) * 1.0f * iArr[(int) (Math.random() * 2.0d)];
            } while (!((Math.abs(this.mPrevLevels[i2] - fArr[i2]) < 0.3f) & (fArr[i2] > -0.3f)));
        }
        this.mPrevLevels = fArr;
        return fArr;
    }
}
