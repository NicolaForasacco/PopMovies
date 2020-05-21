package com.example.popmovies.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.R;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.ServerManager;

import java.util.ArrayList;

/**
 * Adapter that bind user data to the view
 */
public class GridUserAdapter extends RecyclerView.Adapter<GridUserAdapter.UserViewHolder> {

    private LayoutInflater mInflater;
    private GridUserAdapter.ItemClickListener mClickListener;

    private Context context;
    private ArrayList<UserItem> users;

    public GridUserAdapter(Context context, ArrayList<UserItem> users) {
        this.mInflater = LayoutInflater.from(context);
        this.users = users;
        this.context = context;
    }

    @Override
    @NonNull
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.griduser_layout, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserItem user = users.get(position);

        holder.name.setText(user.getName());

        /* TODO da togliere? if(user.getImage() != null)
            holder.image.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));*/

        if(!user.getImageUrl().isEmpty())
            ServerManager.getImage(user.getImageUrl(), holder.image, R.drawable.avatar_placeholder);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    /**
     * View holder of each single user item in the grid
     */
    public class UserViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView image;
        TextView name;

        UserViewHolder(View itemView) {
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

    public UserItem getItem(int id) {
        return users.get(id);
    }

    public void setClickListener(GridUserAdapter.ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    /**
     * Parent activity will implement this method to respond to click events on the user view
     */
    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }
}
