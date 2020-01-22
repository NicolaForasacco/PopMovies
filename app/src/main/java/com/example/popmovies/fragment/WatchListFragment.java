package com.example.popmovies.fragment;


import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.ListView;

import com.example.popmovies.R;
import com.example.popmovies.activity.MovieActivity;
import com.example.popmovies.adapter.ListMovieAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.App;

import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 */
public class WatchListFragment extends Fragment implements ListMovieAdapter.OnItemClick {

    private SQLiteHandler db;
    private GridView movieList;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private ListMovieAdapter lisMovieAdapter;
    private PreferencesManager pref;

    public WatchListFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_watch_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new SQLiteHandler(getContext());
        pref = new PreferencesManager(getContext());

        movieList = getView().findViewById(R.id.movieWatchList);
        lisMovieAdapter = new ListMovieAdapter(getContext(), movies, this );
        movieList.setAdapter(lisMovieAdapter);

        movies.clear();
        movies.addAll(db.getWatchList(pref.loggedUser()));
        lisMovieAdapter.notifyDataSetChanged();
    }

    @Override
    public void onSelectItemClick(View view, int position){
        App.openMovieActivity(lisMovieAdapter.getItem(position));
    }

    @Override
    public void onRemoveItemClick(View view, int position) {

        //Click sulla x del film lo rimuove dalla watchlist
        MovieItem m = movies.remove(position);
        //TODO richiesta al server
        db.removeFromWatchList(pref.loggedUser(), m.getId());
        lisMovieAdapter.notifyDataSetChanged();
    }
}
