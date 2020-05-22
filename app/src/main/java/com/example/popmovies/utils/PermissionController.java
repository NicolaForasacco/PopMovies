package com.example.popmovies.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Helper class to check the app permission
 */
public final class PermissionController {

    public static final int ACCESS_FINE_LOCATION_CODE = 1;
    public static final int READ_EXTERNAL_STORAGE_CODE = 3;

    public static boolean isReadStoragePermissionGranted() {
        return isPermissionGranted(Manifest.permission.READ_EXTERNAL_STORAGE);
    }

    public static void askReadStoragePermission(Activity activity) {
        askPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE_CODE);
    }

    public static boolean isFineLocationPermissionGranted() {
        return isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION);
    }

    public static void askFineLocationPermission(Activity activity) {
        askPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION, ACCESS_FINE_LOCATION_CODE);
    }

    private static boolean isPermissionGranted(String permission) {
        if (Build.VERSION.SDK_INT >= 23)
            return App.getContext().checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
        else
            return true;
    }

    private static void askPermission(Activity activity, String permission, int requestCode) {
        ActivityCompat.requestPermissions(activity, new String[] {permission}, requestCode);
    }
}
