package com.jamiashariyyahfeni.parentapp;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public final class NotificationHelper {
    private static final String CHANNEL = "madrasa_announcements";
    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, "মাদ্রাসার নোটিশ", NotificationManager.IMPORTANCE_DEFAULT));
        }
    }
    public static void show(Context context, String title, String body) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        createChannel(context);
        Intent intent = new Intent(context, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent open = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
        builder.setSmallIcon(R.drawable.ic_notification).setContentTitle(title).setContentText(body)
            .setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true);
        context.getSystemService(NotificationManager.class).notify((int)(System.currentTimeMillis() & 0x7fffffff), builder.build());
    }
}


