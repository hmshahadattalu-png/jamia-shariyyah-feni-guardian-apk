package com.jamiashariyyahfeni.parentapp;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public final class MadrasaMessagingService extends FirebaseMessagingService {
    @Override public void onMessageReceived(RemoteMessage message) {
        RemoteMessage.Notification notification = message.getNotification();
        String title = notification != null ? notification.getTitle() : message.getData().get("title");
        String body = notification != null ? notification.getBody() : message.getData().get("body");
        if (body != null && !body.isEmpty()) NotificationHelper.show(this, title != null ? title : "জামিয়া শারইয়্যাহ ফেনী", body);
    }
}


