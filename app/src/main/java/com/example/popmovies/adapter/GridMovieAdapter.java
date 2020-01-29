package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.ResourseManager;
import com.example.popmovies.utils.ServerManager;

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

        ImageView poster = view.findViewById(R.id.moviePoster);
        ImageView movieStatus = view.findViewById(R.id.movieStatus);

        ServerManager.getImage(movie.getPosterUrl(), poster, R.drawable.poster_placeholder);

        if(movie.isInWatchList())
            movieStatus.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_watchlist_add_colored_24dp));

        if(movie.isSeen()) {
            if (movie.getMyPopScore() != ReviewItem.PopScore.NONE)
                movieStatus.setImageDrawable(ResourseManager.getPopScoreImage(movie.getMyPopScore(), context));
            else
                movieStatus.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_seen_colored_24dp));
        }

        return view;
    }
}
