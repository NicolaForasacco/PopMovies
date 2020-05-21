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

/**
 * Adapter for the two fragment in the follower Activity
 */
public class FollowerFragmentAdapter extends FragmentPagerAdapter{

    public static final int FOLLOWER_TAB_ID = 0, FOLLOWED_TAB_ID = 1, TAB_NUM = 2;

    private Context mContext;
    private UserListFragment followerFragment, followingFragment;

    public FollowerFragmentAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
    }

    @Override
    public Fragment getItem(int position) {
        if (position == FOLLOWER_TAB_ID) {
            if(followerFragment == null)
                followerFragment = new UserListFragment();
            return followerFragment;
        } else {
            if(followingFragment == null)
                followingFragment = new UserListFragment();
            return followingFragment;
        }
    }

    @Override
    public int getCount() {
        return TAB_NUM;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        switch (position) {
            case FOLLOWER_TAB_ID:
                return mContext.getString(R.string.Follower);
            case FOLLOWED_TAB_ID:
                return mContext.getString(R.string.Followed);
            default:
                return null;
        }
    }
}