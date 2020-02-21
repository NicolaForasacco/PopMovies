package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import static com.example.popmovies.utils.App.getContext;

public class UserActivity extends AppCompatActivity implements GridMovieAdapter.ItemClickListener{

    private PreferencesManager pref;
    private UserItem user;
    private TextView userName;
    private ImageView userImage;
    private Button editBtn, followBtn;
    private SQLiteHandler db;
    private boolean following = false;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private JSONArray moviesIds;
    private GridMovieAdapter gridMovieAdapter;
    private RecyclerView gridMovie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        componentInit();

        db = new SQLiteHandler(getApplicationContext());
        pref = new PreferencesManager(getApplicationContext());

        user = getIntent().getParcelableExtra("user");

        userName = findViewById(R.id.userName);
        userImage = findViewById(R.id.userImage);

        editBtn = findViewById(R.id.editProfileBtn);
        followBtn = findViewById(R.id.followUser);

        gridMovie = findViewById(R.id.movieGridView);
        gridMovie.setLayoutManager(new GridLayoutManager(this,3));
        gridMovieAdapter = new GridMovieAdapter(getContext(), movies);
        gridMovieAdapter.setClickListener(this);
        gridMovie.setAdapter(gridMovieAdapter);

        ServerManager.user(user.getIdUser(), new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {

                    user = new UserItem(response);
                    following = response.getBoolean("following");
                    moviesIds = response.getJSONArray("lastMovies");

                    showUserDetails();

                } catch (JSONException e) {
                    Toast.makeText(UserActivity.this, "Something went wrong with json", Toast.LENGTH_LONG).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(UserActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void componentInit(){

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void showMovies(){
        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    movies.add(new MovieItem(response));
                    gridMovieAdapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    Toast.makeText(App.getContext(), "Something went wrong with the json", Toast.LENGTH_SHORT).show();
                }
            }
        };

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(UserActivity.this, "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        };

        try {
            for (int i = 0; i < moviesIds.length(); i++) {
                String movieId = moviesIds.getString(i);
                ServerManager.movies(movieId, success, error);
            }
        } catch (JSONException e) {
            Toast.makeText(App.getContext(), "Something went wrong with the json", Toast.LENGTH_SHORT).show();
        }
    }

    private ArrayList<MovieItem> parseMovieListFromJson(JSONArray moviesArray) throws JSONException {

        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

        for (int i = 0; i < moviesArray.length(); i++)
            movies.add(new MovieItem(moviesArray.getJSONObject(i)));

        return movies;
    }

    private void showFollowBtn(boolean following){

        followBtn.setVisibility(View.VISIBLE);

        if(!following) {
            followBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.colorPrimary)));
            followBtn.setTextColor(Color.WHITE);
            followBtn.setText(getString(R.string.follow));
        }
        else {
            followBtn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            followBtn.setTextColor(Color.GREEN);
            followBtn.setText(getString(R.string.following));
        }
    }

    void showUserDetails(){
        userName.setText(user.getName());
        ServerManager.getImage(user.getImageUrl(), userImage, R.drawable.avatar_placeholder);
        showMovies();

        if(user.getIdUser() == pref.loggedUser()){   //l'utente che visualizza questa activity è l'utente loggato
            editBtn.setVisibility(View.VISIBLE);
            editBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Intent intent = new Intent(getApplicationContext(), EditProfileActivity.class);
                    startActivity(intent);
                }
            });
        } else {

            showFollowBtn(following);

            followBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            following = !following;
                            showFollowBtn(following);
                        }
                    };

                    Response.ErrorListener error = new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(UserActivity.this, "Something went wrong", Toast.LENGTH_SHORT).show();
                        }
                    };

                    if (!following)
                        ServerManager.follow(user.getIdUser(), success, error);
                    else
                        ServerManager.unfollow(user.getIdUser(), success, error);

                }
            });
        }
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

        if(user.getIdUser() == pref.loggedUser()) {
            // user = db.getUserDetails(pref.loggedUser());
            // showUserDetails();
        }
    }

    @Override
    public void onItemClick(View view, int position) {
        App.openMovieActivity(gridMovieAdapter.getItem(position));
    }
}
