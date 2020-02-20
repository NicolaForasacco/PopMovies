package com.example.popmovies.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popmovies.R;
import com.example.popmovies.model.AddToWatchListFeedItem;
import com.example.popmovies.model.FeedItem;
import com.example.popmovies.model.FollowFeedItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourseManager;
import com.example.popmovies.utils.ServerManager;

import java.util.ArrayList;

public class FeedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final LikeClickListener likeListener;
    private ArrayList<FeedItem> items;

    private final static int TYPE_FOLLOW = 1,
            TYPE_NEW_REVIEW = 2,
            TYPE_ADD_TO_WATCHLIST = 3;

    @Override
    public int getItemViewType(int position) {
        if(items.get(position) instanceof FollowFeedItem)
            return TYPE_FOLLOW;
        else if(items.get(position) instanceof ReviewItem)
            return TYPE_NEW_REVIEW;
        else if(items.get(position) instanceof AddToWatchListFeedItem)
            return TYPE_ADD_TO_WATCHLIST;
        else
            return super.getItemViewType(position);
    }

    // Provide a reference to the views for each data item
    // Complex data items may need more than one view per item, and
    // you provide access to all the views for a data item in a view holder
    public static class FollowViewHolder extends RecyclerView.ViewHolder {
        private final Context context;
        // each data item is just a string in this case
        public TextView user1, user2;
        public ImageView user1Image;

        public FollowViewHolder(View v, Context context) {
            super(v);
            user1 = v.findViewById(R.id.user1);
            user2 = v.findViewById(R.id.user2);
            user1Image = v.findViewById(R.id.user1Image);

            this.context = context;
        }

        public void setDetails(final FeedItem item){
            user1.setText(((FollowFeedItem)item).getUserFollowing().getName());
            user2.setText(((FollowFeedItem)item).getUserFollowed().getName());

            ServerManager.getImage(((FollowFeedItem)item).getUserFollowing().getImageUrl(), user1Image, R.drawable.avatar_placeholder);

            View.OnClickListener userFollowingClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(((FollowFeedItem) item).getUserFollowing());
                }
            };

            user1.setOnClickListener(userFollowingClick);
            user1Image.setOnClickListener(userFollowingClick);

            user2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(((FollowFeedItem) item).getUserFollowed());
                }
            });
        }
    }

    public interface LikeClickListener {

        void onClick(View view, int position);
    }

    public static class NewReviewViewHolder extends RecyclerView.ViewHolder {

        private final LinearLayout likeLyt;
        // each data item is just a string in this case
        public TextView user1, movietitle, reviewTxt, likeTxt;
        public ImageView poster, popScore, userImage, likeImg;

        private Context context;
        private LikeClickListener likeListener;

        public NewReviewViewHolder(View v, Context context, LikeClickListener listener) {
            super(v);

            user1 = v.findViewById(R.id.user1);
            movietitle = v.findViewById(R.id.movieTitle);
            reviewTxt = v.findViewById(R.id.review);
            popScore = v.findViewById(R.id.popScore);
            poster = v.findViewById(R.id.moviePoster);
            userImage = v.findViewById(R.id.userImage);
            likeLyt = v.findViewById(R.id.likesLyt);
            likeTxt = v.findViewById(R.id.likesTxt);
            likeImg = v.findViewById(R.id.likesImg);

            this.likeListener = listener;
            this.context = context;
        }

        public void setDetails(final FeedItem item){

            final ReviewItem review = (ReviewItem) item;

            user1.setText(review.getUser().getName());
            movietitle.setText(review.getMovie().getTitle());
            reviewTxt.setText(review.getReview().equals("") ? review.getMovie().getPlot() : review.getReview());

            ServerManager.getImage(review.getUser().getImageUrl(), userImage, R.drawable.avatar_placeholder);
            ServerManager.getImage(review.getMovie().getPosterUrl(), poster, R.drawable.poster_placeholder);

            popScore.setImageDrawable(ResourseManager.getPopScoreImage(review.getPopScore(), context));

            View.OnClickListener movieClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openMovieActivity(((ReviewItem) item).getMovie());
                }
            };

            movietitle.setOnClickListener(movieClick);
            poster.setOnClickListener(movieClick);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(((ReviewItem) item).getUser());
                }
            };

            user1.setOnClickListener(userClick);
            userImage.setOnClickListener(userClick);

            likeLyt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    likeListener.onClick(view, getAdapterPosition());
                }
            });

            if(review.getLikes() > 0) {
                likeTxt.setVisibility(View.VISIBLE);
                likeTxt.setText(String.valueOf(review.getLikes()));

                if(review.isMyLike()){
                    likeTxt.setTextColor(context.getResources().getColor(R.color.colorAccent));
                    likeImg.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_thumb_up_colored_24dp));
                }else {
                    likeTxt.setTextColor(Color.BLACK);
                    likeImg.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                }
            }else {
                likeTxt.setTextColor(Color.BLACK);
                likeImg.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_thumb_up_black_24dp));
                likeTxt.setVisibility(View.GONE);
            }
        }
    }

    public static class AddToWatchlist extends RecyclerView.ViewHolder {
        // each data item is just a string in this case
        public TextView user1, movietitle, plotTxt;
        public ImageView poster, userImage;

        private Context context;

        public AddToWatchlist(View v, Context context) {
            super(v);

            user1 = v.findViewById(R.id.user1);
            movietitle = v.findViewById(R.id.movieTitle);
            plotTxt = v.findViewById(R.id.moviePlot);
            poster = v.findViewById(R.id.moviePoster);
            userImage = v.findViewById(R.id.userImage);

            this.context = context;
        }

        public void setDetails(final FeedItem item){

            AddToWatchListFeedItem review = (AddToWatchListFeedItem) item;

            user1.setText(review.getUser().getName());
            movietitle.setText(review.getMovieItem().getTitle());
            plotTxt.setText(review.getMovieItem().getPlot());

            ServerManager.getImage(review.getUser().getImageUrl(), userImage, R.drawable.avatar_placeholder);
            ServerManager.getImage(review.getMovieItem().getPosterUrl(), poster, R.drawable.poster_placeholder);

            View.OnClickListener movieClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openMovieActivity(((AddToWatchListFeedItem) item).getMovieItem());
                }
            };

            movietitle.setOnClickListener(movieClick);
            plotTxt.setOnClickListener(movieClick);
            poster.setOnClickListener(movieClick);

            View.OnClickListener userClick = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.openUserActivity(((AddToWatchListFeedItem) item).getUser());
                }
            };

            user1.setOnClickListener(userClick);
            userImage.setOnClickListener(userClick);
        }
    }

    public FeedAdapter(ArrayList<FeedItem> items, LikeClickListener listener) {
        this.items = items;
        this.likeListener = listener;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent,
                                                      int viewType) {
        View view;
        RecyclerView.ViewHolder viewHolder;
        switch (viewType){
            case TYPE_FOLLOW:

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemlist_newfollow_layout, parent, false);
                viewHolder = new FollowViewHolder(view, parent.getContext());
                break;
            case TYPE_NEW_REVIEW:

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemlist_newreview_layout, parent, false);
                viewHolder = new NewReviewViewHolder(view, parent.getContext(), likeListener);
                break;
            case TYPE_ADD_TO_WATCHLIST:
            default:

                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.itemlist_newaddtowatchlist_layout, parent, false);
                viewHolder = new AddToWatchlist(view, parent.getContext());
                break;
        }
        return  viewHolder;
    }
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (getItemViewType(position) == TYPE_FOLLOW) {
            ((FollowViewHolder) viewHolder).setDetails(items.get(position));
        } else if(getItemViewType(position) == TYPE_NEW_REVIEW){
            ((NewReviewViewHolder) viewHolder).setDetails(items.get(position));
        } else {
            ((AddToWatchlist) viewHolder).setDetails(items.get(position));
        }
    }

    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return items.size();
    }

    public ArrayList<FeedItem> getItems() {
        return items;
    }
}
