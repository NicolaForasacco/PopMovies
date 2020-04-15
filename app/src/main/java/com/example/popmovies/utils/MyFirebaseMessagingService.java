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
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import androidx.annotation.NonNull;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private SQLiteHandler db;
    private PreferencesManager pref;

    private static final String TAG = "FIREBASE";

    public MyFirebaseMessagingService() {
        db = new SQLiteHandler(App.getContext());
        pref = new PreferencesManager(App.getContext());
    }

    @Override
    public void onNewToken(String token) {
        Log.d(TAG, "Refreshed token: " + token);
        sendRegistrationToServer(token);
    }

    private void sendRegistrationToServer(String token) {
        UserItem user = db.getUserDetails(pref.loggedUser());
        if (user != null) {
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
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            String type = remoteMessage.getData().get("type");

            try {
                switch (type) {
                    case "follow":
                        followNotification(remoteMessage.getData());
                        break;
                    case "like":
                        likeNotification(remoteMessage.getData());
                        break;
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error while reading json for user notification");
            }
        }

        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
        }
    }

    private void followNotification(Map<String,String> data) throws JSONException {
        if (!pref.canNotifyFollow())
            return;

        String title = App.getContext().getString(R.string.follow_notification_title),
        content = App.getContext().getString(R.string.follow_notification_content),
        channelName = App.getContext().getString(R.string.follow_channel_name),
        channelDescription = App.getContext().getString(R.string.follow_channel_description);

        String json = data.get("user");
        UserItem user = new UserItem(new JSONObject(json));

        Intent intent = new Intent(App.getContext(), UserActivity.class);
        intent.putExtra(App.getContext().getString(R.string.user), user);

        Notification notification = new Notification(title, user.getName() + " " + content);
        notification.setChannel(channelName, channelDescription);
        notification.setIntent(intent);
        notification.send();
    }

    private void likeNotification(Map<String,String> data) throws JSONException {
        if (!pref.canNotifyLike())
            return;

        String title = App.getContext().getString(R.string.like_notification_title),
        content = App.getContext().getString(R.string.like_notification_content),
        channelName = App.getContext().getString(R.string.like_channel_name),
        channelDescription = App.getContext().getString(R.string.like_channel_description);

        String jsonUser = data.get("user");
        UserItem user = new UserItem(new JSONObject(jsonUser));
        Intent intent = new Intent(App.getContext(), UserActivity.class);
        intent.putExtra(App.getContext().getString(R.string.user), user);

        String jsonMovie = data.get("movie");
        MovieItem movie = new MovieItem(new JSONObject(jsonMovie));

        Notification notification = new Notification(title, user.getName() + " " + content + " " + movie.getTitle());
        notification.setChannel(channelName, channelDescription);
        notification.setIntent(intent);
        notification.send();
    }
}
