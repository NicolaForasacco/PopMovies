package com.example.popmovies.activity;

import android.os.Bundle;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FollowerFragmentAdapter;
import com.example.popmovies.fragment.UserListFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.tabs.TabLayout;

import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;

import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity which shows the list of users following and followed by another specific user
 */
public class FollowerActivity extends AppCompatActivity {

    /**
     * The user to whom the list refer to
     */
    private UserItem user;
    private View progressBar;

    /**
     * Fragment showing the list of follower
     */
    private UserListFragment followerFragment;

    /**
     * Fragment showing the list of user followed
     */
    private UserListFragment followedFragment;

    private TabLayout tabs;
    private FollowerFragmentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_followerlist);
        user = getIntent().getParcelableExtra(getString(R.string.user));

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(user.getName());
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        adapter = new FollowerFragmentAdapter(this, getSupportFragmentManager());

        ViewPager viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(adapter);

        tabs = findViewById(R.id.tab_slides);
        tabs.setupWithViewPager(viewPager);

        int tabIndex = getIntent().getIntExtra(getString(R.string.followTabIndex),0);
        int followerNumber = getIntent().getIntExtra(getString(R.string.followerNJsonKey), 0);
        int followedNumber = getIntent().getIntExtra(getString(R.string.followedNJsonKey), 0);

        tabs.getTabAt(FollowerFragmentAdapter.FOLLOWER_TAB_ID).setText(adapter.getPageTitle(FollowerFragmentAdapter.FOLLOWER_TAB_ID) + ": " + followerNumber);
        tabs.getTabAt(FollowerFragmentAdapter.FOLLOWED_TAB_ID).setText(adapter.getPageTitle(FollowerFragmentAdapter.FOLLOWED_TAB_ID) + ": " + followedNumber);

        tabs.getTabAt(tabIndex).select();

        followerFragment = (UserListFragment) adapter.getItem(FollowerFragmentAdapter.FOLLOWER_TAB_ID);
        followedFragment = (UserListFragment) adapter.getItem(FollowerFragmentAdapter.FOLLOWED_TAB_ID);

        progressBar = findViewById(R.id.progress_loader);
    }

    /**
     * Request the follower list to the server and show it
     */
    private void updateFollower(){

        progressBar.setVisibility(View.VISIBLE);
        followerFragment.cleanList();

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        };

        Response.Listener<JSONObject> success1 = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                JSONArray users = null;
                try {
                    users = response.getJSONArray(getString(R.string.followerUsersJsonKey));
                    progressBar.setVisibility(View.GONE);
                    tabs.getTabAt(FollowerFragmentAdapter.FOLLOWER_TAB_ID).setText(adapter.getPageTitle(FollowerFragmentAdapter.FOLLOWER_TAB_ID) + ": " + users.length());
                    showList(users, followerFragment);
                } catch (JSONException e) {
                    e.printStackTrace();
                    App.showGeneralErrorMessage(getCurrentFocus());
                }
            }
        };

        ServerManager.getFollowerList(user.getIdUser(), success1, error);
    }

    /**
     * Request the followed user list to the server and show it
     */
    private void updateFollowed(){

        progressBar.setVisibility(View.VISIBLE);
        followedFragment.cleanList();

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                JSONArray users = null;

                try {
                    users = response.getJSONArray(getString(R.string.followedUsersJsonKey));
                    progressBar.setVisibility(View.GONE);
                    tabs.getTabAt(FollowerFragmentAdapter.FOLLOWED_TAB_ID).setText(adapter.getPageTitle(FollowerFragmentAdapter.FOLLOWED_TAB_ID) + ": " + users.length());
                    showList(users, followedFragment);
                } catch (JSONException e) {
                    e.printStackTrace();
                    App.showGeneralErrorMessage(getCurrentFocus());
                }
            }
        };

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        };

        ServerManager.getFollowingList(user.getIdUser(), success, error);
    }

    /**
     * Parse the user list passed and shows it in the corresponding fragment
     * @param users
     * @param fragment
     * @throws JSONException
     */
    private void showList(JSONArray users, UserListFragment fragment) throws JSONException {

        ArrayList<UserItem> userItems = new ArrayList<UserItem>();
        userItems.clear();

        for (int i = 0; i < users.length(); i++)
            userItems.add(new UserItem(users.getJSONObject(i)));

        fragment.showUsers(userItems);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                super.onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateFollower();
        updateFollowed();
    }
}