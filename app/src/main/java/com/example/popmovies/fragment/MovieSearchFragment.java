package com.example.popmovies.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MovieSearchFragment extends Fragment implements AdapterView.OnItemClickListener, AbsListView.OnScrollListener {

    private GridView gridMovie;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridMovieAdapter gridMovieAdapter;
    private String query;
    private int totalPages;
    private int nextPage;
    private boolean isLoading;
    private boolean hasMorePages;
    private boolean isRefreshing;

    public MovieSearchFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_movie_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gridMovie = getView().findViewById(R.id.gridView);
        gridMovieAdapter = new GridMovieAdapter(getContext(), movies);
        gridMovie.setAdapter(gridMovieAdapter);
        gridMovie.setOnItemClickListener(this);
    }

    /*
     * Metodo utilizzato dall'esterno per aggiornare la lista di film da mostrare (?)
     * */
    public void showMovie(ArrayList<MovieItem> movies, String query, int total_pages) {

        this.movies.clear();
        this.movies.addAll(movies);
        gridMovieAdapter.notifyDataSetChanged();

        // Setup per lo scroll infinito
        this.query = query;
        this.totalPages = total_pages;
        this.nextPage = 2;
        this.isLoading = false;
        this.hasMorePages = this.nextPage <= this.totalPages;
        this.isRefreshing = false;
        gridMovie.setOnScrollListener(this);
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {

        App.openMovieActivity(gridMovieAdapter.getItem(position));
    }

    @Override
    public void onScrollStateChanged(AbsListView view, int scrollState) {}

    @Override
    // https://stackoverflow.com/questions/26095857/onscrolllistener-updating-gridview
    public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
        if (gridMovie.getLastVisiblePosition() + 1 == totalItemCount && !isLoading) {
            isLoading = true;
            if (hasMorePages && !isRefreshing) {
                isRefreshing = true;
                ServerManager.searchMovies(query, nextPage, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            // Aggiungo i nuovi risultati
                            JSONArray moviesArray = response.getJSONArray("results");
                            for (int i = 0; i < moviesArray.length(); i++)
                                movies.add(new MovieItem(moviesArray.getJSONObject(i)));
                            gridMovieAdapter.notifyDataSetChanged();

                            // Controlla se ci sono altre chiamate da fare
                            nextPage++;
                            hasMorePages = nextPage <= totalPages;
                            if (hasMorePages)
                                isRefreshing = false;
                        } catch (JSONException e) {
                            Toast.makeText(App.getContext(), "Something went wrong with the json", Toast.LENGTH_LONG).show();
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(App.getContext(), "Something went wrong with the request", Toast.LENGTH_LONG).show();
                    }
                });
            }
        } else
            isLoading = false;
    }
}
