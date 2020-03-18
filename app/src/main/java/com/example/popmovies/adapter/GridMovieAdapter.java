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

public class GridMovieAdapter extends RecyclerView.Adapter<GridMovieAdapter.ViewHolder> {

    private Context context;
    private ArrayList<MovieItem> movies;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;

    // data is passed into the constructor
    public GridMovieAdapter(Context context, ArrayList<MovieItem> movies) {
        this.mInflater = LayoutInflater.from(context);
        this.movies = movies;
        this.context = context;
    }

    // inflates the cell layout from xml when needed
    @Override
    @NonNull
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.gridmovie_layout, parent, false);
        return new ViewHolder(view);
    }

    // binds the data to the TextView in each cell
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MovieItem movie = movies.get(position);

        ServerManager.getImage(movie.getPosterUrl(), holder.poster, R.drawable.poster_placeholder);

        if(movie.isInWatchList())
            holder.movieStatus.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_watchlist_add_colored_24dp));

        if(movie.isSeen()) {
            if (movie.getMyPopScore() != ReviewItem.PopScore.NONE)
                holder.movieStatus.setImageDrawable(ResourceManager.getPopScoreImage(movie.getMyPopScore()));
            else
                holder.movieStatus.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_seen_colored_24dp));
        }
    }

    // total number of cells
    @Override
    public int getItemCount() {
        return movies.size();
    }

    // stores and recycles views as they are scrolled off screen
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

    // convenience method for getting data at click position
    public MovieItem getItem(int id) {
        return movies.get(id);
    }

    // allows clicks events to be caught
    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    // parent activity will implement this method to respond to click events
    public interface ItemClickListener {
        void onItemClick(View view, int position);
        void onItemLongClick(View view, int position);
    }
}
