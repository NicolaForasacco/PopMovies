package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.SearchFragmentAdapter;
import com.example.popmovies.fragment.MovieSearchFragment;
import com.example.popmovies.fragment.UserSearchFragment;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Activity that let the user search for movies and other users
 */
public class SearchActivity extends AppCompatActivity implements SearchView.OnQueryTextListener{

    /**
     * View in the menu toolbar where the user write the query string
     */
    private SearchView searchView;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private ArrayList<UserItem> users = new ArrayList<UserItem>();

    /**
     * Fragment containing the grid of movies searched
     */
    private MovieSearchFragment movieSearchFragment;

    /**
     * Fragment containing the grid of users searched
     */
    private UserSearchFragment userSearchFragment;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tabLayout = findViewById(R.id.tab_slides);
        ViewPager viewPager =  findViewById(R.id.viewPager);
        tabLayout.setupWithViewPager(viewPager);

        SearchFragmentAdapter adapter = new SearchFragmentAdapter(this, getSupportFragmentManager());
        viewPager.setAdapter(adapter);

        movieSearchFragment = (MovieSearchFragment) adapter.getItem(SearchFragmentAdapter.MOVIE_TAB_ID);
        userSearchFragment = (UserSearchFragment) adapter.getItem(SearchFragmentAdapter.USER_TAB_ID);

        // TODO: [FEATURE] Mostrare le ricerche recenti magari?

        showTrending();
    }

    protected void onStart() {
        super.onStart();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.search_option_menu, menu);

        MenuItem myActionMenuItem = menu.findItem( R.id.search);
        myActionMenuItem.expandActionView();

        searchView = (SearchView) myActionMenuItem.getActionView();
        searchView.setQueryHint(getString(R.string.globalSearch));
        searchView.setIconified(false);
        searchView.setOnQueryTextListener(this);
        searchView.setOnCloseListener(new SearchView.OnCloseListener() {
            @Override
            public boolean onClose() {
                searchView.setQuery("",false);
                return false;
            }
        });

        return true;
    }

    @Override
    public void onBackPressed() {

        finish();
        super.onBackPressed();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        //TODO da togliere? progressBar.setVisibility(View.VISIBLE);
        //doSearch(query);
        return false;
    }

    @Override
    public boolean onQueryTextChange(final String query) {
        Runnable customRunnable = new Runnable() {
            @Override
            public void run() {
                if (query.equals(searchView.getQuery().toString())) {
                    movies.clear();
                    users.clear();
                    movieSearchFragment.showMovie(movies,"",0);
                    userSearchFragment.showUsers(users);

                    if(!query.isEmpty()) {
                        movieSearchFragment.showProgressBar();
                        userSearchFragment.showProgressBar();
                        doSearch(query);
                    } else {
                        movieSearchFragment.showProgressBar();
                        showTrending();
                    }
                }
            }
        };

        new Handler().postDelayed(customRunnable, 400);

        return false;
    }

    /**
     * Show trending movies on the grid
     */
    private void showTrending(){

        tabLayout.getTabAt(SearchFragmentAdapter.MOVIE_TAB_ID).setText(getString(R.string.trendingMovies));

        //TODO da togliere? movieSearchFragment.showProgressBar();
        ServerManager.getTrending(new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    movies.clear();
                    movies.addAll(parseMovieListFromJson(response.getJSONArray(getString(R.string.results))));
                    movieSearchFragment.hideProgressBar();
                    movieSearchFragment.showMovie(movies, "", 1);
                } catch (JSONException e) {
                    App.showGeneralErrorMessage(getCurrentFocus());
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                movieSearchFragment.hideProgressBar();
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        });
    }

    /**
     * Do a research of movies and user corresponding to the query string and show them on the grid
     * @param query
     */
    private void doSearch(final String query){

        tabLayout.getTabAt(SearchFragmentAdapter.MOVIE_TAB_ID).setText(getString(R.string.movies));

        ServerManager.searchMovies(query, 1, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    movies.clear();
                    movies.addAll(parseMovieListFromJson(response.getJSONArray(getString(R.string.results))));
                    movieSearchFragment.hideProgressBar();
                    movieSearchFragment.showMovie(movies, query, response.getInt(getString(R.string.totalPages)));
                } catch (JSONException e) {
                    App.showGeneralErrorMessage(getCurrentFocus());
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                movieSearchFragment.hideProgressBar();
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        });


        ServerManager.searchUsers(query, 1, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    users.clear();
                    users.addAll(parseUserListFromJson(response.getJSONArray(getString(R.string.results))));
                    userSearchFragment.hideProgressBar();
                    userSearchFragment.showUsers(users);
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
     * Parse a jsonarray of movies and return the corresponding array list of MovieItem
     * @param moviesArray
     * @return
     * @throws JSONException
     */
    private ArrayList<MovieItem> parseMovieListFromJson(JSONArray moviesArray) throws JSONException {

        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

        for (int i = 0; i < moviesArray.length(); i++)
            movies.add(new MovieItem(moviesArray.getJSONObject(i)));

        return movies;
    }

    /**
     * Parse a jsonarray of users and return the corresponding array list of UserItem
     * @param usersArray
     * @return
     * @throws JSONException
     */
    private ArrayList<UserItem> parseUserListFromJson(JSONArray usersArray) throws JSONException {

        ArrayList<UserItem> users = new ArrayList<UserItem>();

        for (int i = 0; i < usersArray.length(); i++)
            users.add(new UserItem(usersArray.getJSONObject(i)));

        return users;
    }
}
