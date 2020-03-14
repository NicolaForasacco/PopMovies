package com.example.popmovies.activity;

import android.os.Bundle;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FollowerFragmentAdapter;
import com.example.popmovies.fragment.UserListFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.tabs.TabLayout;

import androidx.appcompat.widget.Toolbar;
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

public class FollowerActivity extends AppCompatActivity {

    private UserItem user;
    private LinearLayout progressBar;
    private UserListFragment followerFragment, followedFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_followerlist);
        user = getIntent().getParcelableExtra(getString(R.string.user));

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(user.getName());
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        FollowerFragmentAdapter adapter = new FollowerFragmentAdapter(this, getSupportFragmentManager());

        ViewPager viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.tab_slides);
        tabs.setupWithViewPager(viewPager);

        int tabIndex = getIntent().getIntExtra("followTabIndex",0);
        tabs.getTabAt(tabIndex).select();

        followerFragment = (UserListFragment) adapter.getItem(0);
        followedFragment = (UserListFragment) adapter.getItem(1);

        progressBar = findViewById(R.id.progress);

    }

    private void update(){

        followerFragment.cleanList();
        followedFragment.cleanList();
        progressBar.setVisibility(View.VISIBLE);

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                JSONArray users = null;

                try {
                    users = response.getJSONArray(getString(R.string.followedUsersJsonKey));
                    progressBar.setVisibility(View.GONE);
                    showList(users, followedFragment);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        };

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(FollowerActivity.this, "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        };

        ServerManager.getFollowingList(user.getIdUser(), success, error);

        Response.Listener<JSONObject> success1 = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                JSONArray users = null;
                try {
                    users = response.getJSONArray(getString(R.string.followerUsersJsonKey));
                    progressBar.setVisibility(View.GONE);
                    showList(users, followerFragment);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        };

        ServerManager.getFollowerList(user.getIdUser(), success1, error);
    }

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
        update();
    }
}