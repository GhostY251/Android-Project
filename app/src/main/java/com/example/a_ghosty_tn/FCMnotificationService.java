package com.example.a_ghosty_tn;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class FCMnotificationService extends FirebaseMessagingService {
    private static final String FCM_TOKEN_PREF = "FCM_TOKEN";
    private static final String FCM_TOKEN_KEY = "fcm";
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);

        // Save the FCM token to shared preferences
        SharedPreferences sharedPrefFCM = getSharedPreferences(FCM_TOKEN_PREF, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPrefFCM.edit();
        editor.putString(FCM_TOKEN_KEY, token);
        editor.apply();
    }
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        try {
            // Check if the notification has a "type0" field
            if (remoteMessage.getData().containsKey("type")) {
                String type = remoteMessage.getData().get("type");
                if (type != null) {
                    // Check the type of the notification
                    if (type.equals("fire_detected")) {
                        // Display the notification for fire detection
                        showNotification("Fire Detected", "A fire has been detected!");
                    } else if (type.equals("gaz_detected")) {
                        // Display the notification for gas detection
                        showNotification("Gas Detected", "A gas leak has been detected!");
                    }
                }
            }
            else {
                Log.e("MyFirebaseMessagingService", "Notification payload does not contain 'type' field");
            }
        } catch (Exception e) {
            Log.e("MyFirebaseMessagingService", "Error handling notification", e);
        }
    }


    /*private void sendNotification(String title, String messageBody) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT);

        String channelId = "your_channel_id";
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_baseline_notification_important_24)
                        .setContentTitle(title)
                        .setContentText(messageBody)
                        .setAutoCancel(true)
                        .setSound(defaultSoundUri)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Create Notification Channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId,
                    "Channel human readable title",
                    NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify(0, notificationBuilder.build());
    }*/








    private void showNotification(String title, String body) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Create a notification channel for Android Oreo and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("1940", "GhostY", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "1940")
                .setSmallIcon(R.drawable.ic_baseline_notification_important_24) // Replace with your app's notification icon
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_MAX);

        // Show the notification
        notificationManager.notify(0, builder.build());
    }


    /*@SuppressLint("NewApi")
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        String title = remoteMessage.getNotification().getTitle();
        String text = remoteMessage.getNotification().getBody();
        String CHANNEL_ID = "MESSAGE";
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Message Notification",
                NotificationManager.IMPORTANCE_HIGH);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
        Notification.Builder notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setAutoCancel(true);
        NotificationManagerCompat.from(this).notify(1, notification.build());
        super.onMessageReceived(remoteMessage);
    }*/
}
