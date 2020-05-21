package com.example.popmovies.fragment;

import android.os.Bundle;

import com.example.popmovies.R;
import com.example.popmovies.activity.SettingsActivity;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.LocationNotificationManager;
import com.example.popmovies.utils.LoginManager;
import com.example.popmovies.utils.PermissionController;

import androidx.core.app.ActivityCompat;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreference;

/**
 * Fragment containing all the settings
 */
public class SettingsFragment extends PreferenceFragmentCompat implements ActivityCompat.OnRequestPermissionsResultCallback {

    private PreferencesManager pref;
    private PreferenceManager preferenceManager;
    private SwitchPreference location;
    private SwitchPreference follow;
    private SwitchPreference like;
    private SwitchPreference skip;
    private ListPreference gridDim;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preference_hierarchy, rootKey);

        pref = new PreferencesManager(App.getContext());
        preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(pref);

        location = findPreference(getString(R.string.wantLocationNotificationsKey));
        location.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference preference, Object newValue) {
                return toggleLocationNotifications((SwitchPreference)preference, (Boolean)newValue);
            }
        });
        location.setChecked(pref.wantsLocationNotifications() && PermissionController.isFineLocationPermissionGranted());

        follow = findPreference(getString(R.string.follow_notification_setting_key));
        follow.setChecked(pref.canNotifyFollow());

        like = findPreference(getString(R.string.like_notification_setting_key));
        like.setChecked(pref.canNotifyLike());

        skip = findPreference(getString(R.string.skipReviewKey));
        skip.setChecked(pref.skipReview());

        gridDim = findPreference(getString(R.string.gridDim));
        gridDim.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference preference, Object newValue) {
                String summary = String.valueOf(gridDim.getEntries()[gridDim.findIndexOfValue(String.valueOf(newValue))]);
                gridDim.setSummary(summary);

                return true;
            }
        });

        gridDim.setValue(String.valueOf(pref.getGridDim()));
        String summary = String.valueOf(gridDim.getEntries()[gridDim.findIndexOfValue(String.valueOf(pref.getGridDim()))]);
        gridDim.setSummary(summary);
    }

    private boolean toggleLocationNotifications(SwitchPreference preference, Boolean newValue) {
        if (newValue && !PermissionController.isFineLocationPermissionGranted())
            PermissionController.askFineLocationPermission(this.getActivity());
        return true;
    }

}
