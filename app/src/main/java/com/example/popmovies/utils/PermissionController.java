package com.example.popmovies.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;

public final class PermissionController {

    public static boolean isReadStoragePermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23)
            return App.getContext().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        else {
            return true;
        }
    }

    public static void askReadStoragePermission(Activity activity) {
        ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 3);
    }
}
