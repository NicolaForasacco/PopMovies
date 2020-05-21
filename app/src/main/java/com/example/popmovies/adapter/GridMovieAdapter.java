package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;

import java.util.ArrayList;

/**
 * Adapter that bind movie data to the view
 */
public class GridMovieAdapter extends RecyclerView.Adapter<GridMovieAdapter.ViewHolder> {

    private Context context;
    private ArrayList<MovieItem> movies;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;

    public GridMovieAdapter(Context context, ArrayList<MovieItem> movies) {
        this.mInflater = LayoutInflater.from(context);
        this.movies = movies;
        this.context = context;
    }

    @Override
    @NonNull
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.gridmovie_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MovieItem movie = movies.get(position);

        ServerManager.getImage(movie.getPosterUrl(), holder.poster, R.drawable.poster_placeholder);

        if(movie.isInWatchList())
            holder.movieStatus.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_watchlist_add_colored_24dp));

        if(movie.isSeen())
            holder.movieStatus.setImageDrawable(ResourceManager.getPopScoreImage(movie.getMyPopScore()));
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    /**
     * View holder of each single movie item
     */
    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        ImageView poster, movieStatus;

        ViewHolder(View itemView) {
            super(itemView);

            poster = itemView.findViewById(R.id.moviePoster);
            movieStatus = itemView.findViewById(R.id.movieStatus);

            itemView.setOnClickListener(this);
            itemView.setOnLongClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null) mClickListener.onItemClick(view, getAdapterPosition());
        }

        @Override
        public boolean onLongClick(View view) {
            if(mClickListener != null) mClickListener.onItemLongClick(view,getAdapterPosition());
            return true;
        }
    }

    public MovieItem getItem(int id) {
        return movies.get(id);
    }

    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    /**
     * Parent activity will implement this method to respond to click events on the movie view
     */
    public interface ItemClickListener {
        void onItemClick(View view, int position);
        void onItemLongClick(View view, int position);
    }
}
