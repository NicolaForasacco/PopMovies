package com.example.popmovies.fragment;


import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;

import com.example.popmovies.R;
import com.example.popmovies.activity.MovieActivity;
import com.example.popmovies.adapter.ListMovieAdapter;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;

import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 */
public class WatchListFragment extends Fragment implements ListMovieAdapter.OnItemClick {


    private SQLiteHandler db;
    private ListView movieList;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private ListMovieAdapter lisMovieAdapter;


    public WatchListFragment() {

    }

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
        movieList = getView().findViewById(R.id.movieList);
        lisMovieAdapter = new ListMovieAdapter(getContext(), movies, this );
        movieList.setAdapter(lisMovieAdapter);
        movieList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                int a = 3;
            }
        });

        showMovieWatchList();
    }

    private void showMovieWatchList() {

        movies.clear();
        movies.addAll(db.getWatchList(-1));  // -1 per ora è utente anonimo più o meno
        lisMovieAdapter.notifyDataSetChanged();
    }

    @Override
    public void onSelectItemClick(View view, int position){
        Intent intent = new Intent(getContext(), MovieActivity.class);
        intent.putExtra("movie", lisMovieAdapter.getItem(position));
        startActivity(intent);
    }

    @Override
    public void onRemoveItemClick(View view, int position) {

        //Click sulla x del film lo rimuove dalla watchlist
        MovieItem m = movies.remove(position);
        db.removeFromWatchList(m.getId());
        lisMovieAdapter.notifyDataSetChanged();
    }
}
