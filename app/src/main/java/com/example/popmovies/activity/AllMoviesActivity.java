package com.example.popmovies.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.MenuItem;
import android.view.View;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.Interfaces.OnCancelListener;
import com.example.popmovies.R;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.fragment.MovieOptionFragment;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity which shows all the movie seen by a user
 */
public class AllMoviesActivity extends AppCompatActivity implements ItemClickListener {

    private static int PAGE_LENGTH = 6;
    private RecyclerView recyclerView;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridMovieAdapter moviesAdapter;
    private UserItem user;
    private JSONArray moviesIds;
    private int currentStart = 0;
    private boolean isLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_movies);

        user = getIntent().getParcelableExtra(getString(R.string.user));

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(user.getName() + " " + getString(R.string.movies));
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        PAGE_LENGTH = 2 * new PreferencesManager(getApplicationContext()).getGridDim();

        recyclerView = findViewById(R.id.movies);
        recyclerView.setLayoutManager(new GridLayoutManager(getApplicationContext(), new PreferencesManager(getApplicationContext()).getGridDim()));
        moviesAdapter = new GridMovieAdapter(getApplicationContext(), movies);
        moviesAdapter.setClickListener(this);
        recyclerView.setAdapter(moviesAdapter);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (((GridLayoutManager)recyclerView.getLayoutManager()).findLastVisibleItemPosition() + 1 == moviesAdapter.getItemCount() && !isLoading)
                    getMovieInfo(currentStart);
            }
        });

        //getAllSeenMovies(user.getIdUser());
    }

    /**
     * Do a server request to get all the ids of movies seen by the user
     * @param userId
     */
    private void getAllSeenMovies(int userId){
        ServerManager.getAllSeenMovies(userId, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {

                try {
                    moviesIds = response.getJSONArray(getString(R.string.results));
                    currentStart = 0;
                    getMovieInfo(currentStart);
                } catch (JSONException e) {
                    e.printStackTrace();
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
     * Get the movies details from the server and show them
     * @param start the index of the first movie in the list in the current page
     */
    private void getMovieInfo(int start){
        isLoading = true;

        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    movies.add(new MovieItem(response));
                    moviesAdapter.notifyDataSetChanged();
                    isLoading = false;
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

            int end = (moviesIds.length() >= start + PAGE_LENGTH) ? start + PAGE_LENGTH : moviesIds.length();

            for (int i = start; i < end; i++) {
                String movieId = moviesIds.getJSONObject(i).getString(getString(R.string.movieIdJsonKey));
                ServerManager.movies(movieId, success, error);
            }

            currentStart = end;

        } catch (JSONException e) {
            App.showGeneralErrorMessage(getCurrentFocus());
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
    public void onItemClick(View view, int position) {
        App.openMovieActivity(moviesAdapter.getItem(position));
    }

    @Override
    public void onItemLongClick(View view, int position) {
        MovieOptionFragment movieOptionFragment = new MovieOptionFragment(moviesAdapter.getItem(position), getApplicationContext());
        movieOptionFragment.show(getSupportFragmentManager(),movieOptionFragment.getTag());
        movieOptionFragment.setOnCancelListener(new OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                if(user!=null && moviesAdapter != null) {
                    movies.clear();
                    moviesAdapter.notifyDataSetChanged();
                    getAllSeenMovies(user.getIdUser());
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(user!=null && moviesAdapter != null) {
            movies.clear();
            moviesAdapter.notifyDataSetChanged();
            getAllSeenMovies(user.getIdUser());
        }
    }
}
