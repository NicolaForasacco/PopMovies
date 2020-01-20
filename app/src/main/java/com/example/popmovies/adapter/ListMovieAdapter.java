package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.toolbox.ImageLoader;
import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.RequestController;

import java.util.ArrayList;

public class ListMovieAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<MovieItem> movies;

    private OnItemClick onItemClick;

    public ListMovieAdapter(Context context, ArrayList<MovieItem> movies, OnItemClick onItemClick){
        this.context = context;
        this.movies = movies;
        this.onItemClick = onItemClick;
    }

    public interface OnItemClick {
        public void onRemoveItemClick(View view, int position);
        public void onSelectItemClick(View view, int position);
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

        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClick.onSelectItemClick(view, position);
            }
        });

        TextView title = view.findViewById(R.id.movieTitle);
        ImageView poster = view.findViewById(R.id.moviePoster);

        ImageButton remove = view.findViewById(R.id.removeMovieBtn);
        remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemClick.onRemoveItemClick(view, position);
            }
        });

        title.setText(movie.getTitle());

        if(movie.getPoster()!= null)
            poster.setImageBitmap(DbBitmapUtility.getImage(movie.getPoster()));
        else
            RequestController.getInstance(context).getImageLoader()
                    .get(movie.getPosterUrl(),
                            ImageLoader.getImageListener(poster, R.drawable.tomatoes, R.drawable.tomatoes));


        return view;
    }
}
