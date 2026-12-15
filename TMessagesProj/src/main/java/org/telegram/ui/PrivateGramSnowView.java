package org.telegram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import org.telegram.ui.ActionBar.Theme;

import java.util.Random;

public class PrivateGramSnowView extends View {

    private static final int FLAKE_COUNT = 42;
    private static PrivateGramSnowView instance;

    private final float[] x = new float[FLAKE_COUNT];
    private final float[] y = new float[FLAKE_COUNT];
    private final float[] r = new float[FLAKE_COUNT];
    private final float[] speedY = new float[FLAKE_COUNT];
    private final float[] speedX = new float[FLAKE_COUNT];
    private final int[] alpha = new int[FLAKE_COUNT];
    private final boolean[] star = new boolean[FLAKE_COUNT];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private boolean initialized;

    public PrivateGramSnowView(Context context) {
        super(context);
        instance = this;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        paint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.FILL);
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
            r[i] = (1.3f + rnd.nextFloat() * 2.1f) * density;
            speedY[i] = (0.42f + rnd.nextFloat() * 0.95f) * density;
            speedX[i] = (-0.28f + rnd.nextFloat() * 0.56f) * density;
            alpha[i] = 75 + rnd.nextInt(55);
            star[i] = (i % 4 == 0);
        }
        initialized = true;
    }

    private boolean isLightBackground() {
        try {
            int bg = Theme.getColor(Theme.key_windowBackgroundWhite);
            return ColorUtils.calculateLuminance(bg) > 0.52;
        } catch (Throwable ignored) {
            return !Theme.isCurrentThemeDark();
        }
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

        boolean light = isLightBackground();
        int baseColor = light ? 0xFF5FA3F5 : 0xFFEAF3FF;
        int glowColor = light ? 0xFF2B7CE6 : 0xFF9AC8FF;
        paint.setColor(baseColor);
        glowPaint.setColor(glowColor);
        glowPaint.setStrokeWidth(Math.max(1.2f, getResources().getDisplayMetrics().density * 0.9f));

        for (int i = 0; i < FLAKE_COUNT; i++) {
            int a = light ? Math.min(155, alpha[i] + 25) : alpha[i];
            glowPaint.setAlpha(a / 3);
            canvas.drawCircle(x[i], y[i], r[i] * 1.85f, glowPaint);

            paint.setAlpha(a);
            if (star[i]) {
                float arm = r[i] * 1.45f;
                paint.setStrokeWidth(Math.max(1f, r[i] * 0.45f));
                canvas.drawLine(x[i] - arm, y[i], x[i] + arm, y[i], paint);
                canvas.drawLine(x[i], y[i] - arm, x[i], y[i] + arm, paint);
                canvas.drawCircle(x[i], y[i], r[i] * 0.55f, paint);
            } else {
                canvas.drawCircle(x[i], y[i], r[i], paint);
            }

            y[i] += speedY[i];
            x[i] += speedX[i];
            if (y[i] > h + r[i] * 2) {
                y[i] = -r[i] * 2;
                x[i] = rnd.nextFloat() * w;
            }
            if (x[i] < -r[i] * 2) x[i] = w + r[i] * 2;
            else if (x[i] > w + r[i] * 2) x[i] = -r[i] * 2;
        }
        postInvalidateOnAnimation();
    }
}
