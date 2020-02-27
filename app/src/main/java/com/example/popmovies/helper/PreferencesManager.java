package com.example.popmovies.helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.popmovies.R;

public class PreferencesManager {

    private final SharedPreferences sharedPref;
    private final SharedPreferences.Editor editor;
    private final Context context;

    public PreferencesManager(Context ctx){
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
        return sharedPref.getBoolean("locationNotifications", false);
    }

    public void setLocationNotifications(boolean b) {
        editor.putBoolean("locationNotifications", b);
        editor.commit();
    }
}
