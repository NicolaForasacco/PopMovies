package com.example.popmovies.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MovieSearchFragment extends Fragment implements GridMovieAdapter.ItemClickListener {

    private RecyclerView gridMovie;
    private final ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridMovieAdapter gridMovieAdapter;
    private String  query;
    private int totalPages, nextPage;
    private boolean isLoading, hasMorePages, isRefreshing;
    private ProgressBar progressBar;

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
        gridMovie.setLayoutManager(new GridLayoutManager(getContext(), new PreferencesManager(getContext()).getGridDim()));
        gridMovieAdapter = new GridMovieAdapter(getContext(), movies);
        gridMovieAdapter.setClickListener(this);

        gridMovie.setAdapter(gridMovieAdapter);
        gridMovie.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (((GridLayoutManager)gridMovie.getLayoutManager()).findLastVisibleItemPosition() + 1 == gridMovieAdapter.getItemCount() && !isLoading) {
                    getNextPageMoviesFromServer();
                } else
                    isLoading = false;
            }
        });

        progressBar = getView().findViewById(R.id.progress_loader);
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
    }

    public void getNextPageMoviesFromServer(){

        isLoading = true;
        if (hasMorePages && !isRefreshing) {
            isRefreshing = true;

            ServerManager.searchMovies(query, nextPage, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        // Aggiungo i nuovi risultati
                        JSONArray moviesArray = response.getJSONArray(getString(R.string.results));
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

    }

    @Override
    public void onItemClick(View view, int position) {
        App.openMovieActivity(gridMovieAdapter.getItem(position));
    }

    @Override
    public void onItemLongClick(View view, int position) {
        MovieOptionFragment movieOptionFragment = new MovieOptionFragment(gridMovieAdapter.getItem(position), getContext());
        movieOptionFragment.show(getFragmentManager(),"movieOptionFragment");
    }

    public void showProgressBar() {
        progressBar.setVisibility(View.VISIBLE);
    }

    public void hideProgressBar() {
        progressBar.setVisibility(View.GONE);
    }
}
