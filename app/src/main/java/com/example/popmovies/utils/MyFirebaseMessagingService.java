package com.example.popmovies.utils;

import android.content.Intent;
import android.nfc.Tag;
import android.util.JsonReader;
import android.util.Log;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.activity.UserActivity;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.annotation.NonNull;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = "FIREBASE";

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);
        sendRegistrationToServer(token);
    }

    private void sendRegistrationToServer(String token) {
        SQLiteHandler db = new SQLiteHandler(App.getContext());
        PreferencesManager pref = new PreferencesManager(App.getContext());
        UserItem user = db.getUserDetails(pref.loggedUser());
        user.setFirebaseToken(token);


        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "Token sent to server");
            }
        };
        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d(TAG, "Error while sending token to server");
            }
        };

        try {
            ServerManager.updateUser(user, success, error);
        } catch (JSONException e) {
            Log.d(TAG, "Error while converting user to json");
        }
    }

    public static void requestToken() {
        FirebaseInstanceId.getInstance().getInstanceId()
                .addOnCompleteListener(new OnCompleteListener<InstanceIdResult>() {
                    @Override
                    public void onComplete(@NonNull Task<InstanceIdResult> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "getInstanceId failed", task.getException());
                            return;
                        }

                        // Get new Instance ID token
                        String token = task.getResult().getToken();
                        new MyFirebaseMessagingService().onNewToken(token);
                    }
                });
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {

        // TODO(developer): Handle FCM messages here.
        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            try {
                String json = remoteMessage.getData().get("user");
                UserItem user = new UserItem(new JSONObject(json));

                Intent intent = new Intent(App.getContext(), UserActivity.class);
                intent.putExtra(App.getContext().getString(R.string.user), user);

                String type = remoteMessage.getData().get("type");
                String title, content, channelName, channelDescription;
                if (type.equals("follow")) {
                    title = App.getContext().getString(R.string.follow_notification_title);
                    content = App.getContext().getString(R.string.follow_notification_content);
                    channelName = App.getContext().getString(R.string.follow_channel_name);
                    channelDescription = App.getContext().getString(R.string.follow_channel_description);
                } else {
                    title = App.getContext().getString(R.string.like_notification_title);
                    content = App.getContext().getString(R.string.like_notification_content);
                    channelName = App.getContext().getString(R.string.like_channel_name);
                    channelDescription = App.getContext().getString(R.string.like_channel_description);
                }

                Notification notification = new Notification(title, user.getName() + " " + content);
                notification.setChannel(channelName, channelDescription);
                notification.setIntent(intent);
                notification.send();
            } catch (JSONException e) {
                Log.e(TAG, "Error while reading json for user notification");
            }



            if (/* Check if data needs to be processed by long running job */ true) {
                // For long-running tasks (10 seconds or more) use WorkManager.
                // scheduleJob();
            } else {
                // Handle message within 10 seconds
                // handleNow();
            }

        }

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
        }

        // Also if you intend on generating your own notifications as a result of a received FCM
        // message, here is where that should be initiated. See sendNotification method below.
    }
}
