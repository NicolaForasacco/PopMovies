package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.popmovies.R;
import com.example.popmovies.adapter.SearchFragmentAdapter;
import com.example.popmovies.fragment.MovieSearchFragment;
import com.example.popmovies.fragment.UserSearchFragment;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.RequestController;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.tabs.TabLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity implements SearchView.OnQueryTextListener{

    private SearchView searchView;
    private MenuItem myActionMenuItem;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private ArrayList<UserItem> users = new ArrayList<UserItem>();
    private MovieSearchFragment movieSearchFragment;
    private UserSearchFragment userSearchFragment;
    private View progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        TabLayout tabLayout = findViewById(R.id.tab_slides);
        ViewPager viewPager =  findViewById(R.id.viewPager);
        tabLayout.setupWithViewPager(viewPager);

        SearchFragmentAdapter adapter = new SearchFragmentAdapter(this, getSupportFragmentManager());
        viewPager.setAdapter(adapter);

        movieSearchFragment = (MovieSearchFragment) adapter.getItem(0);
        userSearchFragment = (UserSearchFragment) adapter.getItem(1);
        progressBar = findViewById(R.id.progress);

        // TODO: [FEATURE] Mostrare le ricerche recenti magari?
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.search_option_menu, menu);

        myActionMenuItem = menu.findItem( R.id.search);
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
        progressBar.setVisibility(View.VISIBLE);
        doSearch(query);
        return false;
    }

    @Override
    public boolean onQueryTextChange(String query) {
        progressBar.setVisibility(View.VISIBLE);
        doSearch(query);
        return false;
    }

    private void doSearch(final String query){

        ServerManager.search(query, 1, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    movies.clear();
                    movies.addAll(parseMovieListFromJson(response.getJSONArray("results")));

                    // users.clear();
                    // users.addAll(parseUserListFromJson(response));

                    progressBar.setVisibility(View.GONE);

                    movieSearchFragment.showMovie(movies, query, response.getInt("total_pages"));
                    // userSearchFragment.showUsers(users);
                } catch (JSONException e) {
                    Toast.makeText(App.getContext(), "Something went wrong with the json", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(App.getContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private ArrayList<MovieItem> parseMovieListFromJson(JSONArray moviesArray) throws JSONException {

        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

        for (int i = 0; i < moviesArray.length(); i++)
            movies.add(new MovieItem(moviesArray.getJSONObject(i)));

        return movies;
    }

    private ArrayList<UserItem> parseUserListFromJson(JSONObject response){

        // TODO: parser da fare
        ArrayList<UserItem> users = new ArrayList<UserItem>();
        users.add(new UserItem(2,"Utente2","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null));
        users.add(new UserItem(3,"Utente3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null));
        users.add(new UserItem(4,"Utente4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null));
        users.add(new UserItem(5,"Utente5","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null));
        users.add(new UserItem(6,"Utente6","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",null));
        return users;
    }
}
