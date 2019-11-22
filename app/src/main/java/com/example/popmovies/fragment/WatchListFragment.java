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
import com.example.popmovies.model.MovieItem;

import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 */
public class WatchListFragment extends Fragment implements AdapterView.OnItemClickListener {


    private ListView movieList;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private ListMovieAdapter lisMovieAdapter;


    public WatchListFragment() {
        // Required empty public constructor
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

        movieList = (ListView) getView().findViewById(R.id.movieList);
        lisMovieAdapter = new ListMovieAdapter(getContext(),movies);
        movieList.setAdapter(lisMovieAdapter);
        movieList.setOnItemClickListener(this);

        showRandomMovies();
    }

    private void showRandomMovies() {
        movies.add(new MovieItem("test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1"));
        movies.add(new MovieItem("test2","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director2"));
        movies.add(new MovieItem("test3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director3"));
        movies.add(new MovieItem("test4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director4"));

        lisMovieAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
        Intent intent = new Intent(getContext(), MovieActivity.class);
        intent.putExtra("movie", lisMovieAdapter.getItem(i));
        startActivity(intent);
    }
}
