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
import android.graphics.Color;
import android.location.Location;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.activity.MainActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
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

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class GeofenceManager extends BroadcastReceiver implements Response.Listener<JSONArray>, Response.ErrorListener {

    public static final int DEFAULT_RADIUS_IN_METERS = 100;
    public static final int DEFAULT_DWELL_TIME_IN_MINUTES = 60;
    private static final String TAG = "GeofenceManager";
    private static Activity activity;

    public static void init(Activity activity) {
        GeofenceManager.activity = activity;

        if (!hasPermission())
            askPermission();

        if (hasPermission()) {
            LocationServices.getFusedLocationProviderClient(App.getContext())
                    .getLastLocation()
                    .addOnSuccessListener(new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            double lat = location.getLatitude(), log = location.getLongitude();
                            ServerManager.cinemas(lat, log, new GeofenceManager(), new GeofenceManager());
                        }
                    });
        }
    }

    // Legge la risposta ricevuta dal server e crea i vari Geofence
    private static ArrayList<Geofence> parseLocations(JSONArray array) {
        ArrayList<Geofence> geofences = new ArrayList<>();
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject location = array.getJSONObject(i);
                geofences.add(buildGeofence(location.getDouble("lat"), location.getDouble("log")));
            }
        } catch (JSONException e) {
            Log.e(TAG, e.getMessage());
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
        builder.setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER | GeofencingRequest.INITIAL_TRIGGER_DWELL);
        builder.addGeofences(geofences);
        return builder.build();
    }

    // Istanzia l'intent per rispondere al Broadcast
    private static PendingIntent buildIntent() {
        Intent intent = new Intent(App.getContext(), GeofenceManager.class);
        return PendingIntent.getBroadcast(App.getContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
    }

    // Controlla se sono stati dati i permessi per accedere alla posizione
    private static Boolean hasPermission() {
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    // Chiede i permessi
    private static void askPermission() {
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
            List<Geofence> geofences = geofencingEvent.getTriggeringGeofences();
            sendNotification(geofences.get(0).getRequestId());
        }
    }

    // Manda una notifica standard per ogni cinema
    private void sendNotification(String id) {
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
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            builder.setColor(App.getContext().getColor(R.color.colorPrimary));

        NotificationManagerCompat manager = NotificationManagerCompat.from(App.getContext());
        manager.notify(id.hashCode(), builder.build());
    }

    // Handler per la risposta dal server con la lista dei cinema vicini
    @Override
    public void onResponse(JSONArray response) {
        OnSuccessListener<Void> success = new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                Log.d(TAG, "SUCCESS");
            }
        };

        OnFailureListener failure = new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, e.getMessage());
            }
        };

        // imposta le geofence
        ArrayList<Geofence> geofences = parseLocations(response);
        GeofencingRequest request = buildRequest(geofences);
        PendingIntent pendingIntent = buildIntent();
        GeofencingClient geofencingClient = LocationServices.getGeofencingClient(GeofenceManager.this.activity);
        geofencingClient.addGeofences(request, pendingIntent)
                .addOnSuccessListener(success)
                .addOnFailureListener(failure);
    }

    @Override
    public void onErrorResponse(VolleyError error) {
        Log.e(TAG, error.getMessage());
    }
}
