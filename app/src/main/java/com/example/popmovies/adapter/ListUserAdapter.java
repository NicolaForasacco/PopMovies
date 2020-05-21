package com.example.popmovies.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.activity.UserActivity;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ServerManager;

import org.json.JSONObject;

import java.util.ArrayList;

import static com.example.popmovies.utils.App.getContext;

/**
 * Adapter that bind user data to the view
 */
public class ListUserAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Listener called when the user click on a follow/unfollow button
     */
    private final ClickListener followClickListener;

    protected final int loggedUserId;

    private ArrayList<UserItem> items = new ArrayList<UserItem>();


    /**
     * View holder of each single user item in the list
     */
    public static class UserViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        public TextView userName;
        public ImageView userImg;
        public Button followBtn;
        private ClickListener followClickListener;

        public UserViewHolder(@NonNull View itemView, ClickListener followClickListener) {
            super(itemView);

            userName = itemView.findViewById(R.id.userName);
            userImg = itemView.findViewById(R.id.userImage);
            followBtn = itemView.findViewById(R.id.followUserBtn);
            this.followClickListener = followClickListener;

            itemView.setOnClickListener(this);
        }

        /**
         * Setup the view using the user details
         * @param userItem
         * @param loggedUserId
         */
        public void setDetails(final UserItem userItem, int loggedUserId){
            userName.setText(userItem.getName());
            ServerManager.getImage(userItem.getImageUrl(),userImg,R.drawable.avatar_placeholder);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(userItem);
                }
            };

            itemView.setOnClickListener(userClick);


            if(userItem.getIdUser() != loggedUserId)
                followBtn.setVisibility(View.VISIBLE);
            else
                followBtn.setVisibility(View.GONE);

            if(!userItem.isFollowing()) {
                //If the logged user is not following this user
                followBtn.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_person_add_white_24dp,0,0,0);
                followBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.colorAccent)));
                followBtn.setTextColor(Color.WHITE);
                followBtn.setText(getContext().getString(R.string.follow));
            }
            else {
                //If the logged user is following this user
                followBtn.setCompoundDrawablesWithIntrinsicBounds(0,0,0,0);
                followBtn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
                followBtn.setTextColor(getContext().getResources().getColor(R.color.colorAccent));
                followBtn.setText(getContext().getString(R.string.following));
            }

            followBtn.refreshDrawableState();

            followBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    followClickListener.onClick(view,getAdapterPosition());
                }
            });
        }

        @Override
        public void onClick(View view) {}
    }

    public ListUserAdapter(ArrayList<UserItem> items, ClickListener listener, int loggedUserId) {
        this.items = items;
        this.followClickListener = listener;
        this.loggedUserId = loggedUserId;
    }


    /**
     * Parent activity will implement this method to respond to click events on the follow/unfollow button
     */
    public interface ClickListener {
        void onClick(View view, int position);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view;
        RecyclerView.ViewHolder viewHolder;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listuser_layout,parent,false);
        viewHolder = new UserViewHolder(view, followClickListener);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ((UserViewHolder) holder).setDetails(items.get(position), loggedUserId);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public ArrayList<UserItem> getItems(){return items;}
}
