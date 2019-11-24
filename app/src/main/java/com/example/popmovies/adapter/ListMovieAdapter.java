package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.DownloadImage;

import java.util.ArrayList;

public class ListMovieAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<MovieItem> movies;

    private OnItemClickListener onRemoveClick;

    public ListMovieAdapter(Context context, ArrayList<MovieItem> movies, OnItemClickListener onRemoveClick){
        this.context = context;
        this.movies = movies;
        this.onRemoveClick = onRemoveClick;
    }


    public interface OnItemClickListener {
        public void onRemoveItemClick(View view, int position);
    }

    @Override
    public int getCount() {
        return movies.size();
    }

    @Override
    public MovieItem getItem(int i) {
        return movies.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(final int position, View view, ViewGroup viewGroup) {
        final MovieItem movie = movies.get(position);

        if (view == null) {
            final LayoutInflater layoutInflater = LayoutInflater.from(context);
            view = layoutInflater.inflate(R.layout.itemlist_movie_layout, null);
        }

        TextView title = (TextView) view.findViewById(R.id.movieTitle);
        ImageView poster = view.findViewById(R.id.moviePoster);

        ImageButton remove = view.findViewById(R.id.removeMovieBtn);

        remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                movies.remove(position);
                ListMovieAdapter.this.notifyDataSetChanged();
            }
        });
        title.setText(movie.getTitle());
        new DownloadImage(poster).execute(movie.getPosterUrl());

        return view;
    }
}
