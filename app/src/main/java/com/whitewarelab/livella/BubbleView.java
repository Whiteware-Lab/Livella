package com.whitewarelab.livella;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

final class BubbleView extends View {
    private static final float BUBBLE_RADIUS = 21f;
    private static final float BUBBLE_TRAVEL = 96f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shader dial = new RadialGradient(0, -20, 160,
            new int[]{0xff25444c, 0xff172c38, 0xff101c27},
            new float[]{0f, 0.60f, 1f}, Shader.TileMode.CLAMP);
    private final Shader idleBubble = new RadialGradient(-7, -9, 36,
            new int[]{0xffe2fff7, 0xff9adfd2, 0xff579a94},
            new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP);
    private final Shader levelBubble = new RadialGradient(-7, -9, 36,
            new int[]{0xffedfff5, 0xff9bf6d7, 0xff42b291},
            new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP);
    private final Shader bezel = new LinearGradient(0, -150, 0, 150,
            0xff405b68, 0xff1a2a37, Shader.TileMode.CLAMP);

    private boolean hasReading;
    private boolean inLevel;
    private float bubbleX;
    private float bubbleY;

    BubbleView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void setReading(float x, float y, boolean level) {
        if (hasReading && bubbleX == x && bubbleY == y && inLevel == level) {
            return;
        }
        hasReading = true;
        bubbleX = x;
        bubbleY = y;
        inLevel = level;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float maxDiameter = 400 * getResources().getDisplayMetrics().density;
        float size = Math.min(maxDiameter, Math.min(getWidth(), getHeight()));
        if (size <= 0) {
            return;
        }

        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        canvas.scale(size / 326f, size / 326f);

        fill(canvas, 0, 4, 150, 0xff090f17);
        shade(canvas, 149, bezel);
        fill(canvas, 0, 0, 146, 0xff15232f);
        ring(canvas, 137, 1, 0xff354d59);
        shade(canvas, 127, dial);
        ring(canvas, 127, 1f, 0xff416571);
        drawTicks(canvas);

        ring(canvas, 85, 1f, 0xff31515b);
        ring(canvas, 55, 1f, 0xff385d65);
        ring(canvas, 28, inLevel ? 1.8f : 1.2f, inLevel ? 0xff72dfbc : 0xff638e93);

        paint.setStrokeWidth(1f);
        paint.setColor(0xff3d656d);
        canvas.drawLine(-112, 0, -31, 0, paint);
        canvas.drawLine(31, 0, 112, 0, paint);
        canvas.drawLine(0, -112, 0, -31, paint);
        canvas.drawLine(0, 31, 0, 112, paint);
        fill(canvas, 0, 0, 2, 0xff638e93);

        if (hasReading) {
            drawBubble(canvas);
        }
        canvas.restore();
    }

    private void drawTicks(Canvas canvas) {
        canvas.save();
        for (int tick = 0; tick < 48; tick++) {
            boolean cardinal = tick % 12 == 0;
            boolean major = tick % 4 == 0;
            paint.setColor(cardinal ? 0xff99dbce : major ? 0xff638d95 : 0xff3d5d68);
            paint.setStrokeWidth(cardinal ? 2.2f : 1.1f);
            canvas.drawLine(0, -133, 0, cardinal ? -114 : major ? -119 : -124, paint);
            canvas.rotate(7.5f);
        }
        canvas.restore();
    }

    private void drawBubble(Canvas canvas) {
        canvas.save();
        canvas.translate(bubbleX * BUBBLE_TRAVEL, bubbleY * BUBBLE_TRAVEL);
        fill(canvas, 0, 3, 24, 0x66040d14);
        fill(canvas, 0, 0, 24, inLevel ? 0x4267e9bc : 0x334a8f8e);
        shade(canvas, BUBBLE_RADIUS, inLevel ? levelBubble : idleBubble);
        ring(canvas, BUBBLE_RADIUS, 1.2f, 0xffd0fff2);
        paint.setColor(0x9cffffff);
        canvas.drawOval(-13, -13, -2, -8, paint);
        canvas.restore();
    }

    private void fill(Canvas canvas, float x, float y, float radius, int color) {
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }

    private void ring(Canvas canvas, float radius, float width, int color) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        canvas.drawCircle(0, 0, radius, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void shade(Canvas canvas, float radius, Shader shader) {
        paint.setColor(Color.WHITE);
        paint.setShader(shader);
        canvas.drawCircle(0, 0, radius, paint);
        paint.setShader(null);
    }
}
