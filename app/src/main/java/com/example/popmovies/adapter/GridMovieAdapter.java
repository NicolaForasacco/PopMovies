package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.toolbox.ImageLoader;
import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.RequestController;

import java.util.ArrayList;

public class GridMovieAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<MovieItem> movies;

    public GridMovieAdapter(Context context, ArrayList<MovieItem> movies){
        this.context = context;
        this.movies = movies;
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
    public View getView(int position, View view, ViewGroup viewGroup) {
        final MovieItem movie = movies.get(position);

        if (view == null) {
            final LayoutInflater layoutInflater = LayoutInflater.from(context);
            view = layoutInflater.inflate(R.layout.gridmovie_layout, null);
        }

        TextView title = (TextView) view.findViewById(R.id.movieTitle);
        ImageView poster = view.findViewById(R.id.moviePoster);

        title.setText(movie.getTitle());
        RequestController.getInstance(context).getImageLoader()
                .get(movie.getPosterUrl(),
                        ImageLoader.getImageListener(poster, R.drawable.tomatoes, R.drawable.tomatoes));

        return view;
    }
}
