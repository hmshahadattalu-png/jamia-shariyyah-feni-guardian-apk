package com.jamiashariyyahfeni.parentapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Shows a release notice without blocking the portal while offline. */
final class AppUpdateNotice {
    private static final String LATEST =
            "https://api.github.com/repos/hmshahadattalu-png/jamia-shariyyah-feni-guardian-apk/releases/latest";
    private static final String DOWNLOAD =
            "https://github.com/hmshahadattalu-png/jamia-shariyyah-feni-guardian-apk/releases/latest/download/Shariyyah-Guardian.apk";

    private AppUpdateNotice() {}

    static void check(Activity activity, LinearLayout screen) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                String installed = activity.getPackageManager()
                        .getPackageInfo(activity.getPackageName(), 0).versionName;
                connection = (HttpURLConnection) new URL(LATEST).openConnection();
                connection.setConnectTimeout(7000);
                connection.setReadTimeout(7000);
                connection.setRequestProperty("Accept", "application/vnd.github+json");
                connection.setRequestProperty("User-Agent", "Shariyyah-Guardian");
                if (connection.getResponseCode() != 200) return;
                StringBuilder json = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null && json.length() < 100000) {
                        json.append(line).append('\n');
                    }
                }
                JSONObject release = new JSONObject(json.toString());
                String tag = release.optString("tag_name", "");
                if (!isNewer(tag, installed) || !hasApk(release.optJSONArray("assets"))) return;
                String notes = release.optString("body", "").trim();
                if (notes.length() > 2000) notes = notes.substring(0, 2000) + "…";
                final String releaseNotes = notes;
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        show(activity, screen, tag, releaseNotes);
                    }
                });
            } catch (Exception ignored) {
                // The portal remains usable if GitHub or the network is unavailable.
            } finally {
                if (connection != null) connection.disconnect();
            }
        }, "release-notice").start();
    }

    private static boolean hasApk(JSONArray assets) {
        if (assets == null) return false;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.optJSONObject(i);
            if (asset != null && "Shariyyah-Guardian.apk".equals(asset.optString("name"))
                    && "uploaded".equals(asset.optString("state"))) return true;
        }
        return false;
    }

    // Compare numeric release tags such as v1.0.10 and v1.0.4.
    static boolean isNewer(String candidate, String installed) {
        if (candidate == null || installed == null) return false;
        String a = candidate.replaceFirst("^[vV]", "");
        String b = installed.replaceFirst("^[vV]", "");
        if (!a.matches("[0-9]+(\\.[0-9]+)*") || !b.matches("[0-9]+(\\.[0-9]+)*")) return false;
        String[] left = a.split("\\.");
        String[] right = b.split("\\.");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            java.math.BigInteger x = i < left.length ? new java.math.BigInteger(left[i]) : java.math.BigInteger.ZERO;
            java.math.BigInteger y = i < right.length ? new java.math.BigInteger(right[i]) : java.math.BigInteger.ZERO;
            int comparison = x.compareTo(y);
            if (comparison != 0) return comparison > 0;
        }
        return false;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private static void show(Activity activity, LinearLayout screen, String tag, String notes) {
        LinearLayout banner = new LinearLayout(activity);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 12));
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(0, 88, 69), Color.rgb(0, 125, 94)});
        background.setCornerRadius(dp(activity, 14));
        banner.setBackground(background);
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        int margin = dp(activity, 10);
        bannerParams.setMargins(margin, margin, margin, 0);
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText("নতুন আপডেট এসেছে");
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        labels.addView(title);
        TextView subtitle = new TextView(activity);
        subtitle.setText("Shariyyah " + tag + " · আপডেট দেখতে চাপুন");
        subtitle.setTextColor(Color.rgb(223, 250, 237));
        subtitle.setTextSize(13);
        labels.addView(subtitle);
        banner.addView(labels, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView arrow = new TextView(activity);
        arrow.setText("›");
        arrow.setTextSize(28);
        arrow.setTextColor(Color.WHITE);
        banner.addView(arrow);
        banner.setOnClickListener(v -> {
            String message = notes.isEmpty() ? "অ্যাপের নতুন সংস্করণ পাওয়া গেছে।" : notes;
            new AlertDialog.Builder(activity)
                    .setTitle("Shariyyah " + tag)
                    .setMessage(message)
                    .setPositiveButton("এখনই আপডেট করুন", (dialog, which) -> {
                        try {
                            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD)));
                        } catch (ActivityNotFoundException exception) {
                            Toast.makeText(activity, "ডাউনলোডের জন্য ব্রাউজার পাওয়া যায়নি।", Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("পরে", null)
                    .show();
        });
        screen.addView(banner, 0, bannerParams);
    }
}
