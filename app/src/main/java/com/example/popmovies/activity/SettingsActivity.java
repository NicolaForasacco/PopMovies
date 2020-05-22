package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


import android.os.Bundle;

import com.example.popmovies.R;
import com.example.popmovies.fragment.SettingsFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.utils.LocationNotificationManager;
import com.example.popmovies.utils.PermissionController;

/**
 * Activity containing the settings fragment
 */
public class SettingsActivity extends AppCompatActivity  {

    public PreferencesManager pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(getString(R.string.action_settings));
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        pref = new PreferencesManager(getApplicationContext());
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.preferenceContainer, new SettingsFragment())
                .commit();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (PermissionController.isFineLocationPermissionGranted())
            LocationNotificationManager.init();
        else
            pref.setLocationNotifications(false);
    }
}
