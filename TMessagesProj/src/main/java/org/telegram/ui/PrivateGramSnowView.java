package org.telegram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import org.telegram.ui.ActionBar.Theme;

import java.util.Random;

public class PrivateGramSnowView extends View {

    private static final int FLAKE_COUNT = 38;
    private static PrivateGramSnowView instance;

    private final float[] x = new float[FLAKE_COUNT];
    private final float[] y = new float[FLAKE_COUNT];
    private final float[] r = new float[FLAKE_COUNT];
    private final float[] speedY = new float[FLAKE_COUNT];
    private final float[] speedX = new float[FLAKE_COUNT];
    private final float[] angle = new float[FLAKE_COUNT];
    private final float[] rotSpeed = new float[FLAKE_COUNT];
    private final int[] alpha = new int[FLAKE_COUNT];
    private final Paint flakePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private boolean initialized;

    public PrivateGramSnowView(Context context) {
        super(context);
        instance = this;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        flakePaint.setStyle(Paint.Style.STROKE);
        flakePaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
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
            r[i] = (3.4f + rnd.nextFloat() * 4.2f) * density;
            speedY[i] = (0.45f + rnd.nextFloat() * 0.90f) * density;
            speedX[i] = (-0.28f + rnd.nextFloat() * 0.56f) * density;
            angle[i] = rnd.nextFloat() * 360f;
            rotSpeed[i] = -0.7f + rnd.nextFloat() * 1.4f;
            alpha[i] = 72 + rnd.nextInt(58);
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

    private void drawCrystalSnowflake(Canvas canvas, float cx, float cy, float radius, float rotDeg, Paint p) {
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(rotDeg);
        float branchStart = radius * 0.52f;
        float branchLen = radius * 0.34f;
        for (int k = 0; k < 6; k++) {
            canvas.drawLine(0, 0, 0, -radius, p);
            canvas.drawLine(0, -branchStart, -branchLen * 0.72f, -(branchStart + branchLen * 0.72f), p);
            canvas.drawLine(0, -branchStart, branchLen * 0.72f, -(branchStart + branchLen * 0.72f), p);
            canvas.rotate(60f);
        }
        canvas.restore();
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

        float density = getResources().getDisplayMetrics().density;
        boolean light = isLightBackground();
        int baseColor = light ? 0xFF5FA3F5 : 0xFFEAF3FF;
        int glowColor = light ? 0xFF2B7CE6 : 0xFF9AC8FF;
        flakePaint.setColor(baseColor);
        glowPaint.setColor(glowColor);

        for (int i = 0; i < FLAKE_COUNT; i++) {
            int a = light ? Math.min(150, alpha[i] + 24) : alpha[i];
            float stroke = Math.max(0.95f * density, r[i] * 0.14f);
            glowPaint.setStrokeWidth(stroke * 2.1f);
            glowPaint.setAlpha(a / 4);
            drawCrystalSnowflake(canvas, x[i], y[i], r[i], angle[i], glowPaint);

            flakePaint.setStrokeWidth(stroke);
            flakePaint.setAlpha(a);
            drawCrystalSnowflake(canvas, x[i], y[i], r[i], angle[i], flakePaint);

            y[i] += speedY[i];
            x[i] += speedX[i];
            angle[i] = (angle[i] + rotSpeed[i]) % 360f;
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
