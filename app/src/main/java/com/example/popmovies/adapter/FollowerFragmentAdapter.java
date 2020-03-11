package com.example.popmovies.adapter;

import android.content.Context;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.fragment.MovieSearchFragment;
import com.example.popmovies.fragment.UserListFragment;
import com.example.popmovies.fragment.UserSearchFragment;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONObject;

public class FollowerFragmentAdapter extends FragmentPagerAdapter{

    private Context mContext;
    private UserListFragment followerFragment, followingFragment;

    public FollowerFragmentAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
    }

    // This determines the fragment for each tab
    @Override
    public Fragment getItem(int position) {
        if (position == 0) {
            if(followerFragment == null)
                followerFragment = new UserListFragment();
            return followerFragment;
        } else {
            if(followingFragment == null)
                followingFragment = new UserListFragment();
            return followingFragment;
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
                return "Follower";
            case 1:
                return "Followed";
            default:
                return null;
        }
    }
}