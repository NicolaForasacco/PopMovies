package com.example.popmovies.utils;

import android.app.Application;
import android.content.Context;

public class App extends Application {
    private static App mInstance;

    public static App getInstance() {
        return mInstance;
    }

    public static Context getContext(){
        return mInstance;
    }

    @Override
    public void onCreate() {
        mInstance = this;
        super.onCreate();
    }
}
