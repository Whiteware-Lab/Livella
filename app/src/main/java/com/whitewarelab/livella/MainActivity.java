package com.whitewarelab.livella;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class MainActivity extends Activity implements SensorEventListener {
    private static final int BACKGROUND = Color.rgb(13, 20, 28);
    private static final int FOREGROUND = Color.rgb(240, 248, 248);
    private static final int MUTED = Color.rgb(153, 175, 188);
    private static final int MINT = Color.rgb(153, 246, 216);
    private static final float LEVEL_TOLERANCE = 0.5f;
    private static final double FILTER_TIME_SECONDS = 0.12;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private BubbleView bubble;
    private TextView angle;
    private TextView status;
    private TextView horizontal;
    private TextView vertical;
    private long lastTimestamp;
    private float gravityX;
    private float gravityY;
    private float gravityZ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        sensorManager = getSystemService(SensorManager.class);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        setContentView(createScreen());
        if (!BuildConfig.DEBUG) {
            AppUpdate.check(this);
        }
    }

    private View createScreen() {
        boolean landscape = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        LinearLayout root = column();
        root.setBackgroundColor(BACKGROUND);
        root.setPadding(dp(20), dp(12), dp(20), dp(12));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left + dp(20), bars.top + dp(12),
                        bars.right + dp(20), bars.bottom + dp(12));
                return insets;
            });
        }

        TextView title = label(landscape ? 19 : 23, FOREGROUND, true);
        title.setText(R.string.app_name);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            title.setAccessibilityHeading(true);
        }
        root.addView(title);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(-1, 0, 1);
        contentParams.topMargin = dp(8);
        root.addView(content, contentParams);

        LinearLayout readout = column();
        readout.setGravity(Gravity.CENTER);
        readout.setPadding(0, dp(6), 0, dp(4));
        TextView caption = label(14, MUTED, true);
        caption.setText(R.string.angle_label);
        readout.addView(caption);

        angle = label(landscape ? 48 : 64, FOREGROUND, false);
        angle.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        angle.setFontFeatureSettings("tnum");
        angle.setText(R.string.empty_angle);
        readout.addView(angle);

        status = label(13, MINT, true);
        status.setPadding(dp(13), dp(6), dp(13), dp(6));
        status.setBackground(panel(0xff18342f, 0xff28564b, 20));
        status.setText(R.string.status_waiting);
        readout.addView(status);

        bubble = new BubbleView(this);
        LinearLayout details = column();
        details.setGravity(Gravity.CENTER);
        LinearLayout axes = new LinearLayout(this);
        horizontal = addAxis(axes, R.string.axis_horizontal, 0);
        vertical = addAxis(axes, R.string.axis_vertical, dp(10));
        details.addView(axes, new LinearLayout.LayoutParams(-1, -2));

        TextView hint = label(13, MUTED, false);
        hint.setText(R.string.surface_hint);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = dp(10);
        details.addView(hint, hintParams);

        if (landscape) {
            content.addView(bubble, new LinearLayout.LayoutParams(0, -1, 1));
            LinearLayout side = column();
            side.setGravity(Gravity.CENTER);
            side.addView(readout, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(-1, -2);
            detailsParams.topMargin = dp(12);
            side.addView(details, detailsParams);
            content.addView(side, new LinearLayout.LayoutParams(0, -1, 1));
        } else {
            content.addView(readout, new LinearLayout.LayoutParams(-1, -2));
            content.addView(bubble, new LinearLayout.LayoutParams(-1, 0, 1));
            content.addView(details, new LinearLayout.LayoutParams(-1, -2));
        }
        return root;
    }

    private TextView addAxis(LinearLayout axes, int name, int margin) {
        LinearLayout tile = column();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(8), dp(9), dp(8), dp(9));
        tile.setBackground(panel(0xff15222d, 0xff273b4a, 14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        params.leftMargin = margin;
        axes.addView(tile, params);

        TextView axisName = label(13, MUTED, false);
        axisName.setText(name);
        tile.addView(axisName);

        TextView value = label(22, FOREGROUND, true);
        value.setFontFeatureSettings("tnum");
        value.setText(R.string.empty_angle);
        tile.addView(value);
        return value;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView label(int size, int color, boolean medium) {
        TextView label = new TextView(this);
        label.setGravity(Gravity.CENTER);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif",
                Typeface.NORMAL));
        return label;
    }

    private GradientDrawable panel(int color, int border, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setStroke(dp(1), border);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onResume() {
        super.onResume();
        lastTimestamp = 0;
        if (accelerometer == null || !sensorManager.registerListener(
                this, accelerometer, SensorManager.SENSOR_DELAY_GAME)) {
            status.setText(R.string.status_missing);
        }
    }

    @Override
    protected void onPause() {
        sensorManager.unregisterListener(this);
        super.onPause();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float weight = lastTimestamp == 0 ? 1f
                : (float) -Math.expm1(-(event.timestamp - lastTimestamp) * 1e-9
                        / FILTER_TIME_SECONDS);
        lastTimestamp = event.timestamp;
        gravityX += (event.values[0] - gravityX) * weight;
        gravityY += (event.values[1] - gravityY) * weight;
        gravityZ += (event.values[2] - gravityZ) * weight;

        float x = gravityX;
        float y = gravityY;
        switch (displayRotation()) {
            case Surface.ROTATION_90:
                x = gravityY;
                y = -gravityX;
                break;
            case Surface.ROTATION_180:
                x = -gravityX;
                y = -gravityY;
                break;
            case Surface.ROTATION_270:
                x = -gravityY;
                y = gravityX;
                break;
            default:
                break;
        }

        double planar = Math.hypot(x, y);
        if (Math.hypot(planar, gravityZ) < 0.5) {
            return;
        }
        double degrees = Math.toDegrees(Math.atan2(planar, Math.abs(gravityZ)));
        boolean inLevel = degrees < LEVEL_TOLERANCE;
        double travel = Math.min(degrees / 18, 1);
        float bubbleX = planar == 0 ? 0 : (float) (x / planar * travel);
        float bubbleY = planar == 0 ? 0 : (float) (-y / planar * travel);
        bubble.setReading(bubbleX, bubbleY, inLevel);
        showText(angle, getString(R.string.angle_format, degrees));
        showText(horizontal, axisAngle(x, y, gravityZ));
        showText(vertical, axisAngle(y, x, gravityZ));
        showText(status, getString(inLevel ? R.string.status_level : R.string.status_tilted));
    }

    @SuppressWarnings("deprecation")
    private int displayRotation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && getDisplay() != null) {
            return getDisplay().getRotation();
        }
        return getWindowManager().getDefaultDisplay().getRotation();
    }

    private String axisAngle(float component, float other, float z) {
        double degrees = Math.toDegrees(Math.atan2(component, Math.hypot(other, z)));
        return Math.abs(degrees) < 0.05 ? getString(R.string.angle_format, 0.0)
                : getString(R.string.axis_format, degrees);
    }

    private void showText(TextView view, String text) {
        if (!text.contentEquals(view.getText())) {
            view.setText(text);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
