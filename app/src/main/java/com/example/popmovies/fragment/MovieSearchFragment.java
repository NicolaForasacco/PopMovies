package com.example.popmovies.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.popmovies.R;
import com.example.popmovies.activity.MovieActivity;
import com.example.popmovies.adapter.GridMovieAdapter;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.MovieItem;

import java.util.ArrayList;

public class MovieSearchFragment extends Fragment implements AdapterView.OnItemClickListener {

    private GridView gridMovie;
    private ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
    private GridMovieAdapter gridMovieAdapter;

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
    public void showMovie(ArrayList<MovieItem> movies) {

        this.movies.clear();
        this.movies.addAll(movies);
        gridMovieAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
        Intent intent = new Intent(getContext(), MovieActivity.class);
        intent.putExtra("movie", gridMovieAdapter.getItem(position));
        startActivity(intent);
    }
}
