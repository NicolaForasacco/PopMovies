package com.example.popmovies.adapter;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.example.popmovies.R;
import com.example.popmovies.fragment.MovieSearchFragment;
import com.example.popmovies.fragment.UserSearchFragment;

/**
 * Adapter for the two fragment in the search Activity
 */
public class SearchFragmentAdapter extends FragmentPagerAdapter {

    public static final int MOVIE_TAB_ID = 0, USER_TAB_ID = 1, TAB_NUM = 2;

    private Context mContext;
    private MovieSearchFragment movieFragment;
    private UserSearchFragment userFragment;

    public SearchFragmentAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
    }

    @Override
    public Fragment getItem(int position) {
        if (position == MOVIE_TAB_ID) {
            if(movieFragment == null)
                movieFragment = new MovieSearchFragment();
            return movieFragment;
        } else {
            if(userFragment == null)
                userFragment = new UserSearchFragment();
            return userFragment;
        }
    }

    @Override
    public int getCount() {
        return TAB_NUM;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        switch (position) {
            case MOVIE_TAB_ID:
                return mContext.getString(R.string.movies);
            case USER_TAB_ID:
                return mContext.getString(R.string.users);
            default:
                return null;
        }
    }
}
