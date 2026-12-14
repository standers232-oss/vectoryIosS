package org.telegram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.Random;

public class PrivateGramSnowView extends View {

    private static final int FLAKE_COUNT = 38;
    private static PrivateGramSnowView instance;

    private final float[] x = new float[FLAKE_COUNT];
    private final float[] y = new float[FLAKE_COUNT];
    private final float[] r = new float[FLAKE_COUNT];
    private final float[] speedY = new float[FLAKE_COUNT];
    private final float[] speedX = new float[FLAKE_COUNT];
    private final int[] alpha = new int[FLAKE_COUNT];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private boolean initialized;

    public PrivateGramSnowView(Context context) {
        super(context);
        instance = this;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        paint.setColor(0xFFFFFFFF);
        paint.setStyle(Paint.Style.FILL);
        updateVisibility();
    }

    public static void refreshGlobal() {
        if (instance != null) {
            instance.post(instance::updateVisibility);
        }
    }

    public void updateVisibility() {
        boolean enabled = PrivateGramPlugins.isSnowEnabled();
        setVisibility(enabled ? VISIBLE : GONE);
        if (enabled) {
            invalidate();
        }
    }

    private void initFlakes(int w, int h) {
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < FLAKE_COUNT; i++) {
            x[i] = rnd.nextFloat() * w;
            y[i] = rnd.nextFloat() * h;
            r[i] = (1.1f + rnd.nextFloat() * 1.9f) * density;
            speedY[i] = (0.45f + rnd.nextFloat() * 1.05f) * density;
            speedX[i] = (-0.25f + rnd.nextFloat() * 0.5f) * density;
            alpha[i] = 36 + rnd.nextInt(38); // soft alpha so text stays crisp
        }
        initialized = true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getVisibility() != VISIBLE) return;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (!initialized) {
            initFlakes(w, h);
        }
        for (int i = 0; i < FLAKE_COUNT; i++) {
            paint.setAlpha(alpha[i]);
            canvas.drawCircle(x[i], y[i], r[i], paint);
            y[i] += speedY[i];
            x[i] += speedX[i];
            if (y[i] > h + r[i]) {
                y[i] = -r[i];
                x[i] = rnd.nextFloat() * w;
            }
            if (x[i] < -r[i]) x[i] = w + r[i];
            else if (x[i] > w + r[i]) x[i] = -r[i];
        }
        postInvalidateOnAnimation();
    }
}
