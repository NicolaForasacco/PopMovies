package com.example.popmovies.fragment;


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

import com.example.popmovies.R;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.App;

import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 */
public class WatchListFragment extends Fragment implements GridMovieAdapter.ItemClickListener{

    private SQLiteHandler db;
    private RecyclerView gridMovie;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridMovieAdapter gridMovieAdapter;
    private PreferencesManager pref;
    private SwipeRefreshLayout refreshLyt;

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

        gridMovie = view.findViewById(R.id.movieWatchList);
        gridMovie.setLayoutManager(new GridLayoutManager(getContext(),pref.getGridDim()));
        gridMovieAdapter = new GridMovieAdapter(getContext(), movies);
        gridMovieAdapter.setClickListener(this);
        gridMovie.setAdapter(gridMovieAdapter);

        refreshLyt = (SwipeRefreshLayout)view.findViewById(R.id.refreshLayout);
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

    private void updateMoviesList(){
        movies.clear();
        movies.addAll(db.getWatchList(pref.loggedUser()));
        gridMovieAdapter.notifyDataSetChanged();
        refreshLyt.setRefreshing(false);
    }

    @Override
    public void onItemClick(View view, int position) {
        App.openMovieActivity(gridMovieAdapter.getItem(position));
    }

    @Override
    public void onItemLongClick(View view, int position) {
        MovieOptionFragment movieOptionFragment = new MovieOptionFragment(gridMovieAdapter.getItem(position), getContext());
        movieOptionFragment.show(getFragmentManager(), movieOptionFragment.getTag());
    }
}
