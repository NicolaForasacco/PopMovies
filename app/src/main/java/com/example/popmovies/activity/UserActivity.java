package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.R;
import com.example.popmovies.adapter.FollowerFragmentAdapter;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.fragment.MovieOptionFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import static com.example.popmovies.utils.App.getContext;

/**
 * Activity showing all the user details
 */
public class UserActivity extends AppCompatActivity implements ItemClickListener {

    private PreferencesManager pref;
    private UserItem user;
    private TextView userName, userBio, followerNumberTxt, followedNumberTxt;
    private ImageView userImage;
    private Button editBtn, followBtn;
    private SQLiteHandler db;

    /**
     * Array of the last movies seen by the user
     */
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

    private JSONArray moviesIds;
    private GridMovieAdapter gridMovieAdapter;
    private RecyclerView gridMovie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        db = new SQLiteHandler(getApplicationContext());
        pref = new PreferencesManager(getApplicationContext());

        userInterfaceInit();

        user = getIntent().getParcelableExtra(getString(R.string.user));

        if(user != null) {
            if (user.getIdUser() == pref.loggedUser())
                user = db.getUserDetails(pref.loggedUser());

            showUserDetails();
        }

        handleIntent(getIntent());
    }

    /**
     * Setup of the interface elements of the current activity
     */
    private void userInterfaceInit(){

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        userName = findViewById(R.id.userName);
        userBio = findViewById(R.id.userBio);
        userImage = findViewById(R.id.userImage);

        followerNumberTxt = findViewById(R.id.followerNumber);
        followedNumberTxt = findViewById(R.id.followedNumber);

        editBtn = findViewById(R.id.editProfileBtn);
        followBtn = findViewById(R.id.followUserBtn);

        gridMovie = findViewById(R.id.movieGridView);
        gridMovie.setLayoutManager(new GridLayoutManager(getContext(),pref.getGridDim()));
        gridMovieAdapter = new GridMovieAdapter(getContext(), movies);
        gridMovieAdapter.setClickListener(this);
        gridMovie.setAdapter(gridMovieAdapter);
    }

    /**
     * Get the user details from the server
     * @param userId
     */
    private void getUserFromServer(final int userId){
        ServerManager.user(userId, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {

                    user = new UserItem(response);
                    moviesIds = response.getJSONArray(getString(R.string.lastMoviesJsonKey));

                    if(user.getIdUser() == pref.loggedUser()){
                        db.updateUserDetails(user);
                    }

                    showUserDetails();
                    showMovies();

                } catch (JSONException e) {
                    App.showGeneralErrorMessage(getCurrentFocus());
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        });
    }

    /**
     * Request the last movies seen by the user to the server and shows them
     */
    private void showMovies(){

        movies.clear();

        if(moviesIds.length() > 0)
            findViewById(R.id.lastMoviesTitle).setVisibility(View.VISIBLE);
        else
            findViewById(R.id.lastMoviesTitle).setVisibility(View.GONE);

        findViewById(R.id.lastMoviesTitle).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAllMoviesSeen();
            }
        });

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    movies.add(new MovieItem(response));
                    gridMovieAdapter.notifyDataSetChanged();
                } catch (JSONException e) {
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

        try {
            for (int i = 0; i < moviesIds.length(); i++) {
                String movieId = moviesIds.getString(i);
                ServerManager.movies(movieId, success, error);
            }
        } catch (JSONException e) {
            App.showGeneralErrorMessage(getCurrentFocus());
        }
    }

    /**
     * Show the follow/following button
     * @param following
     */
    private void showFollowBtn(boolean following){

        followBtn.setVisibility(View.VISIBLE);

        if(!following) {

            followBtn.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_person_add_white_24dp,0,0,0);
            followBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.colorAccent)));
            followBtn.setTextColor(Color.WHITE);
            followBtn.setText(getString(R.string.follow));
        }
        else {
            followBtn.setCompoundDrawablesWithIntrinsicBounds(0,0,0,0);
            followBtn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            followBtn.setTextColor(getResources().getColor(R.color.colorAccent));
            followBtn.setText(getString(R.string.following));
        }

        followBtn.refreshDrawableState();
    }

    /**
     * Show all the user details
     */
    private void showUserDetails(){

        userName.setText(user.getName());
        userBio.setText(user.getBio());

        if(user.getBio().isEmpty())
            userBio.setVisibility(View.GONE);
        else
            userBio.setVisibility(View.VISIBLE);

        if(user.getImageUrl() != null)
            ServerManager.getImage(user.getImageUrl(), userImage, R.drawable.avatar_placeholder);

        followerNumberTxt.setText(String.valueOf(user.getFollowerN()));
        followedNumberTxt.setText(String.valueOf(user.getFollowedN()));

        ((TextView)findViewById(R.id.movieN)).setText(String.valueOf(user.getSeenN()));
        ((TextView)findViewById(R.id.watchlistN)).setText(String.valueOf(user.getInWatchListN()));

        if(user.getSeenN() > 0)
            findViewById(R.id.allMoviesLyt).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showAllMoviesSeen();
                }
            });


        findViewById(R.id.followerLyt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //Open the follower activity with the follower tab selected
                Intent intent = new Intent(UserActivity.this, FollowerActivity.class);
                intent.putExtra(getContext().getString(R.string.user), user);
                intent.putExtra(getString(R.string.followTabIndex),FollowerFragmentAdapter.FOLLOWER_TAB_ID);

                intent.putExtra(getString(R.string.followerNJsonKey), user.getFollowerN());
                intent.putExtra(getString(R.string.followedNJsonKey), user.getFollowedN());

                startActivity(intent);
            }
        });

        findViewById(R.id.followedLyt).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //Open the follower activity with the followed tab selected
                Intent intent = new Intent(UserActivity.this, FollowerActivity.class);
                intent.putExtra(getContext().getString(R.string.user), user);
                intent.putExtra(getString(R.string.followTabIndex), FollowerFragmentAdapter.FOLLOWED_TAB_ID);

                intent.putExtra(getString(R.string.followerNJsonKey), user.getFollowerN());
                intent.putExtra(getString(R.string.followedNJsonKey), user.getFollowedN());

                startActivity(intent);
            }
        });

        if(user.getIdUser() == pref.loggedUser()){

            //if the current user is the logged one, the edit button is shown
            editBtn.setVisibility(View.VISIBLE);
            editBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Intent intent = new Intent(getApplicationContext(), EditProfileActivity.class);
                    startActivity(intent);
                }
            });
        } else {

            showFollowBtn(user.isFollowing());

            followBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            user.setFollowing(!user.isFollowing());
                            showFollowBtn(user.isFollowing());
                        }
                    };

                    Response.ErrorListener error = new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            App.showGeneralErrorMessage(getCurrentFocus());
                        }
                    };

                    if (!user.isFollowing())
                        ServerManager.follow(user.getIdUser(), success, error);
                    else
                        ServerManager.unfollow(user.getIdUser(), success, error);
                }
            });
        }
    }

    /**
     * Handle the intent from a string link shared previously outside of the app
     * @param intent
     */
    private void handleIntent(Intent intent) {

        String appLinkAction = intent.getAction();
        Uri appLinkData = intent.getData();

        if (Intent.ACTION_VIEW.equals(appLinkAction) && appLinkData != null){
            int userId = Integer.parseInt(appLinkData.getLastPathSegment());

            getUserFromServer(userId);
        }
    }

    /**
     * Call the AllMovieActivity to show all the movies seen by the current user
     */
    private void showAllMoviesSeen(){
        Intent intent = new Intent(getContext(), AllMoviesActivity.class);
        intent.putExtra(getString(R.string.user), user);
        startActivity(intent);
    }

    /**
     * Create an intent to share the user link as a string outside of the app
     */
    private void shareUserString(){
        if(user != null) {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.shareUserUrl) + user.getIdUser());
            sendIntent.setType("text/plain");

            Intent shareIntent = Intent.createChooser(sendIntent, null);
            startActivity(shareIntent);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                super.onBackPressed();
                return true;
            case R.id.action_menu_share:
                shareUserString();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_share, menu);
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(user!= null)
            getUserFromServer(user.getIdUser());
    }

    /**
     * Open the movie activity when a click on a movie by the user occur
     * @param view
     * @param position
     */
    @Override
    public void onItemClick(View view, int position) {
        App.openMovieActivity(gridMovieAdapter.getItem(position));
    }

    /**
     * Open the quick option menu when a long click on a movie by the user occur
     * @param view
     * @param position
     */
    @Override
    public void onItemLongClick(View view, int position) {
        MovieOptionFragment movieOptionFragment = new MovieOptionFragment(gridMovieAdapter.getItem(position), getContext());
        movieOptionFragment.show(getSupportFragmentManager(),movieOptionFragment.getTag());
    }
}
