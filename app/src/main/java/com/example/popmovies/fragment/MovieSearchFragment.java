package com.example.popmovies.fragment;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.Interfaces.OnCancelListener;
import com.example.popmovies.R;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Fragment containing the grid view for the searched movies
 */
public class MovieSearchFragment extends Fragment implements ItemClickListener {

    /**
     * the recyclerview (grid) which show the movies
     */
    private RecyclerView gridMovie;

    private final ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

    /**
     * Adapter for the user grid
     */
    private GridMovieAdapter gridMovieAdapter;

    private String query;
    private int totalPages, nextPage;
    private boolean isLoading, hasMorePages, isRefreshing;

    /**
     * Progress bar showed during the http request
     */
    private ProgressBar progressBar;

    public MovieSearchFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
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

                // If the user reach the bottom of the view by scrolling
                if (((GridLayoutManager)gridMovie.getLayoutManager()).findLastVisibleItemPosition() + 1 == gridMovieAdapter.getItemCount() && !isLoading) {
                    getNextPageMoviesFromServer();
                } else
                    isLoading = false;
            }
        });

        progressBar = getView().findViewById(R.id.progress_loader);
        showProgressBar();
    }

    /**
     * Add all the movies passed to the movie list and update the adapter to show them
     * @param movies
     * @param query
     * @param total_pages
     */
    public void showMovie(ArrayList<MovieItem> movies, String query, int total_pages) {

        this.movies.clear();
        this.movies.addAll(movies);
        gridMovieAdapter.notifyDataSetChanged();

        // Setup for the infinite scroll
        this.query = query;
        this.totalPages = total_pages;
        this.nextPage = 2;
        this.isLoading = false;
        this.hasMorePages = this.nextPage <= this.totalPages;
        this.isRefreshing = false;
    }

    /**
     * Request the movies which have not been loaded in the current query request
     * (More movies could be present in the server in the next page, due to the last query request
     *  which obtained too much off them from the Movie Api)
     */
    public void getNextPageMoviesFromServer(){

        isLoading = true;
        if (hasMorePages && !isRefreshing) {
            isRefreshing = true;

            ServerManager.searchMovies(query, nextPage, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        // New results added
                        JSONArray moviesArray = response.getJSONArray(getString(R.string.results));
                        for (int i = 0; i < moviesArray.length(); i++)
                            movies.add(new MovieItem(moviesArray.getJSONObject(i)));
                        gridMovieAdapter.notifyDataSetChanged();

                        // Check if there are more pages to request
                        nextPage++;
                        hasMorePages = nextPage <= totalPages;
                        if (hasMorePages)
                            isRefreshing = false;
                    } catch (JSONException e) {
                        App.showGeneralErrorMessage(null);
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    App.showGeneralErrorMessage(null);
                }
            });
        }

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
        final AppCompatImageView iconView = (AppCompatImageView)((RelativeLayout)view).getChildAt(1);
        final MovieItem movie = gridMovieAdapter.getItem(position);

        MovieOptionFragment movieOptionFragment = new MovieOptionFragment(movie, getContext());
        movieOptionFragment.show(getFragmentManager(),"movieOptionFragment");

        movieOptionFragment.setOnCancelListener(new OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                if (movie.isSeen())
                    iconView.setImageDrawable(ResourceManager.getPopScoreImage(movie.getMyPopScore()));
                else if (movie.isInWatchList())
                    iconView.setImageDrawable(ResourceManager.getInWatchListImage(true));
                else
                    iconView.setImageDrawable(null);
            }
        });
    }

    public void showProgressBar() {
        progressBar.setVisibility(View.VISIBLE);
    }

    public void hideProgressBar() {
        progressBar.setVisibility(View.GONE);
    }
}
