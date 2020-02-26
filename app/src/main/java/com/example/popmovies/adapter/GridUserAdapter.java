package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.ResourseManager;
import com.example.popmovies.utils.ServerManager;

import java.util.ArrayList;

public class GridUserAdapter extends RecyclerView.Adapter<GridUserAdapter.ViewHolder> {

    private LayoutInflater mInflater;
    private GridUserAdapter.ItemClickListener mClickListener;

    private Context context;
    private ArrayList<UserItem> users;

    // data is passed into the constructor
    public GridUserAdapter(Context context, ArrayList<UserItem> users) {
        this.mInflater = LayoutInflater.from(context);
        this.users = users;
        this.context = context;
    }

    // inflates the cell layout from xml when needed
    @Override
    @NonNull
    public GridUserAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.griduser_layout, parent, false);
        return new GridUserAdapter.ViewHolder(view);
    }

    // binds the data to the TextView in each cell
    @Override
    public void onBindViewHolder(@NonNull GridUserAdapter.ViewHolder holder, int position) {
        UserItem user = users.get(position);

        holder.name.setText(user.getName());

        /*if(user.getImage() != null)
            holder.image.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));*/

        if(!user.getImageUrl().isEmpty())
            ServerManager.getImage(user.getImageUrl(), holder.image, R.drawable.avatar_placeholder);
    }

    // total number of cells
    @Override
    public int getItemCount() {
        return users.size();
    }

    // stores and recycles views as they are scrolled off screen
    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView image;
        TextView name;

        ViewHolder(View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.userName);
            image = itemView.findViewById(R.id.userImage);

            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null) mClickListener.onItemClick(view, getAdapterPosition());
        }
    }

    // convenience method for getting data at click position
    public UserItem getItem(int id) {
        return users.get(id);
    }

    // allows clicks events to be caught
    public void setClickListener(GridUserAdapter.ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    // parent activity will implement this method to respond to click events
    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }
}
