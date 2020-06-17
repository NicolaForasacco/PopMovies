package com.example.popmovies.fragment;


import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.Interfaces.ItemClickListener;
import com.example.popmovies.Interfaces.OnCancelListener;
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
import java.util.HashSet;
import java.util.Set;


/**
 * Fragment containing the watchlist
 */
public class WatchListFragment extends Fragment implements ItemClickListener {

    private SQLiteHandler db;
    private PreferencesManager pref;

    /**
     * the recyclerview (grid) which show the movies
     */
    private RecyclerView gridMovie;

    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

    /**
     * Adapter for the movie grid
     */
    private GridMovieAdapter gridMovieAdapter;

    /**
     * Layout which detect the swipe by the user on the list
     */
    private SwipeRefreshLayout refreshLyt;

    public WatchListFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_watch_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new SQLiteHandler(getContext());
        pref = new PreferencesManager(getContext());

        gridMovie = view.findViewById(R.id.movieWatchList);
        gridMovie.setLayoutManager(new GridLayoutManager(getContext(), pref.getGridDim()));
        gridMovieAdapter = new GridMovieAdapter(getContext(), movies);
        gridMovieAdapter.setClickListener(this);
        gridMovie.setAdapter(gridMovieAdapter);

        refreshLyt = view.findViewById(R.id.refreshLayout);
        refreshLyt.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                updateMoviesList();
            }
        });

        updateMoviesList();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateMoviesList();
    }

    /**
     * Update the movie list by getting it from the server or the db and notifying the adapter
     */
    private void updateMoviesList(){
        Response.Listener<JSONArray> success = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                movies.clear();
                Set<String> new_watchlist = new HashSet<String>();
                for (int i = 0; i < response.length(); i++) {
                    try {
                        MovieItem movie = new MovieItem(response.getJSONObject(i));
                        movies.add(movie);
                        if (!db.MovieExist(movie.getId()))
                            db.addMovie(movie);
                        new_watchlist.add(movie.getId());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                updateDb(new_watchlist);
                gridMovieAdapter.notifyDataSetChanged();
                refreshLyt.setRefreshing(false);
            }
        };

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                movies.clear();
                movies.addAll(db.getWatchList(pref.loggedUser()));
                gridMovieAdapter.notifyDataSetChanged();
                refreshLyt.setRefreshing(false);
                App.showGeneralErrorMessage(null);
            }
        };

        ServerManager.watchlist(success, error);
    }

    private void updateDb(Set<String> new_watchlist) {
        for (MovieItem movie : db.getWatchList(pref.loggedUser())) {
            if (!new_watchlist.contains(movie.getId()))
                db.removeFromWatchList(pref.loggedUser(), movie.getId());
            else
                new_watchlist.remove(movie.getId());
        }
        for (String movieId : new_watchlist)
            db.addMovieToWatchList(pref.loggedUser(), movieId);
    }

    public void scrollToTop(){
        if(gridMovie!=null)
            gridMovie.scrollToPosition(0);
    }

    /**
     * Callback that open the movie activity when the user click on the movie
     * @param view
     * @param position
     */
    @Override
    public void onItemClick(View view, int position) {
        App.openMovieActivity(gridMovieAdapter.getItem(position));
    }

    /**
     * Callback that open the quick option dialog when the user click on the movie
     * @param view
     * @param position
     */
    @Override
    public void onItemLongClick(View view, int position) {
        MovieOptionFragment movieOptionFragment = new MovieOptionFragment(gridMovieAdapter.getItem(position), getContext());
        movieOptionFragment.setOnCancelListener(new OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                updateMoviesList();
            }
        });
        movieOptionFragment.show(getFragmentManager(), movieOptionFragment.getTag());
    }
}
