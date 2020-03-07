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

public class LocationNotificationManager extends BroadcastReceiver implements Response.Listener<JSONArray>, Response.ErrorListener {

    private static final int DEFAULT_RADIUS_IN_METERS = 100;
    private static final int DEFAULT_DWELL_TIME_IN_MINUTES = 60;
    private static final String TAG = "LocationNotificationManager";
    private static final String NOTIFICATION_ID = "CinemaNotification";
    private static final PreferencesManager pref = new PreferencesManager(App.getContext());

    public static void init() {
        if (hasPermission()) {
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

    // Legge la risposta ricevuta dal server e crea i vari Geofence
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

    // Costruisce un Geofence a partire da una coppia di coordinate e dalle impostazioni dell'istanza
    private static Geofence buildGeofence(double lat, double log) {
        return new Geofence.Builder()
                .setRequestId("@" + lat + "," + log)
                .setCircularRegion(lat, log, DEFAULT_RADIUS_IN_METERS)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_DWELL | Geofence.GEOFENCE_TRANSITION_EXIT)
                .setLoiteringDelay(DEFAULT_DWELL_TIME_IN_MINUTES * 60 * 1000)
                .build();
    }

    private static GeofencingRequest buildRequest(ArrayList<Geofence> geofences) {
        GeofencingRequest.Builder builder = new GeofencingRequest.Builder();
        builder.setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER | GeofencingRequest.INITIAL_TRIGGER_DWELL); // | GeofencingRequest.INITIAL_TRIGGER_EXIT);
        builder.addGeofences(geofences);
        return builder.build();
    }

    // Istanzia l'intent per rispondere al Broadcast
    private static PendingIntent buildIntent() {
        Intent intent = new Intent(App.getContext(), LocationNotificationManager.class);
        return PendingIntent.getBroadcast(App.getContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
    }

    // Controlla se sono stati dati i permessi per accedere alla posizione
    public static Boolean hasPermission() {
        return ContextCompat.checkSelfPermission(App.getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    // Chiede i permessi
    public static void askPermission(Activity activity) {
        // show permission rationale
        ActivityCompat.requestPermissions(activity, new String[] {Manifest.permission.ACCESS_FINE_LOCATION}, 1); // TODO questo uno solo soletto non va bene
    }

    // Handler del messaggio di Broadcast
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

    private PendingIntent notificationIntent(int flags) {
        Intent notificationIntent = new Intent(App.getContext(), MainActivity.class); // TODO magari un'altra activity(?)
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP); // Così non dovrebbe creare una nuova activity se c'è già
        return PendingIntent.getActivity(App.getContext(), 0, notificationIntent, flags);
    }

    // Manda una notifica standard per ogni cinema
    private void sendNotification() {
        CharSequence name = App.getContext().getString(R.string.app_name);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String description = "On location reminder";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel((String) name, name, importance);
            channel.setDescription(description);

            NotificationManager manager = App.getContext().getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(App.getContext(), (String) name)
                .setSmallIcon(R.drawable.ic_notification_icon)
                .setContentTitle("Have you been to the cinema recently?")
                .setContentText("If you saw something interesting maybe you would like to share your thoughts about it")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(notificationIntent(0));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            builder.setColor(App.getContext().getColor(R.color.colorPrimary));

        NotificationManagerCompat manager = NotificationManagerCompat.from(App.getContext());
        manager.notify(NOTIFICATION_ID.hashCode(), builder.build());
    }

    // Handler per la risposta dal server con la lista dei cinema vicini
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
        Log.e(TAG, error.getMessage());
    }
}
