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
    private String mChannelName;
    private String mChannelDescription;
    private String mTitle;
    private String mContent;
    private int mId;
    private Intent mIntent;

    public Notification(String title, String content) {
        mChannelName = "Popmovies";
        mChannelDescription = "Popmovies' notification";
        mTitle = title;
        mContent = content;
        mId = mContent.hashCode();
        mIntent = new Intent(App.getContext(), MainActivity.class);
    }

    public void setChannel(String name, String description) {
        mChannelName = name;
        mChannelDescription = description;
    }

    public void setContent(String title, String text) {
        mTitle = title;
        mContent = text;
    }

    public void setIntent(Intent intent) {
        mIntent = intent;
    }

    public void setId(int id) {
        mId = id;
    }

    public void send() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String description = mChannelDescription;
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(mChannelName, mChannelName, importance);
            channel.setDescription(description);

            NotificationManager manager = App.getContext().getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(App.getContext(), mChannelName)
                .setSmallIcon(R.drawable.ic_notification_icon)
                .setContentTitle(mTitle)
                .setContentText(mContent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(notificationIntent(PendingIntent.FLAG_CANCEL_CURRENT, mIntent));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            builder.setColor(App.getContext().getColor(R.color.colorPrimary));

        NotificationManagerCompat manager = NotificationManagerCompat.from(App.getContext());
        manager.notify(mId, builder.build());
    }

    private PendingIntent notificationIntent(int flags, Intent notificationIntent) {
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP); // Così non dovrebbe creare una nuova activity se c'è già
        return PendingIntent.getActivity(App.getContext(), 0, notificationIntent, flags);
    }
}
