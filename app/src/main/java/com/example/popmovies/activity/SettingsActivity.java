package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat.OnRequestPermissionsResultCallback;

import android.os.Bundle;
import android.view.View;
import android.widget.Switch;

import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.utils.LocationNotificationManager;

public class SettingsActivity extends AppCompatActivity implements View.OnClickListener, OnRequestPermissionsResultCallback {

    private PreferencesManager pref;
    private ConstraintLayout notificationOption;
    private Switch notificationSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        notificationOption = findViewById(R.id.notificationOption);
        notificationSwitch = findViewById(R.id.notificationSwitch);

        pref = new PreferencesManager(getApplicationContext());
    }

    @Override
    public void onStart() {
        super.onStart();

        notificationOption.setOnClickListener(this);
        notificationSwitch.setOnClickListener(this);
        notificationSwitch.setChecked(pref.wantsLocationNotifications() && LocationNotificationManager.hasPermission());
    }

    @Override
    public void onClick(View v) {
        switch(v.getId()) {
            case R.id.notificationOption:
            case R.id.notificationSwitch:
                toggleLocationNotifications();
                break;
        }
    }

    private void toggleLocationNotifications() {
        if (pref.wantsLocationNotifications() && LocationNotificationManager.hasPermission()) {
            pref.setLocationNotifications(false);
            notificationSwitch.setChecked(false);
        } else {
            if (!LocationNotificationManager.hasPermission())
                LocationNotificationManager.askPermission(this);
            else
                onRequestPermissionsResult(0, new String[0], new int[0]);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (LocationNotificationManager.hasPermission()) {
            LocationNotificationManager.init();
            pref.setLocationNotifications(true);
            notificationSwitch.setChecked(true);
        }
    }
}
