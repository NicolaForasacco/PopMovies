package com.example.popmovies;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.popmovies.model.MovieItem;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {

    private SearchView searchView;
    private MenuItem myActionMenuItem;
    private GridView gridView;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridAdapter gridAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        gridView = findViewById(R.id.gridView);
        gridAdapter = new GridAdapter(getApplicationContext(), movies);
        gridView.setAdapter(gridAdapter);

        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View v,
                                    int position, long id) {
                Toast.makeText(
                        getApplicationContext(),
                        ((TextView) v.findViewById(R.id.movieTitle))
                                .getText(), Toast.LENGTH_SHORT).show();

            }
        });

        getMovies();
    }

    private void getMovies() {
        movies.add(new MovieItem("test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg"));
        movies.add(new MovieItem("test2","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg"));
        movies.add(new MovieItem("test3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg"));
        movies.add(new MovieItem("test4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg"));

        gridAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.search_option_menu, menu);

        myActionMenuItem = menu.findItem( R.id.search);
        myActionMenuItem.expandActionView();
        searchView = (SearchView) myActionMenuItem.getActionView();
        searchView.setQueryHint(getString(R.string.searchMovies));
        searchView.setIconified(false);
        searchView.setOnQueryTextListener(this);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.home:
                return true;
            default:
                return super.onOptionsItemSelected(item);

        }
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        doSearch(query);
        return false;
    }

    @Override
    public boolean onQueryTextChange(String query) {
        doSearch(query);
        return false;
    }

    private void doSearch(String query){
        Toast.makeText(getApplicationContext(),query,Toast.LENGTH_LONG);
    }
}
