package com.example.popmovies.utils;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.util.Log;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.activity.MainActivity;
import com.example.popmovies.helper.PreferencesManager;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofenceStatusCodes;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingEvent;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/**
 * Manager for the notification based on the user location
 */
public class LocationNotificationManager extends BroadcastReceiver implements Response.Listener<JSONArray>, Response.ErrorListener {

    private static final int DEFAULT_RADIUS_IN_METERS = 100;
    private static final int DEFAULT_DWELL_TIME_IN_MINUTES = 60;
    private static final String TAG = "Location Notification";
    private static final String NOTIFICATION_ID = "CinemaNotification";
    private static final PreferencesManager pref = new PreferencesManager(App.getContext());

    public static void init() {
        if (PermissionController.isFineLocationPermissionGranted()) {
            LocationServices.getFusedLocationProviderClient(App.getContext())
                    .getLastLocation()
                    .addOnSuccessListener(new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            double lat = location.getLatitude(), log = location.getLongitude();
                            LocationNotificationManager instance = new LocationNotificationManager();
                            ServerManager.cinemas(lat, log, instance, instance);
                        }
                    });
        }
    }

    /**
     * Parse the server response and create the Geofence objects
     * @param response
     * @return
     */
    private static ArrayList<Geofence> parseLocations(JSONArray response) {
        ArrayList<Geofence> geofences = new ArrayList<>();

        for (int i = 0; i < response.length(); i++) {
            try {
                JSONObject position = response.getJSONObject(i);
                Geofence geofence = buildGeofence(position.getDouble("lat"), position.getDouble("log"));
                geofences.add(geofence);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        return geofences;
    }

    /**
     * Create a Geofence object from a pair of coordinates
     * @param lat
     * @param log
     * @return
     */
    private static Geofence buildGeofence(double lat, double log) {
        return new Geofence.Builder()
                .setRequestId("@" + lat + "," + log)
                .setCircularRegion(lat, log, DEFAULT_RADIUS_IN_METERS)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_DWELL | Geofence.GEOFENCE_TRANSITION_EXIT)
                .setLoiteringDelay(DEFAULT_DWELL_TIME_IN_MINUTES * 60 * 1000)
                .build();
    }

    /**
     * Build the GeofencingRequest from the Geofence objects
     * @param geofences
     * @return
     */
    private static GeofencingRequest buildRequest(ArrayList<Geofence> geofences) {
        GeofencingRequest.Builder builder = new GeofencingRequest.Builder();
        builder.setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER | GeofencingRequest.INITIAL_TRIGGER_DWELL); // | GeofencingRequest.INITIAL_TRIGGER_EXIT);
        builder.addGeofences(geofences);
        return builder.build();
    }

    /**
     * Create the intent called when the broadcast receive a response
     * @return
     */
    private static PendingIntent buildIntent() {
        Intent intent = new Intent(App.getContext(), LocationNotificationManager.class);
        return PendingIntent.getBroadcast(App.getContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /**
     * Handler of the broadcast message
     * @param context
     * @param intent
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        GeofencingEvent geofencingEvent = GeofencingEvent.fromIntent(intent);

        if (geofencingEvent.hasError()) {
            Log.e(TAG, GeofenceStatusCodes.getStatusCodeString(geofencingEvent.getErrorCode()));
            return;
        }

        int geofenceTransition = geofencingEvent.getGeofenceTransition();
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_DWELL) {
            sendNotification();
        }
    }

    private void sendNotification() {
        Notification notification = new Notification(App.getContext().getString(R.string.locationNotificationHead), App.getContext().getString(R.string.locationNotificationContent));
        notification.setChannel(App.getContext().getString(R.string.locationNotificationTitle), App.getContext().getString(R.string.locationNotificationChannelDescription));
        notification.setId(NOTIFICATION_ID.hashCode());
        notification.send();
    }

    /**
     * Handler for the server response with the list of nearby movie theaters
     * @param response
     */
    @Override
    public void onResponse(JSONArray response) {
        final ArrayList<Geofence> geofences = parseLocations(response);
        GeofencingRequest request = buildRequest(geofences);
        PendingIntent pendingIntent = buildIntent();
        GeofencingClient geofencingClient = LocationServices.getGeofencingClient(App.getContext());
        if (pref.getGeofencesIds().size() > 0)
            geofencingClient.removeGeofences(pref.getGeofencesIds());

        OnSuccessListener<Void> success = new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                pref.setGeofencesIds(geofences);
                Log.d(TAG, "SUCCESS");
            }
        };
        OnFailureListener failure = new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, e.getMessage());
            }
        };
        geofencingClient.addGeofences(request, pendingIntent)
                .addOnSuccessListener(success)
                .addOnFailureListener(failure);
    }

    @Override
    public void onErrorResponse(VolleyError error) {
        // Log.e(TAG, error.getMessage());
    }
}
