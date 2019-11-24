package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.SearchView;

import com.example.popmovies.R;
import com.example.popmovies.activity.MovieActivity;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.model.MovieItem;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity implements SearchView.OnQueryTextListener, AdapterView.OnItemClickListener{

    private SearchView searchView;
    private MenuItem myActionMenuItem;
    private GridView gridView;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridMovieAdapter gridMovieAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        gridView = findViewById(R.id.gridView);
        gridMovieAdapter = new GridMovieAdapter(getApplicationContext(), movies);
        gridView.setAdapter(gridMovieAdapter);

        gridView.setOnItemClickListener(this);
    }

    private void showRandomMovies() {
        movies.add(new MovieItem(1,"test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1"));
        movies.add(new MovieItem(2,"test2","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director2"));
        movies.add(new MovieItem(3,"test3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director3"));
        movies.add(new MovieItem(4,"test4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director4"));

        gridMovieAdapter.notifyDataSetChanged();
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
        return super.onOptionsItemSelected(item);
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
        showRandomMovies();
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

        Intent intent = new Intent(getApplicationContext(), MovieActivity.class);
        intent.putExtra("movie", gridMovieAdapter.getItem(i));
        startActivity(intent);
    }
}
