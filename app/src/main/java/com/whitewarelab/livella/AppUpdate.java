package com.whitewarelab.livella;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

final class AppUpdate {
    private static final String RELEASE_PAGE = "https://github.com/Whiteware-Lab/Livella/releases/latest";
    private static final String UPDATE_FEED =
            "https://github.com/Whiteware-Lab/Livella/releases/latest/download/livella-update.json";
    private static final int TIMEOUT_MS = 4000;
    private static final int MAX_FEED_BYTES = 4096;

    private AppUpdate() {
    }

    static void check(Activity activity) {
        new Thread(() -> {
            try {
                String version = fetchNewerVersion();
                if (version != null) {
                    activity.runOnUiThread(() -> offerDownload(activity, version));
                }
            } catch (IOException | JSONException ignored) {
                // Offline launches still open the level immediately.
            }
        }, "Livella update check").start();
    }

    private static String fetchNewerVersion() throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(UPDATE_FEED).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setUseCaches(false);
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream body = new ByteArrayOutputStream();
                byte[] buffer = new byte[512];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (body.size() + count > MAX_FEED_BYTES) {
                        return null;
                    }
                    body.write(buffer, 0, count);
                }
                JSONObject feed = new JSONObject(new String(body.toByteArray(), StandardCharsets.UTF_8));
                String name = feed.getString("versionName");
                return feed.getLong("versionCode") > BuildConfig.VERSION_CODE
                        && name.matches("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}") ? name : null;
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void offerDownload(Activity activity, String version) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(R.string.update_title)
                .setMessage(activity.getString(R.string.update_message, version))
                .setNegativeButton(R.string.update_later, null)
                .setPositiveButton(R.string.update_open, (dialog, which) -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(RELEASE_PAGE)));
                    } catch (ActivityNotFoundException ignored) {
                        Toast.makeText(activity, R.string.update_open_error, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
