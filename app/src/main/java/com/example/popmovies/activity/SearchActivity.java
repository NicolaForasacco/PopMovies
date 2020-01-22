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
import com.example.popmovies.utils.RequestController;
import com.google.android.material.tabs.TabLayout;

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

    // TODO: da definire la stringa di richiesta al server
    private void doSearch(String query){

        String url = "https://jsonplaceholder.typicode.com/todos/1";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.GET, url, null, new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        movies.clear();
                        movies.addAll(parseMovieListFromJson(response));

                        users.clear();
                        users.addAll(parseUserListFromJson(response));

                        progressBar.setVisibility(View.GONE);

                        movieSearchFragment.showMovie(movies);
                        userSearchFragment.showUsers(users);
                    }
                }, new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // TODO: Handle error
                    }
                });

        RequestController.getInstance(this).addToRequestQueue(jsonObjectRequest);
    }


    private ArrayList<MovieItem> parseMovieListFromJson(JSONObject response){

        // TODO: parser da fare

        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
        MovieItem movie1 = new MovieItem("1",
                "Movie1",
                "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",
                "director1",
                null);

        MovieItem movie2 = new MovieItem("1",
                "Movie2",
                "https://cdn11.bigcommerce.com/s-ydriczk/images/stencil/1280x1280/products/88314/91406/Blade-Runner-2049-Final-Style-Poster-buy-original-movie-posters-at-starstills__83407.1519904794.jpg",
                "director1",
                null);

        MovieItem movie3 = new MovieItem("1",
                "Movie3",
                "https://cdn11.bigcommerce.com/s-ydriczk/images/stencil/1280x1280/products/88314/91406/Blade-Runner-2049-Final-Style-Poster-buy-original-movie-posters-at-starstills__83407.1519904794.jpg",
                "director1",
                null);

        MovieItem movie4 = new MovieItem("1",
                "Movie4",
                "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg",
                "director1",
                null);

        movie4.setSeen(true);

        movie2.setInWatchList(true);

        movie3.setPopScore(ReviewItem.PopScore.MEH);
        movie3.setSeen(true);

        movies.add(movie1);
        movies.add(movie2);
        movies.add(movie3);
        movies.add(movie4);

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
