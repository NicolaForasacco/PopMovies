package com.example.popmovies.fragment;

import android.os.Bundle;

import com.example.popmovies.R;

import androidx.preference.PreferenceFragmentCompat;

public class SettingsFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preference_hierarchy, rootKey);
    }
}
