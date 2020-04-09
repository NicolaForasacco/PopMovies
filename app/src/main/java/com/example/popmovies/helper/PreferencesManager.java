package com.example.popmovies.helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.popmovies.R;
import com.google.android.gms.location.Geofence;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceDataStore;

public class PreferencesManager extends PreferenceDataStore {

    private final SharedPreferences sharedPref;
    private final SharedPreferences.Editor editor;
    private final Context context;

    public PreferencesManager(Context ctx) {
        context = ctx;
        sharedPref = context.getSharedPreferences(context.getResources().getString(R.string.PopMoviesPrefKey), Context.MODE_PRIVATE);
        editor = sharedPref.edit();
    }

    public void setLogin(int uid, boolean isLoggedIn) {

        editor.putBoolean(context.getResources().getString(R.string.isLoggedInKey), isLoggedIn);
        editor.putInt(context.getResources().getString(R.string.userIdKey), uid);
        editor.commit();
        return;
    }

    public void logout() {
        editor.clear().commit();
        return;
    }

    public boolean isLoggedIn(){
        return sharedPref.getBoolean(context.getResources().getString(R.string.isLoggedInKey), false);
    }

    public int loggedUser(){
        return sharedPref.getInt(context.getResources().getString(R.string.userIdKey), -1);
    }

    public boolean wantsLocationNotifications() {
        return sharedPref.getBoolean(context.getResources().getString(R.string.wantLocationNotificationsKey), false);
    }

    public void setLocationNotifications(boolean b) {
        editor.putBoolean(context.getResources().getString(R.string.wantLocationNotificationsKey), b);
        editor.commit();
    }

    public List<String> getGeofencesIds() {
        HashSet<String> set = (HashSet<String>) sharedPref.getStringSet(context.getResources().getString(R.string.geofencesIdsKey), new HashSet<String>());
        return new ArrayList<String>(set);
    }

    public void setGeofencesIds(ArrayList<Geofence> geofences) {
        HashSet<String> ids = new HashSet<>();
        for (Geofence g : geofences)
            ids.add(g.getRequestId());

        editor.putStringSet(context.getResources().getString(R.string.geofencesIdsKey), ids);
        editor.commit();
    }

    public boolean skipReview(){
        return sharedPref.getBoolean(context.getResources().getString(R.string.skipReviewKey),false);
    }

    public void setSkipReview(boolean b){
        editor.putBoolean(context.getResources().getString(R.string.skipReviewKey), b);
        editor.commit();
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return sharedPref.getBoolean(key, defValue);
    }

    @Override
    public void putBoolean(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.commit();
    }

    @Override
    public void putInt(String key, int value) {
        editor.putInt(key,value);
        editor.commit();
    }

    @Override
    public int getInt(String key, int defValue) {
        return sharedPref.getInt(key, defValue);
    }

    @Override
    public void putString(String key, @Nullable String value) {
        editor.putString(key,value);
        editor.commit();
    }

    @Nullable
    @Override
    public String getString(String key, @Nullable String defValue) {
        return sharedPref.getString(key,defValue);
    }

    public int getGridDim(){
        return Integer.parseInt(sharedPref.getString(context.getResources().getString(R.string.gridDim),"3"));
    }

    public boolean canNotifyFollow() {
        return sharedPref.getBoolean(context.getResources().getString(R.string.follow_notification_setting_key), true);
    }

    public boolean canNotifyLike() {
        return sharedPref.getBoolean(context.getResources().getString(R.string.like_notification_setting_key), true);
    }
}
