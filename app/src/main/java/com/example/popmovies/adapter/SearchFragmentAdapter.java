package com.example.popmovies.adapter;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.example.popmovies.R;
import com.example.popmovies.fragment.MovieSearchFragment;
import com.example.popmovies.fragment.UserSearchFragment;

public class SearchFragmentAdapter extends FragmentPagerAdapter {

    private Context mContext;
    private MovieSearchFragment movieFragment;
    private UserSearchFragment userFragment;

    public SearchFragmentAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
    }

    // This determines the fragment for each tab
    @Override
    public Fragment getItem(int position) {
        if (position == 0) {
            if(movieFragment == null)
                movieFragment = new MovieSearchFragment();
            return movieFragment;
        } else {
            if(userFragment == null)
                userFragment = new UserSearchFragment();
            return userFragment;
        }
    }

    // This determines the number of tabs
    @Override
    public int getCount() {
        return 2;
    }

    // This determines the title for each tab
    @Override
    public CharSequence getPageTitle(int position) {
        // Generate title based on item position
        switch (position) {
            case 0:
                return mContext.getString(R.string.movies);
            case 1:
                return mContext.getString(R.string.users);
            default:
                return null;
        }
    }
}
