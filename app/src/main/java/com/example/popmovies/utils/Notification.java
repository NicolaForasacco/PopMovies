package com.example.popmovies.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;

import com.example.popmovies.R;
import com.example.popmovies.activity.MainActivity;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

// TODO modificare questa "api"
public class Notification {
    public void send(CharSequence channelName, String channelDescription, String title, String text, int id, Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String description = channelDescription;
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel((String) channelName, channelName, importance);
            channel.setDescription(description);

            NotificationManager manager = App.getContext().getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(App.getContext(), (String) channelName)
                .setSmallIcon(R.drawable.ic_notification_icon)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(notificationIntent(PendingIntent.FLAG_CANCEL_CURRENT, intent));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            builder.setColor(App.getContext().getColor(R.color.colorPrimary));

        NotificationManagerCompat manager = NotificationManagerCompat.from(App.getContext());
        manager.notify(id, builder.build());
    }

    private PendingIntent notificationIntent(int flags, Intent notificationIntent) {
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP); // Così non dovrebbe creare una nuova activity se c'è già
        return PendingIntent.getActivity(App.getContext(), 0, notificationIntent, flags);
    }
}
