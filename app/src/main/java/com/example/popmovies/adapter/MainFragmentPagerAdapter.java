package com.example.popmovies.adapter;

import android.content.Context;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.example.popmovies.R;
import com.example.popmovies.fragment.FeedFragment;
import com.example.popmovies.fragment.WatchListFragment;

public class MainFragmentPagerAdapter extends FragmentPagerAdapter {

    private Context mContext;
    private FeedFragment feedFragment;
    private WatchListFragment watchListFragment;

    public MainFragmentPagerAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
    }

    // This determines the fragment for each tab
    @Override
    public Fragment getItem(int position) {
        if (position == 0) {
            if(feedFragment == null)
                feedFragment = new FeedFragment();
            return feedFragment;
        } else {
            if (watchListFragment == null)
                watchListFragment = new WatchListFragment();
            return watchListFragment;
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
                return mContext.getString(R.string.feed);
            case 1:
                return mContext.getString(R.string.watchlist);
            default:
                return null;
        }
    }
}
